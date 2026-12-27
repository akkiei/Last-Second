# Last Second development tracker

Updated 27 December 2026. Continue development without routine approval stops. Flag material decisions and release risks.

| Phase | Status | Exit criteria |
| --- | --- | --- |
| 1 · Foundation and UI samples | Approved | Installable debug APK, portrait startup, tests and three reviewable samples |
| 2 · Timing and scoring | Complete | Pure Kotlin engine passes threshold, combo, curve, delayed touch and seeded picker tests |
| 3 · Plain prototype | Playable · human review pending | First finger down stops a real timer. Three people try repeated rounds |
| 4 · Full run | Implemented | Three lives, results, restart, personal records and saved best survive relaunch |
| 5 · Tricks | Implemented | 43 challenges, first-time instructions and 10 boss combinations |
| 6 · Feedback | Implemented · hardware check pending | Short effects, vibrations, independent persistent switches and muted play |
| 7 · Art and motion | Implemented · visual review pending | Final mascot, floor, typography, effects and reduced motion reviewed |
| 8 · Tuning | Emulator and A001T checks passed, player evidence pending | Five playtesters, physical phones at different refresh rates, interruption and performance checks |
| 9 · Release | Closed testing on 0.14.0, local development on 0.17.0 | Review current store requirements, signing, licensed assets and bundle. Separate approval before publishing |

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
| 1. Play Games sign-in | Signed in on the Play-installed 0.14.0 on Nothing A001T. Separate debug credential pending. |
| 2. Worldwide leaderboard | Off for this release. See LEAD-01 in the backlog. |
| 3. Store listing | Files in `docs/store/upload`. Console details unverified. |
| 4. Privacy policy | Verified the live page includes AdMob. Local feedback wording pending publication. |
| 5. Data safety and content rating | [Answers prepared](PLAY_CONSOLE.md). Console responses unverified. The Play APK declares AD_ID. |
| 6. Signed release bundle | Play-signed version 10 verified on phone. Upload key backup unverified. |
| 7. Closed testing | Owner confirmed [closed testing](CLOSED_TESTING.md). Tester counts unavailable. |
| 8. Production AdMob | IDs configured and test ads on. Consent message and AdMob approval pending. |
| 9. Tester feedback | Feedback form and run report ready locally. Awaiting tester responses. |
| 10. Production access | Pending testing and owner approval. |

## 0.15.0 (11) · Local development only

- Step 8. Rewarded ads load while idle in the foreground when consent allows. Failed loads retry after 30 seconds, two minutes and then five minutes. Ads expire after 55 minutes. Pausing stops game sounds and vibration. Google's sample reward passed on the emulator. UMP reported no configured form for this app ID. Verify consent messages and approval before live ads.
- Step 9. Added optional [tester feedback](CLOSED_TESTING.md) and [offline run summaries](TELEMETRY.md). No automatic feedback submission. Keep rankings disabled pending tester feedback.
- Settings and sign-in dialogs greet signed-in players by Play Games display name when available. Check the greeting on a Play-connected phone before rollout and publish the updated privacy wording.
- [Verification](TESTING.md) passed locally. No upload or change to the Play installation.

### Final local checkpoint

- 44 unit tests, 13 Android tests on each of two devices and three offline report tests passed. Both lint checks report 0 errors and 11 warnings. All 40 challenge and boss configurations exercised. See [testing evidence](TESTING.md).
- The Classic history upgrade preserves old attempts. The optional [offers report](TELEMETRY.md) separates eligibility, offers, choices, impressions, rewards, resumes, display failures and Play Again. No real tester data was available for tuning.
- Local release checks passed. The next steps require hardware, five-player observations, tester feedback on rankings, consent configuration, review of updated disclosures and production approval. Do not infer production readiness from emulator results.

### Results screen · 0.15.0

The [Classic record](play/game-over.png) and [Daily result](play/daily-score.png) use a shared score panel. Verified with a scripted 270-point record on Nothing A001T in the separate debug app and on the emulator, including a compact display at increased font scale. The Classic example supplies a simulated ad offer for layout testing. No live ad was opened. The Play installation remains on 0.14.0.

### Phase 8 · Round pacing and accessibility

