# Last Second

Android timing game, build 0.13.0. Tap anywhere just before the finish. A late tap or timeout costs a life. Back pauses a scored run. Resume restarts the interrupted countdown.

Open **Challenges** to preview all 30 variations and practice immediately. A scored run unlocks stars and boss combinations. [Read the challenge guide](docs/CHALLENGES.md).

**Daily Challenge** gives everyone on this version the same ten rounds for each local date. Play once per installation with three lives. Resume after a completed round or share your final score. Classic records and mastery stay separate.

| Home | Collection | First encounter |
| --- | --- | --- |
| ![Home](docs/store/home.png) | ![Collection](docs/store/collection.png) | ![Blackout demo](docs/store/blackout.png) |
| Sweet Spot | Hourglass | Round 10 boss |
| ![Target](docs/expansion/sweet-spot.png) | ![Sand timer](docs/expansion/hourrun.png) | ![Chaos](docs/expansion/chaos.png) |

**World Leaderboard** is off in 0.13.0. Set `leaderboardEnabled=true` in [gradle.properties](gradle.properties) to restore rankings. Google Play Games sign-in stays available in Settings. See [LEAD-01](docs/BACKLOG.md). The game works offline. Local progress stays on this installation.

## Playtest history

Home → Stats shows difficulty by challenge and round. The playtest build records locally by default. Change tester slots, disable recording or export a CSV in Stats. See [telemetry and offline reports](docs/TELEMETRY.md).

## Build and test

Use JDK 17, Android SDK platform 36 and the Gradle wrapper. Set ANDROID_HOME or sdk.dir in local.properties. Open this directory in Android Studio or run the following commands.

```sh
./gradlew :app:assemblePlaytest :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:bundleRelease
adb -e install -r app/build/outputs/apk/playtest/app-playtest.apk
adb -e shell am start -n com.akkiei.lastsecond/.MainActivity
```

The adb commands assume a single running emulator. The playtest APK uses release settings with the local debug signing key. It can update a debug install signed with the same key. Use a dedicated emulator for instrumented tests. The release bundle in app/build/outputs/bundle/release is unsigned. The application ID is `com.akkiei.lastsecond`. Android installs this separately from builds made before the package rename.

[Progress](docs/PROGRESS.md) · [Design guide](docs/GAME_DESIGN.md) · [Asset inventory](docs/ASSETS.md) · [Testing](docs/TESTING.md) · [Release notes](docs/RELEASE.md)


[Example score card](docs/store/sample.png) · [Privacy draft](docs/PRIVACY.md) · [Ad testing and rollout](docs/BACKLOG.md)

For Google sample ads only, build with `./gradlew :app:assembleAdsTest`. This installs separately under the suffix `.adstest`. Debug, playtest and release builds include Play Games and exclude ads. Add `-PofflineOnly=true` to omit Play Games.

[Google Play Games profile and world leaderboard setup](docs/PLAY_GAMES.md)
