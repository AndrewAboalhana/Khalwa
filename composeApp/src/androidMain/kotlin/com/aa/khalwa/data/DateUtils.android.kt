package com.aa.khalwa.data

import kotlinx.datetime.LocalDate

actual fun todayLocalDate(): LocalDate {
    val jvmDate = java.time.LocalDate.now()
    return LocalDate(jvmDate.year, jvmDate.monthValue, jvmDate.dayOfMonth)
}

actual fun nowMillis(): Long = System.currentTimeMillis()

actual fun formatDate(millis: Long): String =
    java.text.SimpleDateFormat("d MMMM", java.util.Locale("ar")).format(java.util.Date(millis))
