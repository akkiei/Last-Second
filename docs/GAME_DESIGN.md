# Last Second game build guide

Dec 24, 2026 · @Akash Shukla

Last Second is a one-tap Android game: a timer counts down, and the player stops it as close to zero as possible without going past. Stopping early is safe but scores little; waiting risks a life. Every round after the third adds a trick that makes the timer harder to read.

The screens, app icon and store graphic are in the [Last Second game visuals](https://claude.ai/artifact/Ru2DSGEGNxtC3UTFp49NEz).

## First version

Build only what shows whether the game is fun.

| In the first version | Add later |
| --- | --- |
| Plain countdown | Scramble, Freeze and Distraction tricks |
| Blackout, Speed shift and Fakeout tricks | Boss rounds |
| Three lives, scoring and combo | Daily challenge and share card |
| Best score saved on the phone | Pass and play |
| Sound and vibration | Unlockable themes |
| Home, play, result and game over screens | Ads and the remove-ads purchase |

Hide the Daily challenge, Pass and play and Share score buttons until those features exist.

## Game rules

A run starts with three lives and ends when they are gone. Aim for runs of 60–90 seconds.

### One round

1. **Ready (0.8 s):** show the round number and the trick’s name. Ignore taps.
2. **Running:** the timer counts down from its start time. The first tap anywhere stops it.
3. **Past zero:** keep listening for 0.3 s, so a late tap can show how late it was. With no tap by then, the round is lost.
4. **Result (1.2 s):** show the rating, time and points. A tap skips ahead after the first 0.4 s.
5. **Next:** start another round, or show Game over if no lives remain.

After a lost life, wait for the player to tap Next round instead of continuing automatically.

### Scoring

Judge in milliseconds and cut the displayed time down to two decimals, never rounding up. The rating then always matches the number on screen.

| Rating | Time shown | Time left (ms) | Points |
| --- | --- | --- | --- |
| Perfect | 0.00–0.03 | 0 to under 40 | 100 × combo |
| Amazing | 0.04–0.10 | 40 to under 110 | 60 |
| Good | 0.11–0.30 | 110 to under 310 | 30 |
| Safe | 0.31–1.00 | 310 to under 1,010 | 10 |
| Too early | 1.01 or more | 1,010 or more | 0 |
| Too late | Past zero | Below 0 | 0, lose a life |

The first Perfect scores ×1, the second in a row ×2, the third ×3, and the fourth onward ×4. Any other rating resets the combo.

### Difficulty

| Rounds | Start time | Trick |
| --- | --- | --- |
| 1–3 | 5.00 | None |
| 4 | 5.00 | Blackout |
| 5 | 5.00 | Speed shift |
| 6 | 5.00 | Fakeout |
| 7–12 | Random, 3.00–5.00 | Random, at standard strength |
| 13 onward | Random, 3.00–5.00 | Random, at hard strength |

From round 7, make about one round in seven plain as a breather. Never repeat the same trick twice in a row.

## Tricks

Every trick announces itself with its own background color, name and sound before the timer starts. Players should feel that a loss was their own mistake.

### In the first version

| Trick | What happens | Standard | Hard |
| --- | --- | --- | --- |
| Blackout | The digits disappear and the player counts in their head | Hides at 2.00 | Hides at 2.80 |
| Speed shift | The timer changes speed once, partway through | 0.75× or 1.25× | 0.6× or 1.5× |
| Fakeout | Decoy timers appear and only the ringed one is real | 2 decoys | 4 decoys |

- **Blackout:** the clock character’s eyes stay visible. Reveal the exact time on the result screen.
- **Speed shift:** change speed while at least 1.50 remains, so the player has time to adjust. Play a whoosh at that moment. Score the time shown on the timer, not real time.
- **Fakeout:** the real timer has a thick solid border and a white glow; decoys have thin dashed borders. Move the real one each round. Decoys stop at 0.00 and never cost a life.

### Later

| Trick | What happens | Fairness rule |
| --- | --- | --- |
| Scramble | Digits flip upside down or swap places | Return to normal for the last 1.00 |
| Freeze | The timer pauses for 0.4–0.8 s, then resumes | Pause only while at least 1.00 remains |
| Distraction | A cat crosses the digits, the screen shakes, or a joke message appears | Style messages as part of the game, never as real Android notifications |
| Boss | Two tricks at once, every 10th round | Combine only pairs that have been playtested |

Blackout with Speed shift is a good first boss, provided the speed changes before the digits vanish.

## Screens and visual style

The look is flat and loud: one solid color per situation, huge digits, and a nervous clock character. The layouts are drawn at 390 × 844, portrait only.

| Screen | Background | What it shows |
| --- | --- | --- |
| Home | Yellow | Title, clock character, Play, best score |
| Countdown | Yellow | Lives, round, score, timer, Tap to stop |
| Blackout | Dark ink | Trick name, ?.?? in place of digits, watching eyes |
| Speed shift | Blue | Trick name, slanted digits, speed lines |
| Fakeout | Pink | Trick name, ringed real timer, dashed decoys |
| Perfect | Mint | Rating, time left, points, combo |
| Too late | Red | How late, lives left, Next round |
| Game over | Yellow | Score, new best badge, run stats, Play again |

Amazing, Good, Safe and Too early have no mockup yet. Reuse the Perfect layout on yellow, without the rays.

### Colors

| Name | Hex | Used for |
| --- | --- | --- |
| Ink | #17131F | Text, outlines, main buttons, Blackout |
| Yellow | #FFCB1F | Main background |
| Amber | #FF9A1A | Floor on yellow screens |
| Red | #FF4B2E | Too late, clock wedge, zero line |
| Blue | #2450F5 | Speed shift |
| Pink | #FF9ACB | Fakeout |
| Mint | #2BE3A2 | Perfect |
| White | #FFFFFF | Clock face, second-level buttons |

### Type

Use Anton for digits, titles and main buttons, and Barlow Semi Condensed Bold for everything else. Both are on Google Fonts. Draw each digit in a fixed-width cell so the timer doesn’t wobble as numbers change.

### Motion

- **Floor:** drains toward the striped zero line as time runs out, carrying the character down with it. In Blackout it stays still, because a moving floor would give the time away.
- **Character:** calm above 2.00, nervous below. It cheers on a Perfect and gets crossed-out eyes on Too late.
- **Result:** digits pop to 115% and settle within 0.2 s. Too late adds a 0.3 s screen shake.
- **Limits:** never flash more than three times a second. Turn off shake and pops when the phone’s animations are off.

## Sound and vibration

Sound and vibration carry much of the tension, so add them before polishing the art.

| Moment | Sound | Vibration |
| --- | --- | --- |
| Each second above 2.00 | Soft tick | None |
| Below 2.00 | Faster, higher ticks | None |
| Stop tap | Hard click | Short, light |
| Perfect | Bright bell, higher with each combo step | Two quick pulses |
| Amazing, Good or Safe | Short chime | None |
| Too early | Flat bloop | None |
| Too late | Buzzer and spring | One long, strong pulse |
| Speed changes | Whoosh | None |

In Blackout, stop the ticking when the digits vanish. In Speed shift, ticks follow the timer’s new speed.

Keep every sound under one second. Provide separate sound and vibration switches, and make the game fully playable with both off.

## Technical build

Use Kotlin with Jetpack Compose. The game is mostly text, flat shapes and one tap, so it doesn’t need a game engine, and Android gives direct access to the exact time of each touch. Choose Unity or Godot only if you also want an iPhone version or already know one well.

| Need | Use |
| --- | --- |
| Screens and drawing | Jetpack Compose, with Canvas for the character |
| Game state | One ViewModel exposing a StateFlow |
| Short sounds | SoundPool |
| Vibration | VibrationEffect |
| Best score and settings | Preferences DataStore |
| Oldest Android version | Android 8.0 (API 26) |

### Timing rules

A Perfect is only 40 ms wide and one frame at 60 fps lasts about 17 ms, so timing needs care.

1. Judge the tap by the touch event’s own timestamp, not by when the code handles it.
2. Calculate time left from the start timestamp on every frame. Never subtract a little each frame, because errors add up.
3. Use the uptime clock throughout. The date-and-time clock can jump mid-round.
4. A tap made before zero but delivered after it still counts. The 0.3 s listening period covers this.
5. If the app goes to the background mid-round, cancel that round and restart it without losing a life.

### Code structure

| Part | Job |
| --- | --- |
| TimeCurve | Converts real elapsed time into time left on the timer |
| Scoring | Turns time left into a rating and points |
| Trick | Supplies a TimeCurve and says what to draw |
| RoundPicker | Chooses the start time and trick for each round |
| GameViewModel | Runs the round steps, lives, score and combo |
| Screens | Draw the current state and pass taps back |

Keep the first four free of Android code, so they can be tested without a phone.

### Timer

Each round is a list of stretches, each running at one speed. This one class covers plain rounds, Speed shift and Freeze.

```kotlin
data class Stretch(val realMs: Long, val speed: Double)

class TimeCurve(
    private val startMs: Long,
    private val stretches: List<Stretch>
) {
    // The last stretch runs until the round ends; its realMs is ignored.
    fun remainingAt(elapsedMs: Long): Double {
        var left = elapsedMs.coerceAtLeast(0L)
        var remaining = startMs.toDouble()
        for ((i, s) in stretches.withIndex()) {
            val used = if (i == stretches.lastIndex) left else minOf(left, s.realMs)
            remaining -= used * s.speed
            left -= used
            if (left == 0L) break
        }
        return remaining
    }
}

val plain = TimeCurve(5000, listOf(Stretch(0, 1.0)))
val faster = TimeCurve(5000, listOf(Stretch(2000, 1.0), Stretch(0, 1.5)))
val freeze = TimeCurve(5000, listOf(Stretch(2000, 1.0), Stretch(600, 0.0), Stretch(0, 1.0)))
```

These reach zero after 5,000, 4,000 and 5,600 ms of real time.

### Scoring

```kotlin
enum class Rating(val points: Int) {
    PERFECT(100), AMAZING(60), GOOD(30), SAFE(10), EARLY(0), LATE(0)
}

fun judge(remainingMs: Double): Rating = when {
    remainingMs < 0 -> Rating.LATE
    remainingMs < 40 -> Rating.PERFECT
    remainingMs < 110 -> Rating.AMAZING
    remainingMs < 310 -> Rating.GOOD
    remainingMs < 1010 -> Rating.SAFE
    else -> Rating.EARLY
}

data class Run(val score: Int = 0, val lives: Int = 3, val combo: Int = 0)

fun Run.after(rating: Rating): Run {
    val newCombo = if (rating == Rating.PERFECT) minOf(combo + 1, 4) else 0
    val gained = rating.points * maxOf(newCombo, 1)
    val lost = if (rating == Rating.LATE) 1 else 0
    return Run(score + gained, lives - lost, newCombo)
}
```

### Tap and frame loop

```kotlin
// Tap: uptimeMillis is when the finger touched the screen.
Modifier.pointerInput(roundId) {
    awaitEachGesture {
        val down = awaitFirstDown()
        viewModel.onTap(down.uptimeMillis)
    }
}

// Frames: on Android, frame time and touch time use the same clock.
LaunchedEffect(roundId) {
    while (isActive) {
        withFrameNanos { viewModel.onFrame(it / 1_000_000) }
    }
}
```

In the view model, store the first running frame’s time as `startedAt`. Time left is then `curve.remainingAt(now - startedAt)`, using the frame time to draw and the tap time to judge.

This code has not been compiled or run on a phone yet.

## Build steps

Build in this order, and don’t start the art until step 3 feels fun with plain text.

- [ ] **1. Project:** create a Compose app in Android Studio, locked to portrait. Done when it runs on your phone.
- [ ] **2. Timer and scoring:** write TimeCurve, Scoring and their tests. Done when all the tests pass.
- [ ] **3. Plain round:** big digits, tap to stop, rating, instant next round. Done when you and two friends want another go.
- [ ] **4. Full run:** lives, score, combo, round picker, Game over, saved best score. Done when the best score survives closing the app.
- [ ] **5. Tricks:** Blackout, then Speed shift, then Fakeout. Done when a new player understands each without being told.
- [ ] **6. Sound and vibration:** add every row of the table, plus the two switches. Done when the game also works on mute.
- [ ] **7. Visuals:** colors, fonts, character, draining floor and result animations. Done when the screens match the mockups.
- [ ] **8. Interruptions:** calls, switching apps, the back button, small screens. Done when none of them costs a life unfairly.
- [ ] **9. Playtest and tune:** see Testing and tuning.
- [ ] **10. Release:** see Play Store release.

## Testing and tuning

### Automated tests

- Every rating boundary: −1, 0, 39, 40, 109, 110, 309, 310, 1,009 and 1,010 ms.
- Five Perfects in a row score 100, 200, 300, 400 and 400.
- A Perfect after a broken combo scores 100.
- The three example timers reach zero at 5,000, 4,000 and 5,600 ms.
- Over 1,000 generated rounds, no trick appears twice in a row.

### On real phones

Test one cheap phone and one with a 120 Hz screen. Screens and touch panels add their own delay, so check that Perfects feel equally possible on both. If one feels late, widen the Perfect range before adding a calibration screen.

### Playtest with five people

Say nothing and watch. All thresholds in this guide are starting values.

| What you see | What to change |
| --- | --- |
| Perfect in more than about 1 round in 4 | Narrow it to 30 ms |
| Almost no Perfects after 10 runs | Widen it to 50 ms |
| Runs end in under 40 s | Introduce tricks later or soften them |
| Runs last over 2 minutes | Start hard strength before round 13 |
| Players tap early every time to stay alive | Take a life after three Too early results in a row |
| Players blame the game for a loss | Make that trick’s cue clearer |
| Players stop after two runs | Add variety to the tricks before adding features |

Repetition is the game’s main risk. If people don’t replay the plain version, better graphics won’t fix it.

## Later features

Add these in order, once playtests show that people replay the game.

1. **More tricks:** Freeze, Scramble, Distraction, then boss rounds.
2. **Daily challenge:** 10 rounds that are the same for everyone, one attempt a day. Generate them from the date with your own small random-number function, because Kotlin’s built-in one may change between versions.
3. **Share card:** an image with the score, closest stop and date.
4. **Pass and play:** 2–4 players take turns on one phone, with the same rounds for each.
5. **Themes:** bomb defusal, rocket launch, microwave and New Year countdown, unlocked by score.

## Revenue

Start with optional rewarded ads and one purchase.

- **Rewarded ad:** watch one to continue with one life, at most once per run. Leave it out of the Daily challenge.
- **Remove ads:** a one-time purchase that keeps the continue without an ad.
- **Avoid:** ads between rounds or before the retry button. Instant restart is what keeps people playing.

## Play Store release

Check Google’s current rules before you start, because they change. The items below were not looked up for this guide.

- [ ] Search the Play Store for similar games and for the name Last Second. Pick another name if it is taken.
- [ ] Open a Play Console developer account. It has a one-time fee.
- [ ] Check whether your account must run a closed test first. New personal accounts have needed one with a minimum number of testers over two weeks.
- [ ] Check the required target Android version and build a signed app bundle (.aab).
- [ ] Back up the signing key somewhere safe.
- [ ] Upload the 512 × 512 icon, the 1024 × 500 feature graphic and phone screenshots of the real game.
- [ ] Write a privacy policy and complete the data safety, content rating, ads and target audience forms.
- [ ] Confirm the license of every font and sound.
- [ ] Release to a small percentage of users first, watch for crashes, then widen.

Suggested store line: Stop it before it hits zero.
