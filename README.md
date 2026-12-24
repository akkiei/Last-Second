# Last Second

Offline Android timing game, build 0.9.0. Tap Play and stop each countdown as close to zero as possible. Exact zero earns a Perfect. A late tap or timeout costs a life. Back opens pause and settings. Resume restarts an interrupted countdown. Best score, closest stop and preferences stay on the device.

| Home | Countdown | Blackout |
| --- | --- | --- |
| ![Home](docs/play/main.png) | ![Running](docs/play/live.png) | ![Hidden timer](docs/play/blackout.png) |
| Speed shift | Fakeout | Late tap |
| ![Shift](docs/play/shift.png) | ![Decoys](docs/play/fakeout.png) | ![Late](docs/play/tinyresult.png) |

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
