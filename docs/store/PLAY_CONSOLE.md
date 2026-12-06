# Play Console: every answer, ready to paste

Contact email everywhere: **Kotlinaizer@gmail.com**. App name: **خلوة — قراية الكتاب المقدس** (30 chars max). Package: `com.aa.khalwa`.

## 0. Before you start
- Developer account: $25 one-time, identity verification (personal account needs ID + a payment profile).
- **Check the current testing rule in the Console:** new personal accounts have had to run a *closed test with at least 12 testers for 14 days* before they can apply for production. Confirm what applies to your account when you create it. Plan for it: start the closed test as soon as the first AAB is uploaded.
- Privacy policy URL must be a public web page. `docs/store/privacy-policy.md` is ready. Easiest: GitHub repo → Settings → Pages → deploy from branch `main`, folder `/docs`; the URL becomes `https://andrewaboalhana.github.io/Khalwa/store/privacy-policy` (check the exact name in Pages settings; Pages works only after this branch is merged to `main`).
- Release keystore + AAB: see `docs/RELEASE.md`. Use **Play App Signing** (default). Run `./gradlew :androidApp:bundleRelease`. R8/minification is off, so no keep rules are needed yet. targetSdk is 37 (CI-built).

## 1. Store listing (Main store listing)
| Field | Value |
|---|---|
| App name | خلوة — قراية الكتاب المقدس |
| Short description (80) | وقفة قصيرة كل يوم، تقرّبك من الكلمة. بدون ضغط وبدون ذنب. |
| Full description | `docs/store/listing-ar.md` (section "الوصف الكامل") |
| App icon (512×512 PNG) | `docs/store/assets/app-icon-512.png` |
| Feature graphic (1024×500) | `docs/store/assets/feature-graphic-1024x500.png` |
| Phone screenshots (2–8, 1080×1920) | `docs/store/assets/phone-01…06-*.png` (upload all 6, in order) |
| Category | Books & Reference |
| Tags | Religion, Bible, Reading |
| Email / Website / Phone | Kotlinaizer@gmail.com / (optional) / (empty) |
| Default language | Arabic (ar). Optionally add English later |

Screenshots are faithful renders of the UI with real Van Dyck text, **not device captures**. Replace them with real captures from your phone when you can (1080×1920 or any 9:16). Store policy requires screenshots that show the real app.

## 2. App content (Policy > App content)
- **Privacy policy:** the public URL above.
- **Ads:** No ads.
- **App access:** All functionality is available without login or special access.
- **Content rating (IARC):** category "Reference, News or Educational" (or "All other app types"). Answer **No** to violence, sexual content, language, controlled substances, gambling, user-generated content shared with others, location sharing, and purchases. Expected rating: Everyone. (Religious content is not a rating factor in IARC.)
- **Target audience:** 13+ (choose 13–15, 16–17, 18+). Not designed for children, so no Families policy.
- **News app:** No. **COVID-19 app:** No. **Government app:** No. **Financial features:** none. **Health features:** none.
- **Advertising ID:** the app does **not** use it. Declare "No". The Firebase config does not request it.

## 3. Data safety form
Does the app collect or share user data? **Yes, it collects.** Is all data encrypted in transit? **Yes** (HTTPS only). Can users request deletion? **Yes, in-app: Settings → wipe data** (local data) and uninstall.

| Data type | Collected | Shared | Optional | Purpose |
|---|---|---|---|---|
| App activity → App interactions (event counters) | Yes | No | **Yes** (Settings → إحصائيات مجهولة) | Analytics |
| Device or other IDs → (Firebase app-instance ID) | Yes | No | Yes (same switch) | Analytics |
| App info and performance → Diagnostics | Only if you add Crashlytics; **not now** | | | |
| Audio (voice recordings) | **No.** Stays on the device, never sent | | | |
| Personal info, location, contacts, photos, files, messages, financial, health | No | | | |

Notes for the form: data processed by Google (Firebase) on your behalf is not "sharing". Firebase also receives approximate country, device model and OS version through the SDK. These fall under the same two rows. Voice recordings and reflections are stored only in the app's private storage.

## 4. Permissions declarations
- `RECORD_AUDIO`: core feature (voice reflection). Recording starts only when the user taps the mic button. Not used in the background.
- `POST_NOTIFICATIONS`: one gentle daily reminder, user-controlled.
- `RECEIVE_BOOT_COMPLETED`: re-schedules the daily reminder after reboot.
- `INTERNET`: church readings (Katameros API) and anonymous analytics.
- No foreground service, no exact-alarm, no background location, no SMS/call log.

## 5. Release
1. Production or Closed testing → Create release → upload the signed `.aab` (versionCode 1, name 0.1.0).
2. Release notes (Arabic): "أول إصدار تجريبي: قراءة الأناجيل الأربعة بوقفات يومية، تأمل بالصوت، قراءات الكنيسة، وضع داكن."
3. Countries: Egypt first, then all Arabic-speaking and diaspora countries.
4. Pricing: Free.
5. Bump `versionCode` in `androidApp/build.gradle.kts` for every upload.

## 6. Risk to know about
Religious-content apps are allowed. Keep the store text factual. The commentary/Synaxarium packs are not shipped, so no third-party content rights are claimed. Bible text is Van Dyck (public domain). The Katameros API is a third-party service: check its terms before heavy use.
