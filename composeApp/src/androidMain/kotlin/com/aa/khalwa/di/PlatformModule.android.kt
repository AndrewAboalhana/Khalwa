package com.aa.khalwa.di

import com.aa.khalwa.core.audio.AndroidAudioRecorder
import com.aa.khalwa.core.audio.AndroidTranscriber
import com.aa.khalwa.core.audio.AudioRecorder
import com.aa.khalwa.core.audio.Transcriber
import com.aa.khalwa.core.notifications.AndroidReminderScheduler
import com.aa.khalwa.core.notifications.ReminderScheduler
import com.aa.khalwa.data.AndroidDriverFactory
import com.aa.khalwa.data.DriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<DriverFactory> { AndroidDriverFactory(androidContext()) }
    factory<Transcriber> { AndroidTranscriber() }
    factory<AudioRecorder> { AndroidAudioRecorder(androidContext()) }
    single<ReminderScheduler> { AndroidReminderScheduler(androidContext()) }
}
