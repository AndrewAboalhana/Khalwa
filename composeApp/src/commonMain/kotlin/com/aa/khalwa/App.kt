package com.aa.khalwa

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import com.aa.khalwa.designsystem.components.OfflineBanner
import com.aa.khalwa.designsystem.components.TabItem
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.resources.Res
import com.aa.khalwa.resources.ic_tab_book
import com.aa.khalwa.resources.ic_tab_journey
import com.aa.khalwa.resources.ic_tab_today
import com.aa.khalwa.feature.onboarding.OnboardingScreen
import com.aa.khalwa.core.network.rememberIsOnline
import com.aa.khalwa.feature.prepare.PrepareScreen
import com.aa.khalwa.feature.search.SearchScreen
import com.aa.khalwa.feature.settings.SettingsScreen
import com.aa.khalwa.feature.splash.SplashScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import com.aa.khalwa.feature.placeholder.PlaceholderScreen
import com.aa.khalwa.feature.book.BookScreen
import com.aa.khalwa.feature.book.ChapterPickerScreen
import com.aa.khalwa.feature.done.DoneScreen
import com.aa.khalwa.feature.journey.JourneyScreen
import com.aa.khalwa.feature.lectionary.LectionaryScreen
import com.aa.khalwa.feature.reader.ReaderScreen
import com.aa.khalwa.feature.reflection.ReflectionScreen
import com.aa.khalwa.feature.today.TodayScreen
import com.aa.khalwa.navigation.*

@Composable
fun App() {
    val userRepo = koinInject<UserRepository>()
    var themeMode by remember { mutableStateOf("system") }
    LaunchedEffect(Unit) {
        themeMode = withContext(Dispatchers.IO) { userRepo.themeMode() }
        com.aa.khalwa.core.analytics.Telemetry.enabled = withContext(Dispatchers.IO) { userRepo.analyticsEnabled() }
    }
    val dark = when (themeMode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    KhalwaTheme(darkTheme = dark) {
        var dbReady by remember { mutableStateOf(false) }
        var splashDone by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { delay(900); splashDone = true }
        LaunchedEffect(Unit) { initContentDb(); dbReady = true }
        if (!splashDone) { SplashScreen(); return@KhalwaTheme }
        if (!dbReady) { PrepareScreen(); return@KhalwaTheme }

        var onboarded by remember { mutableStateOf<Boolean?>(null) }
        LaunchedEffect(Unit) { onboarded = withContext(Dispatchers.IO) { userRepo.isOnboarded() } }
        when (onboarded) {
            null -> { PrepareScreen(); return@KhalwaTheme }
            false -> { OnboardingScreen(onDone = { onboarded = true }); return@KhalwaTheme }
            else -> Unit
        }

        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val dest = entry?.destination
        val selected = when {
            dest?.hasRoute<BookRoute>() == true -> "book"
            dest?.hasRoute<JourneyRoute>() == true -> "journey"
            else -> "today"
        }
        val tabs = listOf(
            TabItem("journey", "رحلتي", Res.drawable.ic_tab_journey),
            TabItem("book", "الكتاب", Res.drawable.ic_tab_book),
            TabItem("today", "النهارده", Res.drawable.ic_tab_today),
        )
        Box(Modifier.fillMaxSize().background(KhalwaTheme.colors.bg).safeDrawingPadding()) {
            NavHost(nav, startDestination = TodayRoute) {
                composable<TodayRoute> { TodayScreen(onOpenReader = { nav.navigate(ReaderRoute(stopId = it)) }, onOpenSettings = { nav.navigate(SettingsRoute) }, onOpenLectionary = { nav.navigate(LectionaryRoute) }) }
                composable<BookRoute> {
                    BookScreen(onOpenBook = { nav.navigate(ChapterPickerRoute(it)) }, onSearch = { nav.navigate(SearchRoute) })
                }
                composable<SearchRoute> {
                    SearchScreen(
                        onBack = { nav.popBackStack() },
                        onOpenVerse = { h -> nav.navigate(ReaderRoute(bookId = h.bookId, chapter = h.chapter, verse = h.verse)) },
                    )
                }
                composable<ChapterPickerRoute> { e ->
                    ChapterPickerScreen(
                        bookId = e.toRoute<ChapterPickerRoute>().bookId,
                        onBack = { nav.popBackStack() },
                        onOpenChapter = { b, ch -> nav.navigate(ReaderRoute(bookId = b, chapter = ch)) },
                    )
                }
                composable<JourneyRoute> {
                    JourneyScreen(
                        onStartToday = { nav.navigate(TodayRoute) { launchSingleTop = true } },
                        onOpenVerse = { b, ch, v -> nav.navigate(ReaderRoute(bookId = b, chapter = ch, verse = v)) },
                    )
                }
                composable<DoneRoute> { DoneScreen(onBackToToday = { nav.popBackStack(TodayRoute, inclusive = false) }) }
                composable<ReaderRoute> { e ->
                    ReaderScreen(
                        route = e.toRoute<ReaderRoute>(),
                        onBack = { nav.popBackStack() },
                        onFinish = { nav.navigate(ReflectionRoute(it)) },
                    )
                }
                composable<LectionaryRoute> {
                    LectionaryScreen(
                        onBack = { nav.popBackStack() },
                        onDone = { nav.navigate(DoneRoute) { popUpTo<TodayRoute>() } },
                    )
                }
                composable<SettingsRoute> {
                    SettingsScreen(
                        onBack = { nav.popBackStack() },
                        onOpenJourney = { nav.navigate(JourneyRoute) { popUpTo<TodayRoute>() } },
                        themeMode = themeMode,
                        onThemeChanged = { themeMode = it },
                        onWiped = { onboarded = false; themeMode = "system" },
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
            if (!rememberIsOnline()) OfflineBanner(Modifier.align(Alignment.TopCenter).padding(horizontal = 20.dp, vertical = 8.dp))
            val showTabs = dest?.hasRoute<ReaderRoute>() != true && dest?.hasRoute<ReflectionRoute>() != true && dest?.hasRoute<DoneRoute>() != true && dest?.hasRoute<ChapterPickerRoute>() != true && dest?.hasRoute<SettingsRoute>() != true && dest?.hasRoute<SearchRoute>() != true && dest?.hasRoute<LectionaryRoute>() != true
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
