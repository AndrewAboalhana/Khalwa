package com.aa.khalwa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aa.khalwa.data.initContentDb
import com.aa.khalwa.designsystem.components.GlassTabBar
import com.aa.khalwa.designsystem.components.TabItem
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.feature.prepare.PrepareScreen
import com.aa.khalwa.feature.placeholder.PlaceholderScreen
import com.aa.khalwa.feature.book.BookScreen
import com.aa.khalwa.feature.book.ChapterPickerScreen
import com.aa.khalwa.feature.done.DoneScreen
import com.aa.khalwa.feature.journey.JourneyScreen
import com.aa.khalwa.feature.reader.ReaderScreen
import com.aa.khalwa.feature.reflection.ReflectionScreen
import com.aa.khalwa.feature.today.TodayScreen
import com.aa.khalwa.navigation.*

@Composable
fun App() {
    KhalwaTheme {
        var dbReady by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { initContentDb(); dbReady = true }
        if (!dbReady) { PrepareScreen(); return@KhalwaTheme }

        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val dest = entry?.destination
        val selected = when {
            dest?.hasRoute<BookRoute>() == true -> "book"
            dest?.hasRoute<JourneyRoute>() == true -> "journey"
            else -> "today"
        }
        val tabs = listOf(TabItem("journey", "رحلتي"), TabItem("book", "الكتاب"), TabItem("today", "النهارده"))
        Box(Modifier.fillMaxSize().background(KhalwaTheme.colors.bg).safeDrawingPadding()) {
            NavHost(nav, startDestination = TodayRoute) {
                composable<TodayRoute> { TodayScreen(onOpenReader = { nav.navigate(ReaderRoute(stopId = it)) }) }
                composable<BookRoute> { BookScreen(onOpenBook = { nav.navigate(ChapterPickerRoute(it)) }) }
                composable<ChapterPickerRoute> { e ->
                    ChapterPickerScreen(
                        bookId = e.toRoute<ChapterPickerRoute>().bookId,
                        onBack = { nav.popBackStack() },
                        onOpenChapter = { b, ch -> nav.navigate(ReaderRoute(bookId = b, chapter = ch)) },
                    )
                }
                composable<JourneyRoute> {
                    JourneyScreen(onStartToday = { nav.navigate(TodayRoute) { launchSingleTop = true } })
                }
                composable<DoneRoute> { DoneScreen(onBackToToday = { nav.popBackStack(TodayRoute, inclusive = false) }) }
                composable<ReaderRoute> { e ->
                    ReaderScreen(
                        route = e.toRoute<ReaderRoute>(),
                        onBack = { nav.popBackStack() },
                        onFinish = { nav.navigate(ReflectionRoute(it)) },
                    )
                }
                composable<ReflectionRoute> { e ->
                    ReflectionScreen(
                        stopId = e.toRoute<ReflectionRoute>().stopId,
                        onBack = { nav.popBackStack() },
                        onDone = { nav.navigate(DoneRoute) { popUpTo<TodayRoute>() } },
                    )
                }
            }
            val showTabs = dest?.hasRoute<ReaderRoute>() != true && dest?.hasRoute<ReflectionRoute>() != true && dest?.hasRoute<DoneRoute>() != true && dest?.hasRoute<ChapterPickerRoute>() != true
            if (showTabs) GlassTabBar(
                items = tabs, selected = selected,
                onSelect = { key ->
                    nav.navigate(when (key) { "book" -> BookRoute; "journey" -> JourneyRoute; else -> TodayRoute }) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
