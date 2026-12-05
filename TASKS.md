# Khalwa — task board

Legend: [x] done and CI-green, [~] code done, an external step remains (see notes in docs/), [ ] not started.
 (everything is in scope, nothing is dropped)

Working rules for Claude Code
- One task at a time, in order. Build (`./gradlew :composeApp:assembleDebug`) and commit before starting the next. Never leave a red build.
- After each task: 3-line report to Andrew (what changed, what you verified, what is next). Keep checkboxes below up to date.
- Follow CLAUDE.md (voice rules, MVI, tokens, RTL). Designs: Figma file key in CLAUDE.md §6 (read frames with the Figma MCP if connected).
- Order = priority. Android first, but iOS parity is a real task (T16), not optional.
- Target: T1–T10 = Android MVP in ~2 days of focused work. T11+ follow immediately after, same repo, same rules.

## Phase 1 — Android MVP (Day 1)
- [x] **T1 Green build + CI.** `assembleDebug` passes locally and in GitHub Actions (jobs: android, ios-simulator, ios-unsigned-ipa). Fix versions in `gradle/libs.versions.toml` if needed. Today screen runs on the emulator: RTL, Cairo, tab bar. *Done when:* APK installs, CI android job green, iOS jobs at least reach the xcodebuild step or you report the exact blocker.
- [x] **T2 Content DB.** Run `python tools/build_content_db.py` (Van Dyck USFM from ebible.org → `composeApp/src/commonMain/composeResources/files/content.db`). Copy it to the databases dir on first launch (Android now; iOS in T16) before `ContentDatabase` opens; show screen B while copying. *Done when:* 66 books, ~31,100 verses, John 3:16 shows with diacritics in a debug log/screen.
- [x] **T3 Reading logic.** `PlanRepository` reads `files/stops_mark.json` (61 stops, already written; draft needs church review). One stop per reading day; `reading_day` progress in `user.db`; weekly streak (goal 2/3/4, default 3; total goal-weeks never reset; missed days never shown as failure). Unit tests for streak logic. Today screen uses real data.
- [x] **T4 Reader (screen 3).** Chapter text from `content.db` for the stop's verse range, Amiri, verse numbers gold-ink, user font scale 18–36sp persisted in `setting`, font-size sheet (N), verse actions sheet (O: highlight, note, copy, share), "كمّلت القراية" → Reflection.
- [x] **T5 Reflection (screen 4).** Android `AudioRecorder` (expect/actual), RECORD_AUDIO permission + denied sheet (E), audio file path + optional text in `reflection`, prompts from the stop's `prompts` (أصلّي / أطبّق / لاحظت), text fallback (F), delete confirm (S). Transcription is T15.

## Phase 1 — Android MVP (Day 2)
- [x] **T6 Done (5) + Journey (6)** with empty state (G) and welcome-back after absence (H, "رجعت. حلو.", shows total goal-weeks).
- [x] **T7 Book tab (K) + chapter picker (L)** → opens Reader for free reading.
- [x] **T8 Onboarding (1, I, J).** Goal chips, reminder time, daily local notification (WorkManager/AlarmManager, POST_NOTIFICATIONS permission), one gentle notification a day.
- [x] **T9 Settings (M) + states.** Settings (reminder time, font size, notifications toggle, my reflections, about, wipe data with confirm), offline banner (Q), generic error (D), Splash (A), Skeleton (C). Add the entry point to Settings (gear on Today; also update Figma).
- [x] **T10 Polish.** Tab icons (SVG → Compose resources), copy review against voice rules, edge-to-edge insets, release signing config, adaptive app icon from the logo.

## Phase 2 — rest of the product (all in scope, start right after T10)
- [x] **T11 Dark theme.** Draw/verify every screen in dark (tokens exist in `docs/tokens.json`), follow system, manual override in Settings.
- [x] **T12 Search (screen P).** Verse search over `content.db` (add FTS5 index to the DB build), results → Reader at that verse; diacritics-insensitive matching.
- [x] **T13 Katameros lectionary.** Ktor client to the Katameros API (Arabic) for the day's readings alongside the Mark plan; cache offline; plan switcher.
- [~] **T14 Sync/backup + update prompt (R, T).** DECIDED: data is local-only for the MVP (no backend). Decide with Andrew: backend (Ktor) vs. device backup only. Then implement sync error state (R) and update prompt (T, Play in-app updates on Android).
- [~] **T15 Voice transcription.** Platform STT or on-device Whisper/WhisperKit on top of the saved audio; failure falls back to F (audio kept, user types). Do not promise accuracy on Egyptian speech.
- [~] **T16 iOS parity.** First-launch DB copy on iOS, mic/notification permissions, audio recorder actual, notification scheduling actual, run on simulator via CI (screenshots per screen). Real device/TestFlight needs an Apple Developer account (Andrew has none): until then use the unsigned IPA + Sideloadly. Never use Vodafone's enterprise certificate.
- [ ] **T17 Design system cleanup.** Figma variables + components from `docs/tokens.json`, mirror new states into Claude Design, fix known nits (bidi time text, Arabic zero glyph).
- [~] **T18 Quality.** Unit tests for ViewModels/repositories, UI smoke tests, accessibility (font scaling, TalkBack), RTL QA on small/large screens, performance check on a low-end device.
- [~] **T19 Analytics.** Choose and add privacy-first analytics (nothing identifying) or explicitly none; document the decision.
- [~] **T20 Release (Android).** Play Console account, privacy policy page, store listing (Arabic), screenshots, signed AAB, internal testing track.
- [~] **T21 DONE (draft, needs church review): all four Gospels as plans: Mark 61, Matthew 63, Luke 62, John 50 stops, generated and validated by `tools/gen_stops_gospels.py` (Mark by `gen_stops_mark.py`); per-plan progress; review sheets in docs/stops_*_review.md. More content.** Next books/plans after Mark (same JSON format), Mark stops reviewed and corrected by church reviewer.
- [ ] **T22 Packs.** Downloadable, removable packs for commentaries, Synaxarium, Agpeya (after the legal call), and the deuterocanon (OCR + review).
- [ ] **T23 Groups ("شلة", phase 2 product).** Shared progress, gentle nudges, no shaming; unhide the 4th tab only when ready.
- [ ] **T24 Ask (phase 3 product).** Questions on a passage with commentary packs as sources.

## Parallel work (no code, Andrew + reviewers)
- [ ] Church review of `docs/stops_mark_review.md`; send corrections back to update `tools/gen_stops_mark.py` then regenerate `stops_mark.json`.
- [ ] Legal call on commentaries / Synaxarium / Agpeya / deuterocanon sources.
- [ ] Google Play Console account, privacy policy text.
- [ ] Decide analytics (T19) and sync approach (T14).

## Prompt to start Claude Code
> Read CLAUDE.md and TASKS.md in full. Do T1: make `./gradlew :composeApp:assembleDebug` pass (read the Gradle error first, fix versions in gradle/libs.versions.toml if needed), run on the emulator, commit. Report in 3 lines and continue to T2 only if the build is green.
