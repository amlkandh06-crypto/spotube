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

package org.spotube.spotube.core.ui.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.error_explain_auth
import spotube.composeapp.generated.resources.error_explain_connection
import spotube.composeapp.generated.resources.error_explain_not_found
import spotube.composeapp.generated.resources.error_explain_offline
import spotube.composeapp.generated.resources.error_explain_plugin
import spotube.composeapp.generated.resources.error_explain_rate_limited
import spotube.composeapp.generated.resources.error_explain_security
import spotube.composeapp.generated.resources.error_explain_server
import spotube.composeapp.generated.resources.error_explain_timeout
import spotube.composeapp.generated.resources.error_description

/** The kinds of failure a screen can hit, in the words a person can act on. */
internal enum class ErrorCause {
    Offline, Timeout, Connection, Auth, NotFound, RateLimited, Server, Security, Plugin, Unknown
}

/**
 * Reads the raw failure text the app already collects and names what actually went wrong.
 *
 * Every screen used to show the same apology ("something isn't working") above a wall of
 * exception text, which tells the user nothing about whether to wait, retry, reconnect or
 * sign in. The classification is deliberately shallow - it only reads the message the layers
 * below already produced - and the raw text stays available under the details card, so a
 * wrong guess costs a slightly-off sentence, never lost information.
 */
internal fun classifyError(message: String): ErrorCause {
    val text = message.lowercase()

    fun has(vararg needles: String) = needles.any { it in text }

    return when {
        has("unknownhost", "unable to resolve host", "no address associated",
            "nodename nor servname", "network is unreachable", "network unreachable") -> ErrorCause.Offline
        has("timeout", "timed out", "timeoutexception", "timeoutcancellation") -> ErrorCause.Timeout
        has("ssl", "certificate", "handshake", "certpath") -> ErrorCause.Security
        has("401", "403", "unauthorized", "forbidden", "login required", "not logged in") -> ErrorCause.Auth
        has("429", "rate limit", "too many requests") -> ErrorCause.RateLimited
        has("404", "not found", "no results", "no such") -> ErrorCause.NotFound
        has("500", "502", "503", "504", "internal server error", "bad gateway",
            "service unavailable", "gateway timeout") -> ErrorCause.Server
        has("connect", "connection", "socket", "econnrefused", "broken pipe",
            "unreachable") -> ErrorCause.Connection
        has("plugin", "provider", "source failed") -> ErrorCause.Plugin
        else -> ErrorCause.Unknown
    }
}

/** The one-line explanation shown above the raw log. */
@Composable
internal fun errorExplanation(cause: ErrorCause): String = stringResource(
    when (cause) {
        ErrorCause.Offline -> Res.string.error_explain_offline
        ErrorCause.Timeout -> Res.string.error_explain_timeout
        ErrorCause.Connection -> Res.string.error_explain_connection
        ErrorCause.Auth -> Res.string.error_explain_auth
        ErrorCause.NotFound -> Res.string.error_explain_not_found
        ErrorCause.RateLimited -> Res.string.error_explain_rate_limited
        ErrorCause.Server -> Res.string.error_explain_server
        ErrorCause.Security -> Res.string.error_explain_security
        ErrorCause.Plugin -> Res.string.error_explain_plugin
        ErrorCause.Unknown -> Res.string.error_description
    }
)
