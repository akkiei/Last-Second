# Google Play Games profiles

**0.14.0 on Play and 0.17.0 locally** — sign-in and the guest prompt are on. The leaderboard is off through `leaderboardEnabled=false` in [gradle.properties](../gradle.properties). The comment there lists the steps for turning it on.

The optional [Play Games Services v2 integration](https://developer.android.com/games/pgs/android/android-signin) supports existing profiles and profile creation. Google handles the account flow. The game never asks for a password. Personal records, Daily Challenge, mastery and tester slots stay local and are shared across accounts on this installation. Connecting a profile does not enable cloud saves.

## Configure Last Second

1. Open [Play Console](https://play.google.com/console/) and select or create Last Second. Under **Grow users → Play Games Services → Setup and management → Configuration**, create a game and link its Google Cloud project. Follow [Google's setup guide](https://developer.android.com/games/pgs/console/setup) for the consent screen.
2. Add an Android credential in Play Games Services and link the Android OAuth client. For the local playtest use package `com.akkiei.lastsecond` and certificate SHA-1 `6B:36:B5:26:6D:66:7F:B9:1A:F8:A2:74:6F:B1:F3:AC:40:9D:73:9C`. Other signing keys need their own credentials. For Play distribution register the Play app signing certificate.
3. Add the phone's Google account to **Play Games Services → Testers** and to the consent screen's test audience if applicable. Allow time for access to propagate. Keep the game unpublished while testing.
4. Copy the numeric **Game services project ID** shown under the game name on Configuration. No client secret, access token or keystore is needed.

## Verified package and signing pairs

- The Play Store installation of 0.14.0 (10) signed in on Nothing A001T with `com.akkiei.lastsecond` and SHA-1 `6F:83:65:68:2C:DA:31:F2:08:3C:01:E1:49:19:3A:9C:AF:40:BB:46`.
- The separate `com.akkiei.lastsecond.debug` installation returned `DEVELOPER_ERROR`. For debug sign-in, link a separate Android credential under project `1065100938349` with that package and the local debug certificate listed above. Keep the Play credential intact. Check the certificate again on other development machines.

## Enable and verify

The supplied project ID and Classic leaderboard ID are configured in [gradle.properties](../gradle.properties). Debug, playtest and release use the project ID. They use the leaderboard ID only when `leaderboardEnabled` is true. The separate adsTest package is excluded.

```sh
./gradlew :app:assemblePlaytest
```

Use `./gradlew -PofflineOnly=true :app:assemblePlaytest` to omit the SDK and profile controls. Both commands write to the same output path.

- With an existing profile, launch the game and check **Settings → Google Play Games** for signed-in status and a greeting with the Play Games display name. If the name is unavailable, signed-in status should still appear. Switch accounts and reopen Settings to check that the old greeting has cleared.
- With no profile, verify that gameplay starts without a creation prompt. Choose **Sign in or create profile** from Settings. Cancel, retry and complete the Google flow.
- Check offline startup, reconnect, account switching, and returning from the system profile screen. Confirm scores and tester slots remain local. Check the installed signing certificate and tester access if sign-in fails.
- Before distributing a configured build, review SDK data handling, update the privacy notice and Data safety answers, and verify credentials on an internal Play track.

The automated UI test uses a simulated response. A live account test requires the configured project and an authorized tester.

## World leaderboard

In [Grow users → Play Games Services → Setup and management → Leaderboards](https://developer.android.com/games/pgs/leaderboards), create **Classic high score** using integer points with zero decimal places and **Larger is better**. Allow a minimum score of zero. Use the [512 px stopwatch icon](store/icon.png), save as draft and copy its leaderboard resource ID. The numeric project ID and the leaderboard resource ID are distinct.

The leaderboard button appears on Home only when both IDs are supplied. Guests can sign in from the dialog. **View rankings** opens the [Google Play Games leaderboard](https://developer.android.com/games/pgs/android/leaderboards) with the public collection and all-time period selected. Players who keep their gameplay private are excluded from the public list by Google.

At Classic game over the app submits the run's points when the same Play Games identity is available at the start and end. Google keeps the highest score per profile. The app does not backfill device records or submit practice, Daily, abandoned or continued runs. If identity is unavailable, the game still works and keeps its usual local records. There is no app-managed upload queue. The SDK handles submitted scores. Client scores are not independently verified by a game server.

Before rollout use two authorized public test profiles. Finish a Classic run on each and check ordering, then score lower and verify the higher entry remains. Also check private profile visibility, sign-out, offline mode, switching accounts mid-run and cancelling the native leaderboard.

## Guest sign-in prompt

Guests see a sign-in dialog on Home after 3 completed Classic or Daily runs, then after 7 more, then after 15 more. It does not appear again after the third time. Practice and abandoned runs do not count. The dialog waits for Play Games to report a guest and never interrupts a run. Its wording mentions rankings only when the leaderboard is on. Builds without Play Games do not show it. The run and prompt counts stay in local preferences.

## Troubleshooting local sign-in

If the device reports `DEVELOPER_ERROR`, check the Android credential in the game's **Configuration** page. Verify that the matching OAuth client is selected and saved in Play Games Services. For the locally installed APK, use the package and SHA-1 above. Confirm access under **Play Games Services → Testers** for the account chosen on the phone. Google advises allowing a couple of hours for new testers to gain access. See [Google's configuration troubleshooting](https://developer.android.com/games/pgs/console/setup).
