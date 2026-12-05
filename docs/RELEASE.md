# Android release signing

1. Create a keystore once and back it up somewhere safe (losing it means you can never update the app on Play):

   keytool -genkeypair -v -keystore khalwa-release.jks -alias khalwa -keyalg RSA -keysize 2048 -validity 10000

2. Create `keystore.properties` in the repo root (it is git-ignored):

   storeFile=khalwa-release.jks
   storePassword=...
   keyAlias=khalwa
   keyPassword=...

3. Build: `./gradlew :androidApp:bundleRelease` (AAB for Play) or `:androidApp:assembleRelease` (APK).

R8/minification is off until T20 (needs keep rules for Koin, SQLDelight, kotlinx.serialization).

## Release checklist (T20)
1. Play Console developer account (one-time $25) — Andrew.
2. Host `docs/store/privacy-policy.md` as a public page (GitHub Pages works) and put the URL in the store listing (contact email already set: Kotlinaizer@gmail.com).
3. Create `keystore.properties` + a release keystore (back it up outside the repo); enroll in Play App Signing.
4. `./gradlew :androidApp:bundleRelease` → upload the AAB to the Internal testing track.
5. Fill listing from `docs/store/listing-ar.md`, Data safety form (see ANALYTICS.md), content rating questionnaire.
6. Bump `versionCode` for every upload.
