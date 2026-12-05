# Analytics decision (T19)

Choice: **Firebase Analytics, anonymous counters only**, opt-out in Settings ("إحصائيات مجهولة"), default on.

What is sent: event names with coarse values: `onboarding_done` (goal, reminder on/off), `reading_completed` (plan mark/church, reflection audio/text/none), `plan_changed` (plan).
What is never sent: verse text, reflections, audio, free text, user ids, names, contacts. No advertising id use; no custom user properties.

Enabling: Firebase is opt-in at build time. Create a Firebase project, register `com.aa.khalwa`, put `google-services.json` in `androidApp/` (gitignored). Without it the app builds and runs with analytics off (CI does this).
iOS: not wired yet (needs the Firebase iOS SDK via Swift Package Manager plus `GoogleService-Info.plist`); `Telemetry` is a no-op there until then.
Privacy policy text must mention the counters above (see docs/RELEASE.md).
