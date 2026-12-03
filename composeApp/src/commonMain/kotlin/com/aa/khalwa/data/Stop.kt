package com.aa.khalwa.data

import kotlinx.serialization.Serializable

@Serializable
data class StopPrompts(val pray: String, val apply: String, val notice: String)

@Serializable
data class Stop(
    val id: String,
    val order: Int,
    val ref: String,
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val title: String,
    val minutes: Int,
    val context: String,
    val prompts: StopPrompts,
)

@Serializable
internal data class StopsJson(val stops: List<Stop>)
