package com.aa.khalwa.data

import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970

actual fun todayLocalDate(): LocalDate {
    val cal = NSCalendar.currentCalendar
    val components = cal.components(
        platform.Foundation.NSCalendarUnitYear or
            platform.Foundation.NSCalendarUnitMonth or
            platform.Foundation.NSCalendarUnitDay,
        fromDate = NSDate(),
    )
    return LocalDate(
        components.year.toInt(),
        components.month.toInt(),
        components.day.toInt(),
    )
}

actual fun nowMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun formatDate(millis: Long): String {
    val f = platform.Foundation.NSDateFormatter()
    f.dateFormat = "d MMMM"
    f.locale = platform.Foundation.NSLocale("ar")
    return f.stringFromDate(NSDate(timeIntervalSinceReferenceDate = millis / 1000.0 - 978307200.0))
}
