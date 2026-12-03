package com.aa.khalwa.di

import com.aa.khalwa.data.AndroidDriverFactory
import com.aa.khalwa.data.DriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<DriverFactory> { AndroidDriverFactory(androidContext()) }
}
