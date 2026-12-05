package com.aa.khalwa.di

import com.aa.khalwa.core.audio.AudioRecorder
import com.aa.khalwa.core.audio.IosAudioRecorder
import com.aa.khalwa.core.audio.IosTranscriber
import com.aa.khalwa.core.audio.Transcriber
import com.aa.khalwa.core.notifications.IosReminderScheduler
import com.aa.khalwa.core.notifications.ReminderScheduler
import com.aa.khalwa.data.DriverFactory
import com.aa.khalwa.data.IosDriverFactory
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<DriverFactory> { IosDriverFactory() }
    factory<AudioRecorder> { IosAudioRecorder() }
    factory<Transcriber> { IosTranscriber() }
    single<ReminderScheduler> { IosReminderScheduler() }
}
