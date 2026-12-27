# Playtest plan

## 0.15.0 local verification

- Contact build passed 52 JVM tests and three Python tests. The emulator passed 16 of 17 checks initially. After fixing the demo test’s accessibility lookup, both challenge checks passed on the emulator and phone. The checks cover the static tap cue and live practice for all 33 challenges and 10 bosses.
- For hands-on testing, open Challenges → Contact. Check how easy it is to see the final gap for each object. Compare early, perfect and late attempts. Verify that only the demo shows the timed TAP! cue.

- Built debug, Android tests, playtest, offline playtest, adsTest and the unsigned release bundle. Debug and release lint each reported 11 warnings and zero errors.
- The music build passed 51 JVM tests, 16 Android tests on the emulator and three Python report tests with synthetic exports. The earlier result-screen build also passed two targeted phone checks.
- Simulated successful sign-in displayed “Welcome, Nova!” in the profile panel. Unit coverage includes a missing display name and late replies after account changes. Live greeting verification on a phone is pending.
- Pixel 9 emulator, API 37. Selected Blackout and Unclear in Settings → Playtest feedback, reviewed answers and opened the share chooser. Cancelled without sending. Automated coverage includes editing and dismissing the preview.
- Classic ended on round eight. Completing Google's sample ad restored one life for round nine. The next loss ended the run without a second offer.
- Still open for this version are physical device reward testing, regional consent forms and real tester feedback. The phone sign-in check used the Play build of 0.14.0.

Use the playtest APK for local gameplay checks. Build commands are in the README. The game saves records and settings locally. Use a separate [local tester slot](TELEMETRY.md) per participant. No analytics SDK is included.

### Final local checks · 25 December 2026

- On the API 37 emulator, the three final four-second countdown samples reported 0/243, 0/243 and 0/244 janky frames. The 95th percentiles were 19, 19 and 24 ms. These measurements describe the emulator only.
- At 840 × 1536 and Android font scale 1.4, checked the offline Home, Settings and countdown. Muted audio, disabled vibration and reduced motion survived a restart. Restored the original settings, display and font scale.
- The offline and ads-disabled APKs excluded the advertising ID permission. The leaderboard-enabled variant contained the configured leaderboard ID. Returned to normal flags after checking these builds.
- Confirmed the debug test runs with logging disabled created no attempts database. Tested migration with an isolated version 1 database, deduplication, late callbacks after deletion and slot isolation. Simulated an unavailable ad and display failure. Play Again worked in both cases.
- Verified APK signatures for debug, playtest and adsTest. The closed-build script checked the three standard archives, sample ad units, permissions, store graphics and screenshot count. The release bundle remains unsigned.

### When the phone reconnects

Run `tools/wait-for-phone.sh HARDWARE_SERIAL` for a one-time local USB or wireless check. The script reports model, size, density and installed versions, then posts a Mac notification. It does not install or start an app. Keep the Play copy installed. Only use the separate debug APK for local checks. A live welcome message needs a matching Play Games credential or a newer Play-distributed build.

## Emulator checks completed in 0.7.0

- Pixel 9 API 37 at 1080 × 2424. A tap with 664 ms remaining displayed 0.66, awarded 10 points and advanced. A timeout removed one life and waited for Next Round.
- Played through Blackout, Speed Shift and Fakeout. After the last timeout the summary showed round 7 and a new best. A cold launch kept both records.
- Changed all three switches. Stopped and relaunched the activity and verified persisted values. Backgrounded for six seconds mid-countdown, returned to the same round and saw three hearts. Back opened pause.
- 720 × 1280 at 360 dpi. Checked home, countdown, late result and pause. A tap 39 ms past zero displayed a loss.
- JVM tests simulate identical timestamps at 60, 90 and 120 Hz. This does not measure display or touch latency. Audio output was disabled on the emulator.

## First physical-device session · 0.8.0

Android 17, 1080 × 2392, adaptive display capable of 120 Hz. The locally signed playtest APK installed and cold-launched in 675 ms. Controls remained with the player throughout. Observed round 4 Blackout, round 5 Speed Shift, a Good stop with the expected 30 points, the final timeout and records on return to Home.

