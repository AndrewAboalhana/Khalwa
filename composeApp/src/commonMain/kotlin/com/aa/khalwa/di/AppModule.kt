package com.aa.khalwa.di

import com.aa.khalwa.data.BibleRepository
import com.aa.khalwa.data.DriverFactory
import com.aa.khalwa.data.PlanRepository
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase
import com.aa.khalwa.feature.book.BookViewModel
import com.aa.khalwa.data.katameros.KatamerosRepository
import com.aa.khalwa.feature.done.DoneViewModel
import com.aa.khalwa.feature.lectionary.LectionaryViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import com.aa.khalwa.feature.journey.JourneyViewModel
import com.aa.khalwa.feature.onboarding.OnboardingViewModel
import com.aa.khalwa.feature.reader.ReaderViewModel
import com.aa.khalwa.feature.search.SearchViewModel
import com.aa.khalwa.feature.settings.SettingsViewModel
import com.aa.khalwa.feature.reflection.ReflectionViewModel
import com.aa.khalwa.feature.today.TodayViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

expect val platformModule: Module

val appModule = module {
    single { ContentDatabase(get<DriverFactory>().content()) }
    single { UserDatabase(get<DriverFactory>().user()) }
    single { BibleRepository(get()) }
    single { UserRepository(get()) }
    single { PlanRepository() }
    single {
        HttpClient {
            install(HttpTimeout) { requestTimeoutMillis = 15_000; connectTimeoutMillis = 8_000 }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; isLenient = true }) }
        }
    }
    single { KatamerosRepository(get(), get()) }
    viewModelOf(::TodayViewModel)
    viewModelOf(::DoneViewModel)
    viewModelOf(::BookViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::LectionaryViewModel)
    viewModelOf(::JourneyViewModel)
    viewModel { params -> ReaderViewModel(params.get(), get(), get(), get()) }
    viewModel { params -> ReflectionViewModel(params.get(), get(), get(), get(), get()) }
}

private var started = false

fun initKoin(config: KoinAppDeclaration? = null) {
    if (started) return
    started = true
    startKoin {
        config?.invoke(this)
        modules(platformModule, appModule)
    }
}