Added **Settings → Wait for next round** for Classic and Daily. It defaults to off. Holding a result preserves scoring and ignores stray taps until Next Round. Settings switches and the logging control now use the whole labeled row. Lives and result headings have screen reader descriptions. [Device verification](TESTING.md) passed on Nothing A001T and the emulator. No changes to the Play installation or ranking flag.

### Home option B · 0.15.0

[Home](play/home-b.png) now shows Best in a tappable trophy badge, Settings in the upper right and View Stats below the game modes. Both shortcuts open [the records panel](play/home-records.png), including Closest even when logging is disabled. The active logging indicator remains visible. The Play Store installation stays on 0.14.0.

Passed 44 unit tests and 14 emulator tests. Both targeted phone checks passed in the debug app, covering the two Stats shortcuts and the Settings gear. Updated the emulator countdown script for the new Play button position and verified it starts round one.

### My Records and permanent Next Round · 0.15.0

This replaces the earlier Home and round pacing behavior. The Best trophy opens [My Records](play/my-records.png) with the existing Classic best, closest stop and up to ten completed Classic runs recorded from this update onward. View Stats remains a separate playtest tool. Next Round is required between scored rounds, with no setting. Game Over, final Daily results and practice keep their existing exits.

The updated debug APK was installed and verified on Nothing A001T. Play 0.14.0 remains unchanged. See the latest [checks](TESTING.md).

### Round result designs · 0.15.0

Implemented the [nine outcome screens](play/outcomes.png) for Classic, Daily and practice. Each has a distinct palette, clock expression and one-shot reaction. Reduce motion and disabled Android animations show the final pose immediately. Exact hits use On Zero or On Target. Late taps within 20 ms use So Close and still cost a life. Scoring, thresholds and Next Round behavior are unchanged.

Installed the updated debug APK on Nothing A001T and verified the installed SHA-256 against the local build. The Play copy remains on 0.14.0.

### Pocket Arcade · 0.15.0

Integrated the selected C preview as a local looping soundtrack with a separate Music switch. Fresh installs enable music. Upgrades initially follow the existing Sound preference, then Music and Sound effects are independent. Home and Game Over use the full menu mix. Rounds lower the music, the last two seconds lower it further, and Blackout including its boss variants is silent after the fade. Leaving the foreground, displaying a rewarded ad or losing audio focus pauses the player.

The updated debug APK is installed on Nothing A001T and its SHA-256 matches the local file. The Play Store copy remains at 0.14.0. Physical listening and ad transition checks remain open.

## Contact challenges · local 0.15.0

Added Egg Drop, Fist Bump and Bubble Pop to scored runs and practice. The library now has 33 challenges and 99 stars. The original daily sequence stays fixed. [Phone previews](play/contact.png) show the demo paused 35 ms before impact. The debug APK matches the installed phone copy. Play Store 0.14.0 remains unchanged. Human playtesting of the timing windows is pending.

## Jump scares · local 0.15.0

Added an optional ghost and short cartoon yelp on randomly selected timer rounds. [Practice screenshot](play/ghost.png). Verified the debug APK on the phone by SHA-256. The Play release remains at 0.14.0.

## Jump scare vibration · local 0.15.0

A 55 ms pulse accompanies the ghost independently of sound. The Jump scares and Vibration switches both gate the pulse. Verified installation and completed vibration events on the phone. The Play Store app remains unchanged.

## Random ghost placement · local 0.15.0

The ghost uses six positions below the tap instructions and skips the last spot. Practice retries reroll the position and timing. Verified the installed debug APK against the local build and captured an [upper-right appearance](play/ghost.png) on the emulator. All 56 JVM tests and 17 emulator tests passed.

## Random scare mix · local 0.15.0

Added [six visual distractions](play/scares.png) and four short sound effects. Visual, sound and position change independently and skip the previous choice in a run or practice retry. The debug APK on the phone matches the local build. The Play Store copy remains on 0.14.0.

## 26 December · local 0.15.0 (11)

