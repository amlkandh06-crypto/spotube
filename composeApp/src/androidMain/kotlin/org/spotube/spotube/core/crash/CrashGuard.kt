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

package org.spotube.spotube.core.crash

import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps a crash from disappearing with the process, and keeps a plugin's own thread from taking the
 * app down with it.
 *
 * Two different jobs, both here because they are the same story from the user's side:
 *
 * 1. [install] wraps the process-wide uncaught-exception handler. Every crash is written to
 *    `files/crash/crashes.txt` before the process dies, so the next start can say what happened.
 *    The file is capped and rotated; it never grows without bound.
 * 2. [installThreadGuard] wraps a thread this app creates (the plugin runtime thread). A plugin
 *    that throws inside its own callback, off the coroutine that called it, lands on that thread and
 *    would otherwise kill the process while music is playing. The guard logs it and lets the thread
 *    live: the plugin call that was in flight fails, which the callers already read as "no data".
 *
 * Nothing here deletes user data. A crash loop is recorded, not "fixed" by wiping caches: the only
 * cache worth wiping is the offline music cache, and losing a listener's downloads to a guess would
 * be worse than the crash.
 */
object CrashGuard {
    private const val TAG = "CrashGuard"
    private const val LOG_DIR = "crash"
    private const val LOG_FILE = "crashes.txt"
    private const val MAX_LOG_BYTES = 128L * 1024L
    private const val KEEP_LOG_BYTES = 96L * 1024L
    private const val LOOP_WINDOW_MS = 10L * 60L * 1000L
    private const val LOOP_THRESHOLD = 3
    private const val PREFS = "crash_guard"
    private const val KEY_TIMES = "crash_times"
    private const val KEY_PENDING = "unread_crash"

    /** The newest crash recorded before this process started, if it has not been read yet. */
    @Volatile
    var lastCrashSummary: String? = null
        private set

    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                record(app, thread, error)
            } catch (t: Throwable) {
                Log.e(TAG, "could not record the crash", t)
            } finally {
                previous?.uncaughtException(thread, error)
            }
        }
    }

    /**
     * Last-resort handler for a thread this app owns. Swallows the exception instead of letting the
     * process die, and leaves the failure in the log.
     */
    fun installThreadGuard(thread: Thread) {
        thread.setUncaughtExceptionHandler { t, error ->
            Log.e(TAG, "plugin thread ${t.name} threw; keeping the process alive", error)
            try {
                if (appContext != null) record(appContext!!, t, error, fromPluginThread = true)
            } catch (ignored: Throwable) {
                Log.e(TAG, "could not record the plugin-thread failure", ignored)
            }
        }
    }

    /**
     * Call once during application start, after [install]. Logs the crash the previous run ended on,
     * and says plainly when crashes are repeating, which is the signal that a plugin or a stale cache
     * is behind it.
     */
    fun reportPreviousCrash(context: Context) {
        val app = context.applicationContext
        appContext = app
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pending = prefs.getString(KEY_PENDING, null)
        if (pending.isNullOrBlank()) return
        lastCrashSummary = pending
        Log.e(TAG, "the previous run ended in a crash:\n$pending")
        val recent = recentCrashTimes(prefs)
        if (recent.size >= LOOP_THRESHOLD) {
            Log.e(
                TAG,
                "crash loop: ${recent.size} crashes in the last ${LOOP_WINDOW_MS / 60_000} minutes"
            )
        }
        prefs.edit().remove(KEY_PENDING).apply()
    }

    @Volatile
    private var appContext: Context? = null

    /** The stored crash log, newest last, or null when nothing has been recorded. */
    fun readLog(): String? {
        val app = appContext ?: return null
        val file = File(File(app.filesDir, LOG_DIR), LOG_FILE)
        if (!file.exists()) return null
        return runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    /** Drops the stored log. Returns true when there was something to remove. */
    fun clearLog(): Boolean {
        val app = appContext ?: return false
        val file = File(File(app.filesDir, LOG_DIR), LOG_FILE)
        return runCatching { file.exists() && file.delete() }.getOrDefault(false)
    }

    private fun record(
        app: Context,
        thread: Thread,
        error: Throwable,
        fromPluginThread: Boolean = false
    ) {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        val writer = StringWriter()
        PrintWriter(writer).use { error.printStackTrace(it) }
        val entry = buildString {
            append("=== ")
            append(stamp)
            append(if (fromPluginThread) "  [plugin thread, recovered]" else "")
            append('\n')
            append("thread: ")
            append(thread.name)
            append(" (")
            append(thread.id)
            append(")\n")
            append(writer.toString())
            append('\n')
        }

        val dir = File(app.filesDir, LOG_DIR).apply { mkdirs() }
        val file = File(dir, LOG_FILE)
        runCatching {
            file.appendText(entry)
            if (file.length() > MAX_LOG_BYTES) trim(file)
        }.onFailure { Log.e(TAG, "could not write the crash log", it) }

        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val times = recentCrashTimes(prefs) + System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_TIMES, times.joinToString(","))
            .putString(KEY_PENDING, entry.take(4_000))
            .apply()
    }

    private fun recentCrashTimes(prefs: android.content.SharedPreferences): List<Long> {
        val now = System.currentTimeMillis()
        val raw = prefs.getString(KEY_TIMES, null).orEmpty()
        val times = raw.split(',').mapNotNull { it.trim().toLongOrNull() }
        return times.filter { now - it <= LOOP_WINDOW_MS }
    }

    /** Keeps the newest [KEEP_LOG_BYTES] of the log, cut at an entry boundary. */
    private fun trim(file: File) {
        val text = file.readText()
        val start = (text.length - KEEP_LOG_BYTES.toInt()).coerceAtLeast(0)
        val cut = text.indexOf("=== ", start).let { if (it >= 0) it else start }
        file.writeText(text.substring(cut))
    }
}
