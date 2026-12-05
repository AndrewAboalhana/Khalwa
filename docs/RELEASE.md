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
