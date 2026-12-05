package com.aa.khalwa.data

fun Int.toArabicDigits(): String =
    toString().map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")
