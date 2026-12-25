# Asset inventory

| Asset | Source | Usage |
| --- | --- | --- |
| Anton Regular | [Google Fonts](https://github.com/google/fonts/tree/main/ofl/anton) | Titles, large digits and Play |
| Barlow Semi Condensed Bold | [Google Fonts](https://github.com/google/fonts/tree/main/ofl/barlowsemicondensed) | Labels and HUD |
| Stopwatch | [Clock.kt](../app/src/main/java/com/akashshukla/lastsecond/Clock.kt) | Original Canvas drawing, nervous and happy states |
| [Concept board](design/core.png) | Generated with imagegen | Art direction only, excluded from APK |

Both font files are unmodified and bundled in app/src/main/res/font. Their SIL Open Font License 1.1 notices are packaged under [assets/licenses](../app/src/main/assets/licenses). Keep the notices when distributing the fonts. No runtime font downloads or external sprite packs.

The concept board is illustrative. A fresh classic run introduces Blackout in round three. See [playable build captures](play/).

## Feedback

The Sound plugin generated five short game effects in app/src/main/res/raw. The app uses SoundPool to vary playback rate and volume. The click received a 49 dB gain adjustment after measuring a peak near −59 dBFS. Original WAVs and matching continuation files are private and excluded from Git and the app package as a source folder.

| File | Use |
| --- | --- |
| click.wav | Stop and countdown ticks |
| bell.wav | Perfect, combo and scoring feedback |
| buzz.wav | Life lost |
| shift.wav | Speed change and introduction |
| pop.wav | Early stop and trick introductions |

No music or external recordings are bundled. Check effect quality and relative volumes on hardware before release.
