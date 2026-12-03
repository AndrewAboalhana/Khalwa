package com.aa.khalwa.navigation

import kotlinx.serialization.Serializable

@Serializable data object TodayRoute
@Serializable data object BookRoute
@Serializable data object JourneyRoute
@Serializable data class ReaderRoute(val ref: String)
