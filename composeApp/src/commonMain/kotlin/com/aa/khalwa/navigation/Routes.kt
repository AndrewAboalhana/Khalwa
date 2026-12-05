package com.aa.khalwa.navigation

import kotlinx.serialization.Serializable

@Serializable data object TodayRoute
@Serializable data object BookRoute
@Serializable data object JourneyRoute
@Serializable data class ReaderRoute(val stopId: String = "", val bookId: Long = 0, val chapter: Int = 0, val verse: Int = 0)
@Serializable data class ReflectionRoute(val stopId: String)
@Serializable data object DoneRoute
@Serializable data class ChapterPickerRoute(val bookId: Long)
@Serializable data object SettingsRoute
@Serializable data object SearchRoute
@Serializable data object LectionaryRoute
