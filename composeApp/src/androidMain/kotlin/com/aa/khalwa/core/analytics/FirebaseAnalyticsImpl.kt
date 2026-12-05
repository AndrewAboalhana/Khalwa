package com.aa.khalwa.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Firebase Analytics, compiled against but only present at runtime when androidApp/google-services.json exists.
 * Without it (e.g. CI or a fresh clone) [create] returns [NoAnalytics] and the app runs normally.
 */
class FirebaseAnalyticsImpl(context: Context) : Analytics {
    private val fa = FirebaseAnalytics.getInstance(context)

    override fun log(event: String, params: Map<String, String>) {
        val b = Bundle()
        params.forEach { (k, v) -> b.putString(k, v) }
        fa.logEvent(event, b)
    }

    companion object {
        fun create(context: Context): Analytics =
            try { FirebaseAnalyticsImpl(context) } catch (_: Throwable) { NoAnalytics }
    }
}
