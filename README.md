# Last Second

Offline Android timing game, build 0.10.0. Tap anywhere just before the finish. A late tap or timeout costs a life. Back pauses a scored run. Resume restarts the interrupted countdown.

Open **Challenges** to preview all 30 variations and practice immediately. A scored run unlocks stars and boss combinations. [Read the challenge guide](docs/CHALLENGES.md).

| Home | Collection | First encounter |
| --- | --- | --- |
| ![Home](docs/expansion/xpHome.png) | ![Collection](docs/expansion/xpCollection.png) | ![Blackout demo](docs/expansion/heldintro.png) |
| Sweet Spot | Hourglass | Round 10 boss |
| ![Target](docs/expansion/sweet-spot.png) | ![Sand timer](docs/expansion/hourrun.png) | ![Chaos](docs/expansion/chaos.png) |

## Playtest history

Home → Stats shows difficulty by challenge and round. The playtest build records locally by default. Change tester slots, disable recording or export a CSV in Stats. See [telemetry and offline reports](docs/TELEMETRY.md).

## Build and test

Use JDK 17, Android SDK platform 36 and the Gradle wrapper. Set ANDROID_HOME or sdk.dir in local.properties. Open this directory in Android Studio or run the following commands.

```sh
./gradlew :app:assemblePlaytest :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:bundleRelease
adb -e install -r app/build/outputs/apk/playtest/app-playtest.apk
adb -e shell am start -n com.akashshukla.lastsecond/.MainActivity
```

The adb commands assume a single running emulator. The playtest APK uses release settings with the local debug signing key. It can update a debug install signed with the same key. Use a dedicated emulator for instrumented tests. The release bundle in app/build/outputs/bundle/release is unsigned. The provisional application ID is com.akashshukla.lastsecond.

[Progress](docs/PROGRESS.md) · [Design guide](docs/GAME_DESIGN.md) · [Asset inventory](docs/ASSETS.md) · [Testing](docs/TESTING.md) · [Release notes](docs/RELEASE.md)
