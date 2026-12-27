# Last Second

Android timing game, local build 0.17.0. Tap anywhere just before the finish. A late tap or timeout costs a life. Back pauses a scored run. Resume restarts the interrupted countdown. Tap **Next Round** when ready after each nonfinal scored round. Countdown speed and scoring stay the same.

**Arcade Modes** opens Friend Duel, Pass the Bomb for 2–6 local players, Haunted Clock and The Watcher. See [mode rules and timing reports](docs/ARCADE.md).

**Timing Report** shows your average error, scoring accuracy, tendency and rating at the end of a game. Reports work without signing in or enabling playtest history.

**Pocket Arcade** plays on Home and during rounds. Settings has separate Music and Sound effects switches. Music gets quieter in the final two seconds and goes silent for Blackout. Leaving the app pauses playback.

Open **Challenges** to preview all 43 variations and practice immediately. A scored run unlocks stars and boss combinations. [Read the challenge guide](docs/CHALLENGES.md).

Try **Challenges → Practice jump scare** for an occasional distraction that also appears in classic runs. Switch it off in Settings.

**Arcade Modes → Friend Duel** offers five matching rounds. Pass the phone or share a link with your tap times. Tap the invitation, then **Open in Last Second → Race the Ghost**. You can also paste the challenge code in Friend Duel. **My Records → This week only** shows the local weekly top ten.

**Daily Challenge** gives everyone on this version the same ten rounds for each local date. Play once per installation with three lives. Resume after a completed round or share your final score. Classic records and mastery stay separate.

| Home | Collection | First encounter |
| --- | --- | --- |
| ![Home](docs/store/home.png) | ![Collection](docs/store/collection.png) | ![Blackout demo](docs/store/blackout.png) |
| Sweet Spot | Hourglass | Round 10 boss |
| ![Target](docs/expansion/sweet-spot.png) | ![Sand timer](docs/expansion/hourrun.png) | ![Chaos](docs/expansion/chaos.png) |

**World Leaderboard** is off. Set `leaderboardEnabled=true` in [gradle.properties](gradle.properties) to restore rankings. Google Play Games sign-in stays available in Settings. See [LEAD-01](docs/BACKLOG.md). The game works offline. Local progress stays on this installation.

## Playtest history

The Best trophy opens **My Records**. All-time Best counts the highest Classic score reached, including unfinished runs. The Classic Top 10 lists completed runs only. Closest shows your closest successful stop. Open the gear and choose **Playtest stats** for difficulty by challenge and round. Release builds call this **Local round history**. The playtest build records locally by default. Change tester slots, disable recording or export a CSV in Stats. See [telemetry and offline reports](docs/TELEMETRY.md).

Open **Settings → Playtest feedback** to review and optionally share a short report through Android. No play history is attached.

## Build and test

Use JDK 17, Android SDK platform 36 and the Gradle wrapper. Set ANDROID_HOME or sdk.dir in local.properties. Open this directory in Android Studio or run the following commands.

```sh
./gradlew :app:assemblePlaytest :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:bundleRelease
adb -e install -r app/build/outputs/apk/playtest/app-playtest.apk
adb -e shell am start -n com.akkiei.lastsecond/.MainActivity
```

The adb commands assume a single running emulator. The playtest APK uses release settings with the local debug signing key. The debug build installs separately under the suffix `.debug`, so Google sign-in there needs its own Play Games credential. Use a dedicated emulator for instrumented tests. The release bundle in app/build/outputs/bundle/release is unsigned. The application ID is `com.akkiei.lastsecond`. Android installs this separately from builds made before the package rename.

[Progress](docs/PROGRESS.md) · [Design guide](docs/GAME_DESIGN.md) · [Asset inventory](docs/ASSETS.md) · [Testing](docs/TESTING.md) · [Release notes](docs/RELEASE.md)


[Example score card](docs/store/sample.png) · [Privacy draft](docs/PRIVACY.md) · [Ad testing and rollout](docs/BACKLOG.md)

For Google sample ads only, build with `./gradlew :app:assembleAdsTest`. This installs separately under the suffix `.adstest`. Standard builds include Play Games and sample rewarded ads. Add `-PofflineOnly=true` to omit both SDKs from debug, playtest and release.

[Google Play Games profile and world leaderboard setup](docs/PLAY_GAMES.md)
