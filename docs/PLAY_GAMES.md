# Google Play Games profiles

The optional [Play Games Services v2 integration](https://developer.android.com/games/pgs/android/android-signin) supports existing profiles and profile creation. Google handles the account flow. The game never asks for a password. Scores, Daily Challenge, mastery and tester slots stay local and are shared across accounts on this installation. Connecting a profile does not enable cloud saves.

## Configure Last Second

1. Open [Play Console](https://play.google.com/console/) and select or create Last Second. Under **Grow users → Play Games Services → Setup and management → Configuration**, create a game and link its Google Cloud project. Follow [Google's setup guide](https://developer.android.com/games/pgs/console/setup) for the consent screen.
2. Add an Android credential in Play Games Services and link the Android OAuth client. For the local playtest use package `com.akashshukla.lastsecond` and certificate SHA-1 `6B:36:B5:26:6D:66:7F:B9:1A:F8:A2:74:6F:B1:F3:AC:40:9D:73:9C`. Other signing keys need their own credentials. For Play distribution register the Play app signing certificate.
3. Add the phone's Google account to **Play Games Services → Testers** and to the consent screen's test audience if applicable. Allow time for access to propagate. Keep the game unpublished while testing.
4. Copy the numeric **Game services project ID** shown under the game name on Configuration. No client secret, access token or keystore is needed.

## Enable and verify

Set `PLAY_GAMES_ID` to that numeric ID in the shell and run

```sh
./gradlew -PplayGamesProjectId="$PLAY_GAMES_ID" :app:assemblePlaytest
```

This Gradle property enables the SDK in debug, playtest and release for that invocation. The separate adsTest package is excluded. Omit the property to build offline without the SDK or the profile control.

- With an existing profile, launch the game and check **Settings → Google Play Games** for signed-in status.
- With no profile, verify that gameplay starts without a creation prompt. Choose **Sign in or create profile** from Settings. Cancel, retry and complete the Google flow.
- Check offline startup, reconnect, account switching, and returning from the system profile screen. Confirm scores and tester slots remain local. Check the installed signing certificate and tester access if sign-in fails.
- Before distributing a configured build, review SDK data handling, update the privacy notice and Data safety answers, and verify credentials on an internal Play track.

The automated UI test uses a simulated response. A live account test requires the configured project and an authorized tester.