A cumulative gfxinfo sample across gameplay and menu transitions showed 4,728 frames, 5 janky frames (0.11%), a 15 ms median, 34 ms p95 and 40 ms p99. The legacy counter reported 3,894 janky frames (82.36%). The two counters disagree substantially. The display reported 90 Hz during play and individual frame intervals included about 11 and 16.6 ms. This session does not establish sustained 120 Hz, perceived smoothness or touch-to-display latency. No app crash was observed.

## Physical-device checks still needed

Compare a budget phone with a verified 120 Hz session. Check frame pacing, touch response, haptic intensity, tick alignment and sound levels. Verify silence during Blackout, no extra lives lost from calls or lock/unlock, no repeated result from two fingers, and readable layouts at larger font scales. Check the game with both feedback switches disabled.

## Five-person playtest

Let each player discover the rules without coaching. Time runs from Play to Game Over and exclude pauses. Record the first three runs if the player chooses to continue. Do not require a replay.

| Player | Device / Hz | Run lengths | Perfects / rounds | Replayed freely? | Confusing trick or missed input |
| --- | --- | --- | --- | --- | --- |
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |

Target 60–90 seconds. Preserve the 40 ms Perfect window until there are observations. Review early tapping, perceived fairness and willingness to retry before adding penalties or new modes.

## Rendering notes

Two short debug emulator samples from dumpsys gfxinfo showed 84/565 janky frames before moving countdown drawing to Canvas and 69/539 afterwards. The 95th percentile changed from 57 ms to 53 ms. The sessions included menu transitions and screenshots. Use a physical release build and repeated trials to judge performance before changing timing rules.

## Phase 8 checks for 0.8.0

All 14 JVM tests and two Android instrumented tests passed. The Android tests dispatch a touch with a 450 ms delivery delay and exercise backgrounding, activity recreation, a timeout and explicit continuation. The first test allows 200 ms of scheduling variation and checks event-time handling. The JVM tests verify the exact rating boundaries. Run on a dedicated test emulator with no other connected devices.

```sh
./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:assemblePlaytest
tools/check-countdown.sh emulator-5554
```

The script installs the playtest APK, restarts the app and samples four seconds of the first countdown three times. It expects the default 1080 × 2424 Pixel 9 portrait layout at 420 dpi. The current debug APK uses a separate .debug application ID. Playtest shares the Play package and must stay on the emulator when a Play-signed copy is installed on the phone.

| Pixel 9 API 37 rendering mode | Janky frames / total | 95th percentile |
| --- | --- | --- |
| SwiftShader, single manual sample | 37 / 209 | 53 ms |
| Host GPU, trial 1 | 2 / 244 | 27 ms |
| Host GPU, trial 2 | 1 / 245 | 29 ms |
| Host GPU, trial 3 | 2 / 241 | 17 ms |

Host GPU trials used the Android emulator with `-gpu host` on Apple M3 Pro. Rendering mode materially changed these results. Physical input and display delay remain unmeasured. See the [late indicator capture](play/grace.png).

## 0.10.0 expansion checks

- 24 JVM tests passed. Coverage includes all 30 challenges and 10 bosses at standard and hard strength, monotonic timing and finish boundaries, scoring, reminders, mastery, collection persistence, seeded selection and repeat avoidance.
- Four Android tests passed on a Pixel 9 API 37 emulator. The rendering test opens 40 practice configurations, waits for the running phase, delivers a stop and checks that records are unchanged. Other tests cover delayed input, lifecycle interruption, timeout and tester data. An initial timeout in the old round 2 test was corrected by accounting for first-encounter cards. The test checks that a displayed card stays up until acknowledged.
- The offline CSV report test passed. Debug, playtest and unsigned release bundle builds succeeded. Lint reported 0 errors and 10 warnings. APK signature and bundle integrity were checked.
- Manual emulator checks covered the looping Blackout card, short reminders, progress after restart, practice return position, Fuse, Hourglass, target and motion rounds, and a live Chaos boss at round 10. Scripted taps intentionally stopped early to move through the run. These are functional checks only.
- Three four-second first-round samples on a host GPU emulator reported 1/243, 0/243 and 0/242 janky frames. These are classic countdown samples. They do not measure challenge-specific performance on a phone.
- Installed over 0.9.0 on a physical Android 17 phone. Verified cold launch, Home, the collection entry, retained records and the logging indicator. Remaining tests include physical play across all families, sound and haptic feel, reduced motion, lower-end hardware and five-player balance review.

