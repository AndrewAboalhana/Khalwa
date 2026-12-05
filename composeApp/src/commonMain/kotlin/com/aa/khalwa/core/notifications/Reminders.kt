package com.aa.khalwa.core.notifications

import androidx.compose.runtime.Composable

/** Schedules one gentle local notification per day. No server involved. */
interface ReminderScheduler {
    fun schedule(hour: Int, minute: Int)
    fun cancel()
}

interface NotificationPermission {
    /** Shows the system prompt (or completes immediately if not needed). */
    fun request()
}

@Composable
expect fun rememberNotificationPermission(onResult: (Boolean) -> Unit): NotificationPermission
