package com.aa.khalwa.core.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val REQUEST_ID = "khalwa.daily"

class IosReminderScheduler : ReminderScheduler {
    override fun schedule(hour: Int, minute: Int) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REQUEST_ID))
        val content = UNMutableNotificationContent().apply {
            setTitle("خلوة")
            setBody("وقفتك مستنياك. دقايق وبس.")
        }
        val comps = NSDateComponents().apply {
            setHour(hour.toLong())
            setMinute(minute.toLong())
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps, repeats = true)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(REQUEST_ID, content, trigger), null)
    }

    override fun cancel() {
        UNUserNotificationCenter.currentNotificationCenter().removePendingNotificationRequestsWithIdentifiers(listOf(REQUEST_ID))
    }
}

@Composable
actual fun rememberNotificationPermission(onResult: (Boolean) -> Unit): NotificationPermission {
    val callback = rememberUpdatedState(onResult)
    return remember {
        object : NotificationPermission {
            override fun request() {
                UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
                    UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
                ) { granted, _ ->
                    dispatch_async(dispatch_get_main_queue()) { callback.value(granted) }
                }
            }
        }
    }
}
