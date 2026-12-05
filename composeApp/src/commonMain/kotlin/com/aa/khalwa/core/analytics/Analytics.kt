package com.aa.khalwa.core.analytics

/**
 * Privacy-first usage counters. Only event names and coarse values are sent: never verse text,
 * reflections, audio, ids or anything that identifies a person. See docs/ANALYTICS.md.
 */
interface Analytics {
    fun log(event: String, params: Map<String, String> = emptyMap())
}

object NoAnalytics : Analytics {
    override fun log(event: String, params: Map<String, String>) = Unit
}

/** Global entry point. Platform code installs a real [impl]; the user can switch it off in Settings. */
object Telemetry {
    var impl: Analytics = NoAnalytics
    var enabled: Boolean = true

    fun log(event: String, params: Map<String, String> = emptyMap()) {
        if (enabled) impl.log(event, params)
    }
}
