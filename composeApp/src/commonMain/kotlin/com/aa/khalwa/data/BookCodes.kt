package com.aa.khalwa.data

/** USFM book code -> book id in content.db (canonical Protestant order, 1..66). */
object BookCodes {
    private val codes = (
        "GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA PRO ECC SNG ISA JER LAM EZK DAN " +
            "HOS JOL AMO OBA JON MIC NAM HAB ZEP HAG ZEC MAL " +
            "MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH 1TI 2TI TIT PHM HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV"
        ).split(" ")

    fun idOf(code: String): Long = (codes.indexOf(code) + 1).toLong().also { require(it > 0) { "Unknown book code $code" } }
}
