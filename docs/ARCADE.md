# Arcade modes and timing reports · 0.17.0

Open **Arcade Modes** from Home. The modes use the same timing judgments as Classic. Scoring means tapping in the final second, including zero. Each successful tap awards 10, 30, 60 or 100 points. There are no combo multipliers, continues, leaderboard submissions or changes to Classic records. In the bomb and horror modes, Back pauses an active turn. Resuming an interrupted countdown restarts it.

| Choose a mode | Timing report |
| --- | --- |
| ![Arcade menu](play/arcade/arcade17.png) | ![Six rounds of Haunted Clock](play/arcade/report17.png) |

## Friend Duel

Open **Arcade Modes → Friend Duel**. Play five rounds, then choose **Pass phone** or **Share challenge**. The other player taps the HTTPS invitation, chooses **Open in Last Second**, then taps **Race the Ghost**. Both players need a build with Friend Duel.

If a chat browser blocks the game, choose **Copy challenge code** and paste it in **Arcade Modes → Friend Duel**. Older `lastsecond://` messages can also be pasted directly. To make an old message clickable, share the result again from the updated game.

The invitation contains a seed and five millisecond tap offsets in the URL fragment. Anyone with the link can play that challenge. It carries no player identity. These casual matches use practice rules and never submit a score or change mastery.

Back during a turn offers **Keep playing** or **Leave duel**. Leaving discards the unfinished turn. The previous completed result stays available when you reopen Friend Duel in the same session. **New Duel** resets it. Share the link if you want to keep the ghost after closing the app.

The ghost label changes when the other player tapped. Every round awards up to 100 points. You can retry the same sequence, send your own ghost back, or share the image card. No one loses a turn for missing a tap.

## Pass the Bomb

Choose two to six players. Hand the phone to the indicated player before pressing **I’m Ready**. The fuse starts at 4.5 seconds and shortens by 350 ms per turn to a minimum of 1.5 seconds. A zero-point turn eliminates that player. Pass to the next survivor until one remains. Each player who tapped or timed out has an individual report. A player can win without taking a turn.

## Haunted Clock

Survive six rounds. The timer changes speed or freezes on selected rounds. Ghosts appear at different times and positions. Two zero-point turns end the game. Jump scares, sound effects, vibration and reduced motion follow Settings.

## The Watcher

Remember the time as the eye opens and the digits disappear. Count silently, then tap before zero. The hidden interval grows from 1.1 to 3.1 seconds over six rounds. Two misses end the run. This mode uses darkness and anticipation without sudden ghost sounds.

| Pass the Bomb | Haunted Clock | The Watcher |
| --- | --- | --- |
| ![Setup](play/arcade/bomb17.png) | ![Rules](play/arcade/haunted17.png) | ![Dark interval](play/arcade/black17.png) |

## Timing report

Open the report on Classic, Daily, practice, Friend Duel and Arcade results. A continued Classic run keeps earlier attempts. Each practice retry counts toward the current practice session. Friend Duel reports the current player's five taps. All calculations happen locally.

- **Accuracy** is the percentage of rounds that earned points. A missed tap counts as a failed round.
- **Average error** is the mean absolute distance from the scoring target on the game clock. **Closest** uses the smallest absolute distance, including late taps. Both exclude timeouts.
- **Tendency** uses the signed mean. Within 20 ms in either direction counts as balanced. Otherwise the report says early or late.
- **Rating** uses the first matching tier below. These are game labels, not a measure of human reaction speed.

| Rating | Scoring rate | Average error |
|---|---|---|
| Human Stopwatch | 100% | Under 40 ms |
| Sharp Shooter | At least 80% | Under 110 ms |
| Steady Hand | At least 60% | Under 310 ms |
| In Training | Any other run with a tap | Any |
| No rating | No measured taps | Unavailable |

Only Daily stores report totals across launches. Already completed days from older builds have no timing report. For a run resumed from an older checkpoint, the report counts only rounds played after updating.
