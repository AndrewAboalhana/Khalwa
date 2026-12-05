package com.aa.khalwa.data

fun Int.toArabicDigits(): String =
    toString().map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

/** "٨:٣٠ ص" style time for the reminder UI. */
fun formatTime(hour: Int, minute: Int): String {
    val h12 = (hour % 12).let { if (it == 0) 12 else it }
    val mm = minute.toString().padStart(2, '0').map { '٠' + (it - '0') }.joinToString("")
    return "${h12.toArabicDigits()}:$mm ${if (hour < 12) "ص" else "م"}"
}
