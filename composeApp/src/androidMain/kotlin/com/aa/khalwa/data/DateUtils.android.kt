package com.aa.khalwa.data

import kotlinx.datetime.LocalDate

actual fun todayLocalDate(): LocalDate {
    val jvmDate = java.time.LocalDate.now()
    return LocalDate(jvmDate.year, jvmDate.monthValue, jvmDate.dayOfMonth)
}

actual fun nowMillis(): Long = System.currentTimeMillis()
