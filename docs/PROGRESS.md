# Last Second development tracker

Updated 25 December 2026. Continue development without routine approval stops. Flag material decisions and release risks.

| Phase | Status | Exit criteria |
| --- | --- | --- |
| 1 · Foundation and UI samples | Approved | Installable debug APK, portrait startup, tests and three reviewable samples |
| 2 · Timing and scoring | Complete | Pure Kotlin engine passes threshold, combo, curve, delayed touch and seeded picker tests |
| 3 · Plain prototype | Playable · human review pending | First finger down stops a real timer. Three people try repeated rounds |
| 4 · Full run | Implemented | Three lives, results, restart, personal records and saved best survive relaunch |
| 5 · Tricks | Implemented | 30 challenges in six families, first-time instructions and 10 boss combinations |
| 6 · Feedback | Implemented · hardware check pending | Short effects, vibrations, independent persistent switches and muted play |
| 7 · Art and motion | Implemented · visual review pending | Final mascot, floor, typography, effects and reduced motion reviewed |
| 8 · Tuning | In progress | Five playtesters, physical phones at different refresh rates, interruption and performance checks |
| 9 · Release | Preparation only | Review current store requirements, signing, licensed assets and bundle. Separate approval before publishing |

## Decisions

- Offline portrait Android app with Kotlin, Compose and minimum API 26. No ads or analytics in the prototype.
- Start with a 40 ms Perfect window. Judge touch timestamps independently of frame delivery.
- Include closest stop, first-time cues and close miss feedback. Leave early strikes off until playtests show a need.
- Aim for runs of 60–90 seconds. Revisit difficulty after measuring real play.
- The sample art explores the written brief. The original linked mockups remain unverified.

## Phase 1 verification

- Created Git repository, Gradle wrapper and native Compose application. Initial target and compile API 36.
- Debug build, one JVM navigation test and lint completed. Lint reported zero errors and seven warnings covering dependency and SDK updates, fixed orientation and two skipped lifecycle checks due to an incompatible library lint registry.
- Installed and cold-launched on a Pixel 9 API 37 emulator. Inspected [Home](design/home.png), [Countdown](design/countdown.png) and [Perfect](design/perfect.png). Corrected the clock rotation pivot and checked fresh captures.
- [Artwork and font sources](ASSETS.md). Build and launch instructions are in the [README](../README.md).
- No physical phone testing. All displayed scores and times are samples. Phase 2 will implement timing and scoring. The first playable round is planned for phase 3.

## Phase 2 verification

- Phase 1 visual direction approved. The installed preview remains separate from [the engine](../app/src/main/java/com/akkiei/lastsecond/game).
- Kotlin timing curves use integer microseconds internally and uptime milliseconds for frame and touch inputs. A tap at zero wins. The real-time window closes at 300 ms after zero. A missing tap is distinct from a late one.
- Implemented six ratings, truncated display, combo cap/reset, three lives, ready/result delays, explicit continuation after a lost life, game over and same-round restart after interruption.
- The picker uses 10 ms start increments. Speed changes occur at least one second into the round with at least 1.50 remaining. After round 6, a 1/6 chance of a plain round after a trick and no consecutive plain rounds yield about one plain round in seven.
- Debug APK assembled. All nine JVM tests passed, including [eight engine tests](../app/src/test/java/com/akkiei/lastsecond/game/EngineTest.kt) with a 10,000-round seeded simulation. Run the Gradle checks in the README to reproduce.
- Phase 3 will connect frame and finger-down timestamps to the plain-round prototype. Device input latency, UI lifecycle integration and perceived fairness still need live testing.

## Playable build 0.7.0

- Phases 3–4 connect the engine to finger-down uptime and frame timestamps. The preview navigation was removed. Implemented full runs, pause, replay, close misses, best score, closest stop and summary statistics.
- Phase 5 adds Blackout, Speed shift and Fakeout. Decoys stop independently. The real position changes between Fakeout rounds. Round 13 increases difficulty.
- Phases 6–7 add five effects, haptics, saved switches, reduced motion, Canvas digits, character expressions, floor, speed lines, celebration rays and result motion. [Screenshots](play/) include captures from development checks.
- The debug APK passed signature verification. The release AAB passed ZIP integrity checks and remains unsigned. All 12 current JVM tests passed. Lint reported 0 errors and 10 warnings including SDK and dependency updates, orientation and incompatible lifecycle lint checks.
- Phase 8 [test evidence](TESTING.md) covers emulator play, persistence, interruption and frame pacing. Physical hardware and five-person playtests remain outstanding. No change to the Perfect window or early-tap rules.
- Phase 9 [release preparation](RELEASE.md) includes a draft listing and name collision. Continue using Last Second as directed by the project owner. Nothing was published.

