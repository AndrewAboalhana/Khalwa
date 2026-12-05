# Analytics decision (T19)

Choice: **Firebase Analytics, anonymous counters only**, opt-out in Settings ("إحصائيات مجهولة"), default on.

What is sent: event names with coarse values: `onboarding_done` (goal, reminder on/off), `reading_completed` (plan mark/church, reflection audio/text/none), `plan_changed` (plan).
What is never sent: verse text, reflections, audio, free text, user ids, names, contacts. No advertising id use; no custom user properties.

Enabling: `androidApp/google-services.json` (project "khalwa") is committed, so analytics is on in all Android builds. It holds client identifiers only; restrict the API key to com.aa.khalwa in Google Cloud Console. Remove the file to build with analytics off.
iOS: Firebase iOS SDK via Swift Package Manager (iosApp/project.yml), `iosApp/iosApp/GoogleService-Info.plist` is committed, and `FirebaseBridge.swift` forwards `Telemetry` events.
Note: both Firebase config files were downloaded with Google Analytics disabled for the project (`IS_ANALYTICS_ENABLED=false`, no `analytics_service`). Enable Google Analytics in Firebase console (Project settings > Integrations), then re-download and replace both files.
Privacy policy text must mention the counters above (see docs/RELEASE.md).
