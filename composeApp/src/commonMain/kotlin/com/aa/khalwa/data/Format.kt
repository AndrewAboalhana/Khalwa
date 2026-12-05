package com.aa.khalwa.data

fun Int.toArabicDigits(): String =
    toString().map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

/** "٨:٣٠ ص" style time for the reminder UI. */
fun formatTime(hour: Int, minute: Int): String {
    val h12 = (hour % 12).let { if (it == 0) 12 else it }
    val mm = minute.toString().padStart(2, '0').map { '٠' + (it - '0') }.joinToString("")
    return "${h12.toArabicDigits()}:$mm ${if (hour < 12) "ص" else "م"}"
}

/** Search form of Arabic text: no diacritics; alef/yeh/teh-marbuta unified. Keep in sync with tools/add_text_plain.py. */
fun normalizeArabic(s: String): String = buildString {
    for (ch in s) {
        when {
            ch in '\u064B'..'\u065F' || ch == '\u0670' || ch in '\u06D6'..'\u06ED' || ch == '\u0640' -> Unit
            ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> append('ا')
            ch == 'ى' -> append('ي')
            ch == 'ة' -> append('ه')
            else -> append(ch)
        }
    }
}