- Added ten Contact challenges. [All 13 Contact lessons](play/contact-all.png) use the scoring clock. The collection now has 43 challenges, 129 stars and 10 bosses. The daily pool stays frozen.
- Added [eight distractions](play/interruptions.png) to the optional scare system. Their sound, vibration and motion respect player settings.
- Added idle and streak reactions, music tempo tied to remaining lives, occasional Mystery introductions, quarter-speed close tap playback, and personal-best comparisons. Exact zero keeps its special celebration.
- Added [Friend Duel](play/duel.png) with pass-and-play, shareable ghost links, a paste fallback and result cards. The local weekly board is under My Records. The Play Games weekly filter is implemented behind the existing leaderboard switch. No public leaderboard submission was enabled.
- Local unranked Classic uses recent mastery to delay Hard, extend reminders and suppress scares on difficult rounds. Summary tips use the latest six outcomes per challenge. Updated the local privacy wording.
- Debug installed and hash-verified on the phone. The Play Store build stays at 0.14.0. No console changes, publishing or external sharing.

### 26 December 2026 · Player walkthrough fixes

- [Retested five findings with screenshots](PLAYER-WALKTHROUGH.md). Leaving a duel asks for confirmation and preserves the completed ghost in memory. New Duel starts over. Each result distinguishes the round score from the running total.
- Early taps give timing advice. The first Classic run now introduces Egg Drop in round five and Fakeout in round six. Best opens personal records. Settings holds the local history tools.
- Passed 60 JVM tests, 20 emulator tests, three Python report tests and three targeted phone tests. Reused the stats icon in Settings and repeated the records and stats navigation test on emulator and phone. Debug and release lint each reported 0 errors and 11 warnings. Closed build checks passed.
- Installed the final debug APK alongside Play 0.14.0 and verified the installed APK hash. No Play release changes.

- Updated [Slow Replay](play/slow-replay.png) with a raised button, replay icon and quarter-speed badge. Verified visibility across result types, playback and return on emulator and phone. The ±100 ms window is unchanged.

### 26 December 2026 · 0.16.0 (12) local build

- Packaged the latest 0.15.0 development changes, including duel handoff recovery, beginner round order, clearer result cues and Slow Replay. No additional gameplay or scoring changes in the version bump.
- Installed the debug update on the Nothing A001T. Its SHA-256 matches the local APK. The Play installation remains at 0.14.0.
- Local APKs, unsigned bundle and checksums are in `build/playtest/0.16.0/`. See [release notes](RELEASE.md). Sample ads remain on and public rankings remain off.

### 26 December 2026 · 0.16.0 phone feedback fixes

- [Emulator retest](PHONE-0.16.0.md#emulator-retest-after-fixes--26-december-2026) covers All-time Best and completed scores, persistent last-round feedback in both summaries, close-tap replay and Google sign-in cancellation. The retry message avoids assigning a cause to an unfinished sign-in.
- 60 unit tests and 20 emulator tests passed. Debug and release lint each returned 0 errors and 11 warnings. Refreshed local build artifacts and checksums. The phone and Play distribution were unchanged during this pass.

- [Phone retest](PHONE-0.16.0.md#physical-phone-retest-after-fixes--26-december-2026) passed for all three fixes with seven additional Android tests. Updated the debug installation and preserved the existing Daily score.

- [Replay dialog](play/replay-dialog-actions.png) now has separate high-contrast Replay and Done buttons with icons. Both emulator UI tests passed, including replay restart, dismissal and Android Back. Installed and hash-verified on the phone. The phone was locked during verification.

### 27 December 2026 · 0.17.0 (13)

- Added [Arcade Modes](ARCADE.md) to Home with Pass the Bomb for 2–6 players, Haunted Clock and The Watcher. They run locally and leave Classic progress and Daily records separate.
- Added optional timing reports on Classic, Daily, practice, Friend Duel and Arcade results. Each local player gets their own bomb report if they took a turn. Daily checkpoints retain timing totals and load older saves.
- Kept the standard sample ads and disabled public rankings. No Play upload or production settings changes.

- [0.17.0 test results](TESTING.md) include 65 JVM and 21 emulator tests. Installed and hash-verified debug 0.17.0 on the Nothing A001T after reconnection. Three targeted device tests passed.
- Friend Duel now shares HTTPS invitations. The [invitation page](duel.html) is live on GitHub Pages. The sending change is installed in the local debug build only.
- Moved Friend Duel to the first slot in [Arcade Modes](ARCADE.md#friend-duel), with matching Back navigation and updated invitation instructions.
