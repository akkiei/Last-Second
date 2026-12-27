# Last Second privacy implementation notes · 0.17.0

The public policy is [privacy.html](privacy.html), linked from Settings. Update both files when data handling changes. The internal adsTest package is not covered by the public policy.

From 0.15.0, Playtest feedback lets you review and share the game version and the answers you select through Android. It includes no account details, device ID or play history. The receiving app handles the text under its own terms.

Last Second works offline without an account. The standard build includes Google Play Games Services for optional sign-in. From 0.14.0 it also includes AdMob rewarded ads and Google's consent SDK when `adsEnabled=true`. The leaderboard is off. It stores settings, best scores, closest stops, the top ten completed Classic scores with round counts, Perfect counts and continue status, challenge progress, recent challenges, the current Daily Challenge and sign-in prompt counts on your device. These records are shared by players on that installation. Android may include preferences in device backups or transfers, depending on device settings.

Timing reports use local counters independently of playtest history. Daily saves cumulative timing totals with the current date’s progress. Arcade player numbers and results stay in the current session.

## Playtest history

Open **Stats** to check recording, switch tester slots or turn recording off for future runs. Fresh playtest installs start with recording on. Fresh release installs start with it off. Updates keep your saved choice.

When enabled, history records classic attempts and exits, including a numbered slot, random run identifier, local date, game version, challenge, timer settings, tap timing, outcome, points, lives, combo, restarts, feedback preferences, Play Again and optional rewarded ad interactions. The local export includes no advertising ID. Anyone using the app can view the slots. Practice and Daily Challenge are excluded. The app keeps the latest 10,000 entries across slots in a private database excluded from Android backup.

**Clear tester** deletes the selected slot's history. Clearing app storage removes all local progress and settings. Copies you previously exported, shared or backed up can remain elsewhere.

## Sharing

The game saves the six most recent outcome categories per challenge and a weekly top ten on this device. Friend Duel links contain the round seed and five tap times. Anyone with the link can replay the challenge. Your account name and profile are excluded. Sharing opens the Android chooser.

**Export CSV** writes the selected slot's history to the destination you choose. **Share score** creates a PNG with mode, date, score, rounds, closest stop and Perfect count. Android lets you select a recipient. The receiving app or storage service handles the copy under its own terms. Score images are cached locally. The game removes images older than a day when creating another card. You can also clear the app cache.

## Builds with Play Games Services

In the standard build, Play Games Services checks for an existing profile and handles sign-in and profile creation through Google. From 0.15.0, the profile panel uses authentication status and the current Play Games display name for a greeting. The name stays in memory and is excluded from tester feedback. It does not copy player IDs or names into scores, telemetry, exports or shared cards. Progress remains on the installation.

With the world leaderboard enabled, Last Second reads the Play Games player ID in memory to check that a Classic run belongs to the same profile from start to finish. The app submits eligible scores to Google Play Games under that profile. Google controls public display according to [gameplay visibility settings](https://developer.android.com/games/pgs/leaderboards). Local tester slots and playtest history are excluded. Clearing game storage does not delete a leaderboard entry held by Google.
