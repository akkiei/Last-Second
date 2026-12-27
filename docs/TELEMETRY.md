# Playtest telemetry · 0.17.0

From Home, tap **Settings → Playtest stats**. On release builds use **Settings → Local round history**. The separate **Best** trophy opens My Records. Best, Closest and the Classic Top 10 work even when logging is off and are shared across tester slots. Choose one of five numbered tester slots before handing over the phone. Reuse the same slot for that person. Tester slots separate playtest history only. The game still shares high scores, settings and closest stop.

| By challenge and difficulty | By round number |
| --- | --- |
| ![Example challenge stats](play/stats.png) | ![Example round stats](play/by-round.png) |

These examples show emulator test events only. No earlier gameplay can be reconstructed.

## What to look for

- **Loss rate** counts late taps and timeouts divided by completed attempts. **Good+** counts Good, Amazing and Perfect. Both exclude explicit exits. A player who always taps early may rarely lose but still score poorly.
- Compare a tester's first three recorded attempts with later attempts for the same challenge and difficulty. Early losses that decline suggest investigating onboarding. Persistent losses suggest testing the mechanic or difficulty. Neither pattern proves the cause. Ask what the player expected.
- Look at sample sizes, tester counts and individual results before acting on pooled rates. Frequent players contribute more attempts. Later rounds select for players who survived, and later stages select for players who returned.
- Compare Standard and Hard separately. Round view combines different challenges at the same round number. Use the offline report with --by-round for both dimensions.

## Collect and revisit

1. Explain the logging to each tester. Logging starts enabled on a fresh playtest build and disabled on a fresh debug or release build. The saved preference takes priority. Turn logging off in Stats to stop future recording.
2. Tap **Export CSV** for the selected slot. Choose the destination in the Android document picker. Each export includes that slot's retained history. The app never sends it automatically.
3. With tester permission, copy exports to one folder per device using neutral aliases, such as playtest-data/phone-a/001.csv. Use chronological file names and supply oldest exports first. Keep the same folder and slot per participant. Give reassigned slots a fresh folder after clearing their data. Use a non-identifying alias.
4. Run these commands from the repository root using Python 3.

```sh
python3 tools/playtest_report.py playtest-data/*/*.csv > playtest-data/challenges.csv
python3 tools/playtest_report.py --by-round playtest-data/*/*.csv > playtest-data/rounds.csv
python3 tools/playtest_report.py --runs playtest-data/*/*.csv > playtest-data/runs.csv
python3 tools/playtest_report.py --offers playtest-data/*/*.csv > playtest-data/offers.csv
```

The report deduplicates overlapping exports by device folder, tester slot, random run ID and round. It separates builds, challenges and tiers and shows both individual and pooled results. The first3 and later groups count completed attempts in input order. All includes exits as a separate count. Median absolute timing error uses recorded taps only. A blank rate means no completed attempts.

## Data and limits

- Each finished round records build, local date, tester slot, random run token, round, challenge, tier, starting duration, real zero time, speed and shift timing, hide threshold, decoys, real position, outcome, timing error, tap elapsed time, event delivery delay, points, score, lives, combo, restarts and feedback settings.
- Remaining time is signed timer microseconds. Positive means early. Negative means late. Delivery delay measures elapsed time between the Android event timestamp and processing. It does not measure hardware input latency. Restarts include interrupted running rounds. EXIT means End run before an outcome. A killed process can leave an unfinished run with no exit row.
- The device retains the latest 10,000 rows across slots in private SQLite storage under noBackupFilesDir. Writes run off the UI thread. No names, device identifiers, touch coordinates, recordings or analytics service. Slots are visible to anyone using the app. Exported files contain behavioral data and should stay private.
- **Clear tester** removes that slot's stored rows after confirmation. It leaves exported files and high scores intact. Delete exported copies separately. Do not commit tester data.

## Challenge expansion

Version 0.10.0 uses the standalone challenge name or a BOSS_ identifier in the challenge column. Practice and demonstrations do not produce completed attempts. Exiting a scored run during its introduction can produce an EXIT entry. For target challenges the remaining time is relative to the finish target. The existing timing columns do not capture every curve segment or visual parameter and cannot reconstruct a full replay.


## Comparing 0.11.0

Daily Challenge and practice do not contribute to classic difficulty stats. In builds with ads, challenge keys after a rewarded continue have the prefix `CONTINUED_`. Compare ordinary runs separately. For Blackout, compare early stops, losses and Good+ by build, difficulty and tester. The new counted demonstration is only visible in lessons. Include first encounters for the clearest comparison.

## Reading the run report

Each build has per-slot and pooled results. A player means a device alias and tester slot. The first round supplies the local start date. `days_with_replays` counts player-days with at least two observed starts. `multi_day_players` counts slots active on multiple dates. These describe the exported sample only.

Runs missing their first round or an intermediate round count only as incomplete. Contiguous runs without an ending count as starts and incomplete. Explicit exits stay separate from zero-life endings. Median length includes only observed game overs. A continue requires a recorded CONTINUED_ round, so a reward followed immediately by closing the app may go uncounted.

## Reading the offers report

In 0.15.0, logging adds an events column to Classic rounds. Older rows stay readable and have no flags. The report merges flags from overlapping exports and counts each type once per round. Multiple attempts on the same game-over screen therefore count once per type. All figures are local observations, unsuitable for billing.

- `eligible` counts Classic losses beyond round five with the feature enabled. `ads_off` counts equivalent losses in builds without ads. `no_offer_observed` means an eligible loss with no visible offer recorded. It cannot establish why an offer was absent.
- `offer` indicates that the button appeared. `opt_in` means the player chose the ad. `impression`, `dismissed`, `show_failed` and `earned` record SDK callbacks. Dismissal alone does not tell you whether the ad was skipped.
- `resumed` counts accepted continues. Use the run report to check for subsequent recorded gameplay. `play_again` counts immediate Classic restarts from the results screen, including rounds without an offer.
- History stays on the device. Turning off logging prevents recording on subsequent runs. There are no advertising IDs, profile names, revenue data or automatic uploads in this report.
