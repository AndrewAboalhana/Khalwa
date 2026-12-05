import ComposeApp
import FirebaseAnalytics

/// Forwards the shared Telemetry events to Firebase Analytics. Event names and coarse values only.
final class FirebaseAnalyticsBridge: ComposeApp.Analytics {
    func log(event: String, params: [String: String]) {
        FirebaseAnalytics.Analytics.logEvent(event, parameters: params)
    }
}
