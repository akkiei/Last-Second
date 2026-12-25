# Playtest plan for 0.11.0

Use the playtest APK for local gameplay checks. Build commands are in the README. The game saves records and settings locally. Use a separate [local tester slot](TELEMETRY.md) per participant. No analytics SDK is included.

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

The script installs the playtest APK, restarts the app and samples four seconds of the first countdown three times. It expects the default 1080 × 2424 Pixel 9 portrait layout at 420 dpi. The playtest and debug APKs use the same application ID and signing key on this machine.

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
