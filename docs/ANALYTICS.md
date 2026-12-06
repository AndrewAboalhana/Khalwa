# Analytics decision (T19)

Choice: **Firebase Analytics, anonymous counters only**, opt-out in Settings ("إحصائيات مجهولة"), default on.

What is sent: event names with coarse values: `onboarding_done` (goal, reminder on/off), `reading_completed` (plan mark/church, reflection audio/text/none), `plan_changed` (plan).
What is never sent by the app: verse text, reflections, audio, free text, names, contacts, account ids. No advertising id use; no custom user properties.
What the Firebase SDK adds by itself: a pseudonymous app-instance id, device model, OS version, app version, approximate country. This must be declared in Play Data safety (see docs/store/PLAY_CONSOLE.md).

Enabling: `androidApp/google-services.json` (project "khalwa") is committed, so analytics is on in all Android builds. It holds client identifiers only; restrict the API key to com.aa.khalwa in Google Cloud Console. Remove the file to build with analytics off.
iOS: Firebase iOS SDK via Swift Package Manager (iosApp/project.yml), `iosApp/iosApp/GoogleService-Info.plist` is committed, and `FirebaseBridge.swift` forwards `Telemetry` events.
Note: both Firebase config files were downloaded with Google Analytics disabled for the project (`IS_ANALYTICS_ENABLED=false`, no `analytics_service`). Enable Google Analytics in Firebase console (Project settings > Integrations), then re-download and replace both files.
Privacy policy text must mention the counters above (see docs/RELEASE.md).