## Phase 8 · 0.8.0

- Retained Last Second as requested. The real clock now displays LATE after zero during the 300 ms listening window. Blackout remains hidden, decoys stop at zero and a tap at exactly zero is still Perfect. Reused timer labels and decoy rates to reduce per-frame allocations.
- Added a non-debuggable playtest build signed locally for installation. APK signature verified. Release bundle rebuilt unsigned. No Play upload.
- Passed 14 JVM and two Android tests. Lint reported 0 errors and 10 warnings. The [rendering checks](TESTING.md) recorded 5 janky frames across 730 host-accelerated emulator frames. Software-rendered results were much worse.
- Remaining checks require physical phones, human playtesting and release decisions. No change to difficulty or the 40 ms Perfect window.

## First physical-device check · 0.8.0

- Installed and launched the playtest APK on Android 17. Observed trick progression, scoring, loss of the last life and the return to Home. See [device measurements](TESTING.md#first-physical-device-session--080).
- Remaining validation includes a lower-end device, sustained high-refresh gameplay, physical feedback and five-person playtesting. No balance changes made.

## Local playtest telemetry · 0.9.0

- Added five tester slots, review by challenge or round, local logging controls, per-tester export and deletion, and an offline report comparing first attempts with later attempts. [Instructions and data dictionary](TELEMETRY.md).
- 17 JVM tests, 3 Android instrumented tests and 1 offline analysis test passed. Lint returned 0 errors and 10 warnings. Verified that an early tap and a timeout survived restart, the system Save picker exported both rows, and a repeated import counted each once. Disabled logging stayed off across restart.
- Updated the connected phone from 0.8.0 in place and verified package version 0.9.0. The phone was left idle. No previous rounds were imported. Current rules and the original three tricks remain unchanged.

## Planned monetization

[ADS-01 and ADS-02](BACKLOG.md) cover the optional rewarded continue and a possible one-time purchase. No ad SDK is integrated.

## Gameplay expansion · 0.10.0

| Milestone | Status |
| --- | --- |
| 9A · Interactive introductions | Implemented with looping demonstrations, explicit acknowledgement and adaptive reminders |
| 9B · Selection | Implemented with persisted recent play, opening variety and shuffled choices |
| 10–15 · Six families | 30 standalone challenges implemented, five in each family |
| 16 · Collection | Preview, practice, per-challenge bests, discovery and 90 stars implemented |
| 17 · Bosses | Ten double-point combinations and eligible boss practice implemented |
| 18 · Validation | Automated checks passed. Human difficulty and replayability review pending |

[Challenge guide](CHALLENGES.md) · [Validation details](TESTING.md) · [Ads backlog](BACKLOG.md)

The build retains high scores, settings and history on upgrade. Collection progress starts fresh. All 30 standalone challenges can be practiced immediately. Progress requires playing a real run. No ad SDK was added and the release bundle remains unsigned.


## 25 December · 0.11.0 (5)

- Initial local playtest review highlighted early stops in Blackout. The sample spans builds and is too small for difficulty changes. Added a repeating count to the standalone lesson and kept the live timer unchanged.
- Added a rocking stopwatch, facial expressions and a Perfect celebration with reduced-motion support.
- Daily Challenge has ten distinct challenges, no consecutive families, three hard rounds at the end and three lives. Each completed round saves locally. The device date controls availability, with no server validation. Tester slots share the daily attempt.
- Classic and Daily results can create a PNG for Android sharing. Added listing graphics, emulator captures and a privacy draft.
- Verified the optional extra life with a Google test ad on the emulator. Keep production ads in the [backlog](BACKLOG.md).
- Updated the Nothing A001T in place over wireless ADB and confirmed version 0.11.0. On-device gameplay review remains open.

## 25 December · 0.11.1 (6)

Added original vector icons beside the Home labels for Play, Daily Challenge, Challenges, Stats and Settings. Verified all five tap targets on the emulator, checked the layout at two display sizes and with increased font scaling, and confirmed the in-place update preserved records on the Nothing A001T. Unit tests and release bundle build passed. Debug lint reported 11 warnings and zero errors.

## Google Play Games · awaiting console setup

- Implemented Play Games Services v2 profile access in Home → Settings. A configured build checks existing authentication. Profile creation requires an explicit tap. Offline play stays available and local scores remain separate from Google identity.
- Compiled the configured APK and bundle with a temporary build-only numeric ID. Inspected the manifest and rebuilt the default variants without Google Play Games. No placeholder build was installed.
- 32 unit tests and six Android tests passed. The profile UI test uses simulated cancellation and retry. Real authentication requires the [console setup](PLAY_GAMES.md), an Android credential and an authorized test account. The phone remains on 0.11.1.

## World leaderboard · awaiting console IDs

- Added a World Leaderboard button for configured builds. The dialog offers Play Games sign-in and opens the native public, all-time Classic standings. Public visibility follows each player's sharing settings.
- Only completed Classic runs with matching player IDs at both ends qualify. No device record backfill, Daily Challenge, practice or continued runs.
- Verified score eligibility, account switching, sign-in retries and leaderboard open failure with simulated responses. Live ranking needs the [Play Games project and Classic leaderboard IDs](PLAY_GAMES.md#world-leaderboard) plus two authorized public testers. The offline phone build remains unchanged.

## 0.11.2 (7) · Android package rename

Changed the application ID and Kotlin namespace to `com.akkiei.lastsecond`. Verified the APK, release bundle and Play Games manifest, including the score provider. The local playtest signing fingerprint is unchanged. All 35 JVM and six Android tests passed. The emulator cold-launched the new package. The existing phone installation remains separate with its original local records.

## Closed testing preparation

Added [Google Groups setup and tester invitation](CLOSED_TESTING.md). Group creation, Play Console configuration and release are pending.

## 0.12.0 (8) · Play Games configuration

- Enabled the supplied Play Games project and Classic leaderboard for debug, playtest and release. Verified both identifiers in the APK and bundle. The offline-only build omits the SDK and internet permission.
- 35 unit tests and six Android tests passed, including simulated account and leaderboard flows. Debug lint reported zero errors and 11 warnings.
- Installed and launched the playtest APK on the Nothing A001T under `com.akkiei.lastsecond`. The previous package remains installed separately. The installed checksum matched.
- Live Google Play Games authentication returned `DEVELOPER_ERROR`. The phone reported the expected project ID, package and signing fingerprint. Verify the Android OAuth credential link and Play Games tester access before retrying. Live score submission and public rankings remain unverified.

## 0.13.0 (9) · Closed testing preparation

- Added a privacy policy link in Settings and a guest sign-in prompt.
- Turned the leaderboard off with `leaderboardEnabled=false` for the closed test. Sign-in and the prompt stay on. An app-owned leaderboard is a later option.
- Play Games sign-in works on the Nothing A001T after adding an Android credential for the debug certificate. A Play-installed build and live score submission remain unverified.
- 37 unit tests and eight Android tests passed. Release lint and bundle build succeeded. The signing script was tested with a throwaway key and the result passed bundletool validation.

## 0.14.0 (10) · Optional rewarded ad

- Added `adsEnabled=true` to include the optional rewarded continue in debug, playtest and release alongside Play Games sign-in. The AdMob IDs for Last Second are configured. `adMobTestAds=true` keeps the sample ad in every build.
- A run continued with an ad counts once toward the guest sign-in prompt.
- Unit tests, release lint, the release bundle and eight Android tests passed. On an emulator, a sample ad after round six gave one life in round seven, with no second offer.
- Not verified: consent form in regions that require it, a physical phone, and live ad units.

## Release checklist · 0.14.0 (10)

| Step | Status |
| --- | --- |
| 1. Play Games sign-in | Working for local builds. Verify on a Play install. |
| 2. Worldwide leaderboard | Off for this release. See LEAD-01 in the backlog. |
| 3. Store listing | Files in `docs/store/upload`. Console entry pending. |
| 4. Privacy policy | Live on GitHub Pages. The AdMob update goes live after merging. |
| 5. Data safety and content rating | [Answers prepared](PLAY_CONSOLE.md). Console forms pending. |
| 6. Signed release bundle | Run `tools/sign-release.sh`. The 0.12.0 bundle lacks the privacy link and sign-in prompt. Upload key backup pending. |
| 7. Closed testing | [Group and track setup](CLOSED_TESTING.md) pending. |
| 8. Production AdMob | IDs configured and test ads on. Consent message and AdMob approval pending. |
| 9. Tester feedback | Closed test pending. |
| 10. Production access | Pending testing and owner approval. |