## 0.11.0 verification · Pixel 9 API 37

- Started Daily Challenge, completed Acceleration, force-stopped the app and resumed at Blink with three lives. Played through round ten. The summary and reopened daily panel both showed 60 points, 184 ms closest and no replay option.
- Opened Android's chooser from the daily summary and cancelled. BrandTest verifies the URI authority, read permission and decoded PNG dimensions. No score was sent.
- In the separate adsTest package, allowed the final timeout in round six, selected the optional rewarded test ad and closed it after the reward. Round seven started with one life. Losing that life ended the run with no repeat offer.
- Three four-second countdown samples on a 1080 × 2424 emulator reported 244, 243 and 244 frames, with zero janky frames reported by gfxinfo. These samples do not establish physical-device performance.
- Captured gameplay at 1080 × 1920. Check reduced motion, text scaling, calendar rollover, score sharing with actual target apps and feedback on physical hardware before a public build.
- Final automated checks passed for 29 JVM tests, five Android tests and the offline report test. The delayed-touch test now samples on the main thread without waiting for an idle animation. It passed three additional isolated runs. Debug lint reported zero errors and 11 warnings, including skipped library checks.

### Results screen · 0.15.0

The [Classic record](play/game-over.png) and [Daily result](play/daily-score.png) use a shared score panel. Verified with a scripted 270-point record on Nothing A001T in the separate debug app and on the emulator, including a compact display at increased font scale. The Classic example supplies a simulated ad offer for layout testing. No live ad was opened. The Play installation remains on 0.14.0.

### Round pacing and physical checks · 25 December 2026

The complete 13-test debug suite passed on both the Nothing A001T and the API 37 emulator. Coverage includes all 40 practice and boss configurations, delayed finger-down events, activity recreation, timeout, history migration, profile simulations, ad failure and result layouts. The new UI test turns on Wait for next round, holds a successful result through recreation beyond the usual advance time, advances to round two and restores the original preference. Unit tests cover stray taps, unchanged scoring and automatic endings in both modes.

The phone reported 90 Hz before the first hardware test. This is a display snapshot, not a sustained frame pacing measurement. Verify TalkBack speech, sound and vibration by ear and feel, lower-end hardware, a sustained 120 Hz run, real Google profile greeting and actual sample ad playback separately. Test controls do not establish live service status.

### My Records and permanent Next Round

47 JVM tests, 14 emulator tests and three report tests passed. Two targeted tests passed on Nothing A001T for trophy navigation separate from View Stats and waiting through recreation without a switch. The emulator completed a four-round Classic run with logging off. After a force-stop and relaunch, My Records showed 30 points, 204 ms closest, four rounds and zero Perfects. Unit tests cover ties, top ten ordering, invalid history and a continue replacing the initial score.

### Round result design checks

OutcomeStyleTest checks nine distinct backgrounds, the microsecond boundaries including a 1 µs early stop, the 20 ms near miss and the Sweet Spot rule. OutcomeTest renders the nine screens in reduced motion, exercises each animation, checks doubled Perfect scoring text and verifies On Target with the practice controls. The [render sheet](play/outcomes.png) uses controlled examples on the emulator. Nothing A001T passed both the outcome test and the Next Round recreation test in the separate debug package.

### Pocket Arcade verification

Checked the encoded loop across the seam. Android playback diagnostics on the emulator showed the same looping MediaPlayer still running after the first loop, paused after Home, then started again on return, during a round and on its result screen. Unit tests check the two-second threshold and Blackout boss levels. The settings test changes Music, relaunches the activity, checks Sound effects stayed unchanged and restores the original preference. Confirm the mix by ear on speakers and headphones and check a full rewarded ad on hardware.

