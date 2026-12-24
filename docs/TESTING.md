# Playtest plan for 0.7.0

Use the debug APK for local testing. Build commands are in the README. The game saves records and settings locally. No analytics SDK is included.

## Emulator checks completed

- Pixel 9 API 37 at 1080 × 2424. A tap with 664 ms remaining displayed 0.66, awarded 10 points and advanced. A timeout removed one life and waited for Next Round.
- Played through Blackout, Speed Shift and Fakeout. After the last timeout the summary showed round 7 and a new best. A cold launch kept both records.
- Changed all three switches. Stopped and relaunched the activity and verified persisted values. Backgrounded for six seconds mid-countdown, returned to the same round and saw three hearts. Back opened pause.
- 720 × 1280 at 360 dpi. Checked home, countdown, late result and pause. A tap 39 ms past zero displayed a loss.
- JVM tests simulate identical timestamps at 60, 90 and 120 Hz. This does not measure display or touch latency. Audio output was disabled on the emulator.

## Physical-device checks still needed

Try one budget phone and a 120 Hz phone. Check frame pacing, touch response, haptic intensity, tick alignment and sound levels. Verify silence during Blackout, no extra lives lost from calls or lock/unlock, no repeated result from two fingers, and readable layouts at larger font scales. Check the game with both feedback switches disabled.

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
