# Phone walkthrough · Last Second 0.16.0 (12)

26 December 2026 · Nothing A001T · Returning player on the debug installation

I used the visible UI with remote taps, swipes and Back. I estimated tap delays from the screen and previous attempts. No test hooks, game state injection or data reset. The Play installation stayed untouched. This pass checks player flows. Remote input cannot measure human difficulty, speaker balance or vibration quality.

## What needs attention

1. **Explain Best versus Top 10.** [Best showed 600 while the first listed run showed 370](play/phone-016/records2.png). A code check after play confirmed that Best can update during a run, while the list requires game over. The origin of the existing 600 is unknown. Label these “Highest score reached” and “Completed runs.”
2. **Keep the last tap visible.** I saw the [Daily summary](play/phone-016/daily10.png) after tapping on Fuse, with no final timing or rating available there. Add the final result and a replay shortcut for close taps. Classic also went straight to the summary after the last timeout.
3. **Distinguish sign-in cancellation from configuration trouble.** I backed out of Google sign-in. The [debug message](play/phone-016/signinBack.png) mentioned a credential. Offline play worked. This attempt does not establish a credential error or verify live sign-in.

## What passed

| Journey | Observed result |
| --- | --- |
| Classic | Paused, resumed and earned [60 points](play/phone-016/round1.png). Quarter-speed replay ended at 0.07 and returned to the same result. Discovered Missing Digits, Fog and Emergency Brake. |
| Reward and records | At 70 points after round seven I accepted the optional Google test ad. [Round eight](play/phone-016/continued.png) had one life and 70 points. [Final result](play/phone-016/final.png) had no second offer. Sharing opened Android's chooser and I cancelled. [Weekly](play/phone-016/weeklyAfter.png) and [all-time](play/phone-016/finalRecords.png) each recorded the continued run once. |
| Practice | Egg Drop improved from Safe to Amazing. [Replay](play/phone-016/eggReplay.png) showed the remaining gap. Practice left mastery unchanged. [Jump scare practice](play/phone-016/jump.png) showed a hand rising from below. |
| Friend Duel | Back after Pass Phone opened [confirmation](play/phone-016/backDuel.png). Leaving and reopening preserved the [60-point ghost](play/phone-016/ghostSaved.png). The second player hit a [28 ms Perfect](play/phone-016/g4.png) and [won 280–60](play/phone-016/duelWin.png). Both totals matched the five rows. |
| Daily | Saved after round one and resumed at round two with three lives. Finished all ten with 210 points. [Reopening showed the same score](play/phone-016/dailyLock.png) and no second attempt. Today's debug attempt is used. |
| Settings | Reduce motion persisted on reopening and was restored. Switched stats to Round and scrolled. Previewed feedback and cancelled. Nothing was shared. |

The phone briefly switched to Maps during the first navigation attempt. I relaunched Last Second and could not reproduce the switch. No observed crash or blocked game flow. This was a sample of challenges on an existing installation, not a fresh-install or exhaustive level test.

## Emulator retest after fixes · 26 December 2026

- [My Records](play/emulator-016/records16.png) now explains that All-time Best includes unfinished Classic runs. Only completed runs appear in the Top 10. Existing scores were preserved.
- In a manual three-round Classic run, [Game Over](play/emulator-016/summary16.png) retained the final Speed Shift timeout. A [simulated Daily finish](play/emulator-016/daily.png) showed Fuse and a Perfect 28 ms early. Instrumented tests opened quarter-speed replay for that finish and a Classic tap 11 ms late. No replay appeared for a timeout.
- I pressed Android Back in the Google sign-in flow on the emulator. [Settings](play/emulator-016/cancel16.png) offered offline play and retry. The emulator test for a successful retry used a simulated profile.

## Physical phone retest after fixes · 26 December 2026

Nothing A001T, 0.16.0 (12). I installed the updated debug APK over the previous build and verified its SHA-256 against the local file. These checks used screen taps and Android Back. No game data was cleared.

| Check | Result |
|---|---|
| Records | [All-time Best 600, highest completed run 370](play/phone-016-retest/records.png) and the [weekly 70](play/phone-016-retest/weekly.png) survived the upgrade. On a fresh temporary copy, leaving a run after 30 points [raised Best without adding a completed run](play/phone-016-retest/unfinished.png). |
| Sign-in cancellation | I backed out of Google's prompt, tapped Try again and backed out again. [Settings offered offline play and retry](play/phone-016-retest/cancel.png) with no credential warning. I played Classic offline. Live sign-in success remains unverified. |
| Final Classic tap | I earned 30 and 10 points and lost the final life in round five. [Bouncer showed Too Late, 60 ms late](play/phone-016-retest/c5tap.png). I opened [quarter-speed replay](play/phone-016-retest/replayStart.png), replayed again and returned to the same result. [One 40-point run](play/phone-016-retest/newRecords.png) was added. Bubble Pop and Black Hole were discovered. |
| Final Daily tap | The main debug installation already had [210 points today](play/phone-016-retest/lock.png). I used a separate temporary installation of the same game sources on the phone, [saved after round one](play/phone-016-retest/savedDaily.png), resumed and completed all ten. [Fuse showed Safe, 478 ms early](play/phone-016-retest/dailyFinal.png). Eight Good and two Safe ratings totaled 260. [Reopening showed the completed score](play/phone-016-retest/dayLocked.png). Daily left Classic records empty. I removed the temporary installation. |

Seven additional Android tests passed on the phone, covering records, final results and replay, simulated sign-in retry, Contact instructions, 43 challenge and 10 boss practice rounds, duel handoff and outcome screens. The Play installation remains at 0.14.0.
