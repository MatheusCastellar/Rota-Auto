package com.example.opendash.dash

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Keep listening on the same transport until confirmation, cancellation or replacement. */
internal suspend fun awaitDashAuthentication(
    policy: () -> RetryPolicy,
    now: () -> Long,
    pause: suspend (Long) -> Unit,
    current: () -> Boolean,
    confirmed: () -> Boolean,
    retry: () -> Unit,
): Boolean {
    var lastRequest = now()
    var attempt = 1
    var currentPolicy = policy()
    while (true) {
        currentCoroutineContext().ensureActive()
        if (!current()) return false
        if (confirmed()) return true
        val time = now()
        val selected = policy()
        if (currentPolicy != selected) {
            currentPolicy = selected
            attempt = 1
        }
        if (time - lastRequest >= currentPolicy.delayMs(attempt)) {
            retry()
            lastRequest = time
            attempt = (attempt + 1).coerceAtMost(16)
        }
        pause(100L)
    }
}
