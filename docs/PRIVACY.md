# Last Second privacy notice · draft for offline 0.11.0

Last Second works offline without an account. The offline game has no advertising or analytics SDK. It stores settings, best scores, closest stops, challenge progress, recent challenges and the current Daily Challenge on your device. These records are shared by players on that installation. Android may include preferences in device backups or transfers, depending on device settings.

## Playtest history

Open **Stats** to check recording, switch tester slots or turn recording off for future runs. Fresh playtest installs start with recording on. Fresh release installs start with it off. Updates keep your saved choice.

When enabled, history records classic attempts and exits, including a numbered slot, random run identifier, local date, game version, challenge, timer settings, tap timing, outcome, points, lives, combo, restarts and feedback preferences. Anyone using the app can view the slots. Practice and Daily Challenge are excluded. The app keeps the latest 10,000 entries across slots in a private database excluded from Android backup.

**Clear tester** deletes the selected slot's history. Clearing app storage removes all local progress and settings. Copies you previously exported, shared or backed up can remain elsewhere.

## Sharing

**Export CSV** writes the selected slot's history to the destination you choose. **Share score** creates a PNG with mode, date, score, rounds, closest stop and Perfect count. Android lets you select a recipient. The receiving app or storage service handles the copy under its own terms. Score images are cached locally. The game removes images older than a day when creating another card. You can also clear the app cache.

## Before publication

Add the publisher's legal identity, contact address and effective date. Verify the final signed build and backup settings before publishing this notice. The separate internal adsTest package connects to Google services for consent and sample ads. This notice does not cover that package.

## Builds with Play Games Services

The offline notice above applies to builds without a Play Games project ID. When configured, Play Games Services checks for an existing profile and handles sign-in and profile creation through Google. The app uses authentication status in Settings. It does not copy player IDs or names into scores, telemetry, exports or shared cards. Progress remains on the installation. Complete a separate SDK data review before distributing a connected build.

With the world leaderboard enabled, Last Second reads the Play Games player ID in memory to check that a Classic run belongs to the same profile from start to finish. The app submits eligible scores to Google Play Games under that profile. Google controls public display according to [gameplay visibility settings](https://developer.android.com/games/pgs/leaderboards). Local tester slots and playtest history are excluded. Clearing game storage does not delete a leaderboard entry held by Google.
