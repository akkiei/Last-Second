# Last Second · First-time player walkthrough

26 December 2026 · 0.15.0 (11) · Fresh emulator installation, isolated package

I used the visible screens, taps, swipes and Android Back. I estimated delays for timed taps from what I saw. I used no internal game state or test hooks. This is one usability walkthrough. Remote input delay makes it unsuitable for judging human reflexes or difficulty. Sound and haptic feel were outside this pass.

## Retest after fixes

26 December 2026 · Fresh isolated emulator install · 0.15.0 (11)

- **Handoff passed.** I scored 50/500, cancelled sharing and passed the phone. Back on the next lesson opened [a confirmation](play/walkthrough-retest/duelBackFixed.png). I chose Keep playing, started the timer, pressed Back and chose Leave duel. The [same five scores](play/walkthrough-retest/duelReopenFixed.png) remained even after returning to Challenges and reopening Friend Duel. New Duel returned to Play First. The handoff lasts for the current app session.
- **Score clarity passed.** The [ready screen](play/walkthrough-retest/duelReadyFixed.png) and [live timer](play/walkthrough-retest/duelLiveFixed.png) agreed on Duel 1/5. After earning 30 in Blackout, I saw [10 this round and 40 total](play/walkthrough-retest/duelPointsFixed.png) in Bubble Pop.
- **Early tap passed.** [Speed Shift](play/walkthrough-retest/earlyFixed.png) gave timing advice. A separate Android UI test covers an early tap that improves by 343 ms.
- **First run passed.** Two Classic rounds, Blackout and Speed Shift led to [Egg Drop](play/walkthrough-retest/eggFixed.png) in round five.
- **Navigation passed.** [Home](play/walkthrough-retest/homeFixed.png) kept Best. I opened the local tester tools through [Settings](play/walkthrough-retest/settingsFixed.png).

## Original findings

1. **Back silently loses the duel handoff.** I finished five rounds with [140/500](play/first-visit/duelDone.png), opened and cancelled the Android share sheet, chose Pass Phone and pressed Back during the second player's first lesson. I landed in [Challenges](play/first-visit/backDuel.png). Reopening [Friend Duel](play/first-visit/duelLost.png) offered Play First with no resume. Preserve the completed ghost until the player explicitly exits or starts over.
2. **Duel looks like practice.** The [ready screen](play/first-visit/firstDuelReady.png) said Practice before the [live screen](play/first-visit/firstDuelLive.png) said Duel 1/5. The badge went from [You 100](play/first-visit/duel3res.png) to [You 10](play/first-visit/duel4res.png). The final total was correct. Show “Duel 4/5” throughout and “+10 this round · 140 total” on the result.
3. **A miss reads like a win.** Speed Shift showed [Too Early, New Best and +0 PTS](play/first-visit/r6Result.png) together. The [lesson](play/first-visit/speedBest.png) confirmed this was the best timing for Speed Shift. Use “343 ms closer on Speed Shift” and save the celebration for scoring taps.
4. **New levels take a while to appear.** [Run one](play/first-visit/gameOver.png) ended after eight rounds with 20 points, three discoveries and no stars. Speed Shift and Blackout had both repeated before my first object challenge, Bomb Squad, in the second run. Try one Contact round in the first five.
5. **View Stats leads to tester tools.** The [home screen](play/first-visit/first.png) gives [tester slots and CSV export](play/first-visit/stats.png) a prominent shortcut. Personal history lives under Best. Move tester tools into debug settings and keep the player records shortcut.

## Keep

The [Blackout demo](play/first-visit/black2.png) waited for acknowledgement. In Egg Drop I could see the remaining gap in [quarter-speed replay](play/first-visit/replayAfter.png), retry immediately and land an [11 ms Perfect](play/first-visit/eggAgain.png). Practice left the Classic record alone. The duel score breakdown added up correctly and sharing opened Android's chooser. Nothing was sent.
