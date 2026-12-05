/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.library.local_tracks.media

import org.spotube.spotube.core.di.injectLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import org.koin.core.component.KoinComponent

class LocalMediaLibraryCoordinator(
    private val discoveryService: LocalMediaDiscoveryService,
    private val cacheRepository: LocalMediaCacheRepository,
    private val foldersConfig: LocalMediaFoldersConfig) : KoinComponent {
    private val logger by injectLogger<LocalMediaLibraryCoordinator>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _cacheState = MutableStateFlow(LocalMediaCache())
    val cacheState: StateFlow<LocalMediaCache> = _cacheState.asStateFlow()

    private var observation: LocalMediaObservation? = null
    private var periodicJob: Job? = null
    private var debouncedRefreshJob: Job? = null
    private var configuredRoots: List<String> = emptyList()
    private val refreshMutex = Mutex()
    private val refreshRequestMutex = Mutex()
    private var refreshInFlight = false
    private var refreshPending = false

    init {
        scope.launch {
            cacheRepository.cacheFlow.collect { cache ->
                _cacheState.value = cache
            }
        }

        scope.launch {
            discoveryService.ensureInitialized()
            foldersConfig.configuredRootsFlow.collect { roots ->
                configuredRoots = roots
                observation?.stop()
                observation = discoveryService.observeChanges(roots) {
                    scheduleRefresh(reason = FILESYSTEM_CHANGE_REASON)
                }
                scheduleRefresh(reason = "roots_changed")
            }
        }

        periodicJob = scope.launch {
            while (true) {
                delay(PERIODIC_REFRESH_MS)
                refreshIfStale()
            }
        }
    }

    fun scheduleRefresh(reason: String) {
        if (reason == FILESYSTEM_CHANGE_REASON) {
            // MediaStore ContentObserver fires once per added/modified file; debounce bursts
            // so importing a folder of N songs triggers one rescan instead of N queued rescans.
            debouncedRefreshJob?.cancel()
            debouncedRefreshJob = scope.launch {
                delay(FILESYSTEM_CHANGE_DEBOUNCE_MS)
                requestRefresh(reason)
            }
            return
        }
        scope.launch { requestRefresh(reason) }
    }

    /**
     * Runs one refresh at a time and folds the requests that arrive meanwhile into a single extra
     * pass. Every finished download reports "download_completed", and each of those used to queue
     * its own full rescan behind [refreshMutex]: downloading a 100-track album walked the whole
     * library and rewrote the index a hundred times for the same final state.
     */
    private suspend fun requestRefresh(reason: String) {
        var pendingReason = reason
        while (true) {
            val runNow = refreshRequestMutex.withLock {
                if (refreshInFlight) {
                    refreshPending = true
                    false
                } else {
                    refreshInFlight = true
                    true
                }
            }
            if (!runNow) return

            var cancellation: CancellationException? = null
            try {
                refreshNow(pendingReason)
            } catch (e: CancellationException) {
                cancellation = e
            } catch (e: Throwable) {
                logger.w(e) { "Local media refresh failed. reason=$pendingReason" }
            } finally {
                // The flag must drop even when the scan was cancelled, or no refresh ever runs again.
                withContext(NonCancellable) {
                    refreshRequestMutex.withLock { refreshInFlight = false }
                }
            }
            cancellation?.let { throw it }

            val queued = refreshRequestMutex.withLock {
                if (refreshPending) {
                    refreshPending = false
                    true
                } else {
                    false
                }
            }
            if (!queued) return
            pendingReason = COALESCED_REASON
        }
    }

    suspend fun refreshIfStale() {
        val lastIndexedAt = _cacheState.value.indexedAtEpochMs
        val now = Clock.System.now().toEpochMilliseconds()
        if (now - lastIndexedAt >= STALE_AFTER_MS) {
            refreshNow("stale")
        }
    }

    suspend fun refreshNow(reason: String) {
        refreshMutex.withLock {
            logger.i { "Refreshing local media cache. reason=$reason" }
            val folders = try {
                val documentRoots = withContext(Dispatchers.IO) { foldersConfig.documentRoots() }
                val documentIds = documentRoots.mapTo(hashSetOf()) { it.first.trim() }
                // Document trees are scanned here with their booked access; scanning them again
                // through a plain path would index every track twice.
                val discovered = discoveryService.discoverFolders(configuredRoots.filterNot { it in documentIds })
                val documents = withContext(Dispatchers.IO) {
                    documentRoots.flatMap { (id, root) ->
                        try {
                            scanMusicTree(root, id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            logger.w(e) { "Could not index a selected music folder" }
                            emptyList()
                        }
                    }
                }
                // Prefer document-scanned folders: they carry the trail the browser needs when a
                // provider folder is also reachable through the app-data/home scan.
                (documents + discovered).distinctBy { it.path }
            } catch (e: CancellationException) {
                // A cancelled scan must stay cancelled; swallowing it here kept walking folders.
                throw e
            } catch (e: Exception) {
                logger.w(e) { "Failed to discover local media. reason=$reason" }
                return@withLock
            }

            val cache = LocalMediaCache(
                folders = folders,
                indexedAtEpochMs = Clock.System.now().toEpochMilliseconds())
            cacheRepository.save(cache)
            _cacheState.value = cache
        }
    }

    companion object {
        private const val FILESYSTEM_CHANGE_REASON = "filesystem_change"
        private const val COALESCED_REASON = "coalesced"
        private const val FILESYSTEM_CHANGE_DEBOUNCE_MS = 750L
        private const val PERIODIC_REFRESH_MS = 15 * 60 * 1000L
        private const val STALE_AFTER_MS = 30 * 60 * 1000L
    }
}
