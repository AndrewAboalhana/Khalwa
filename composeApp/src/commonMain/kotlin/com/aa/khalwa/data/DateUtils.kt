package com.aa.khalwa.data

import kotlinx.datetime.LocalDate

expect fun todayLocalDate(): LocalDate

expect fun nowMillis(): Long

/** Short Arabic date such as "٥ ديسمبر", from epoch millis in the device time zone. */
expect fun formatDate(millis: Long): String