- Jump scare build passed 55 JVM, 17 emulator and three Python tests. Debug and release lint each reported 11 warnings and no errors. Live emulator screenshots showed the ghost below the digits and gone before the final second of the sampled round. Check speaker volume on the phone and compare muted practice with Jump scares disabled.

- Ghost vibration build passed the JVM and 17 emulator checks. Phone vibration history showed a completed 55 ms request during practice, followed separately by the 140 ms timeout effect. Check subjective intensity during hands-on play.

- Scare mix passed 56 JVM tests, 18 emulator tests, three Python tests and the visual appearance and removal test on the phone. All four WAV files match the packaged APK. Physical speaker balance remains a listening check.

## 26 December · gameplay and duel checks

60 JVM tests and three Python tests passed. The emulator passed the full 19-test suite plus the additional interruption check. Both scare tests passed again after clipping the preview grid. The phone passed the challenge, boss and five-round link tests. Confirmed image rendering in the emulator and opened an explicit version-one duel URI. Debug and release lint reported zero errors and 11 warnings each. The leaderboard-enabled playtest also compiled. Weekly Play Games behavior used a test double and still needs a live account check when enabled.

Manual checks still needed include speaker balance, cross-phone link handling by messaging apps, perceived challenge difficulty and accessibility feedback. Links are unverified custom URIs intended for casual play. Paste the shared text in Friend Duel when a messenger does not open the link.

### 0.16.0 (12) · 26 December 2026

Passed 60 JVM tests, 20 instrumented emulator tests, four physical phone tests (OutcomeTest, DuelFlowTest and ChallengeFlowTest), and three Python report tests. Debug and release lint each returned zero errors and 11 warnings. Verified APK signatures and version metadata for debug, playtest and adsTest. The archive, ad configuration, ranking flag, store assets and local checksums passed. The leaderboard-enabled playtest compiled separately. The phone debug install matched the local APK. Live Google authentication, production ads and publication were outside this run.

- [Physical phone walkthrough of 0.16.0](PHONE-0.16.0.md) covered Classic, the test reward, replay, practice, both duel turns, Daily, records and Settings. Real sign-in remains unverified.

### 0.17.0 (13) · 27 December 2026

- Passed 65 JVM, 21 Android emulator and three Python tests. Both lint variants had 0 errors and 11 warnings. Standard and leaderboard-enabled playtest builds compiled. APK signatures, archive checks, sample ad checks and versioned SHA-256 checks passed. The installed emulator APK matched the debug archive.
- Played [Classic through Egg Drop](play/arcade/classicEnd17.png). The [report](play/arcade/classicReport17.png) showed one scored round in five, three timeouts, 20% accuracy and 2537 ms mean absolute error over the two taps.
- Passed a bomb between two players, scored 30, eliminated the second player and opened the winner’s report. The automated three-player handoff also passed activity recreation. In Haunted Clock the six round scores were 30, 10, 30, 30, 0 and 60. The report showed 83% accuracy and a 534 ms error. In The Watcher, verified the eye opening, hidden countdown and two-miss defeat. Android package updates interrupted two early emulator attempts. Both exits were attributed to updates by Android. Relaunch and subsequent runs passed.
- After wireless reconnection the installed Nothing A001T debug APK matched the local SHA-256. Three targeted tests passed for Arcade handoff and horror reports, Classic and Daily summaries with replay, and Friend Duel. Human assessment of performance, sound and haptics remains pending.
- Friend Duel link update — Android recognized the complete HTTPS invitation, and the five-round import and rematch test passed on both the emulator and Nothing A001T. Chrome on the phone invoked the debug app from the live invitation page. Individual chat apps were not tested.
- Arcade menu update — 66 unit tests and three targeted emulator tests passed. Verified invitation → Friend Duel → Android Back → Arcade Modes → Home on the emulator. Installed and verified the debug APK by SHA-256 on the Nothing A001T. The new menu has not been exercised on the phone.
