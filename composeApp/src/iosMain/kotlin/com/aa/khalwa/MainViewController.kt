package com.aa.khalwa

import androidx.compose.ui.window.ComposeUIViewController
import com.aa.khalwa.di.initKoin

fun MainViewController() = ComposeUIViewController(configure = { initKoin() }) { App() }
