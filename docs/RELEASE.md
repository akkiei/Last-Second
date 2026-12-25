# Release preparation

**Internal testing only.** The Gradle release output is unsigned. Sign it with `tools/sign-release.sh`, which writes to `build/internal/`. See the [Play Console answers](PLAY_CONSOLE.md). Verify any existing Play upload certificate before using it. Do not distribute it through Play until the publishing identity, app ID, name and signing arrangement are confirmed.

## Naming

Google Play lists [Last Second: Timing Game by TickLark](https://play.google.com/store/apps/details?id=com.ticklark.lastsecond). The project owner confirmed that the game concepts differ and wants to continue with Last Second. Keep the existing title throughout development. The current ID is com.akkiei.lastsecond.

## Draft listing

**Short description**

Tap just before zero in 30 timing challenges with vanishing clocks and decoys.

**Full description**

Two seconds left. The digits disappear. Can you count down in your head and tap just before zero?

Last Second is a one-tap arcade game where every millisecond counts. You start with three lives. Tap too early and you miss out on points. Tap too late and you lose a life.

Can you land a Perfect?

Stop the clock with less than 40 milliseconds to spare to earn a Perfect. Chain Perfects together for up to four times the points.

Learn 30 ways the clock can trick you

In Blackout, the numbers vanish. In Shell Game, the real timer swaps places with decoys. In Reverse, the clock counts up and you have to stop it just before 5.00. Then boss rounds combine two tricks for double points.

Watch a demo and practice any challenge at your own pace. Take what you learned into Classic mode and earn up to 90 mastery stars.

Take on the Daily Challenge

Everyone gets the same ten rounds each day. You have three lives and one attempt, with three hard rounds at the end. Pause between rounds, pick up where you left off that day and share your score card with friends.

Play offline without an account, or sign in with Google Play Games. Track your best score and closest stop, then see if you can shave off one more millisecond.

## Listing assets

Review the [512 px icon](store/icon.png), [1024 × 500 feature graphic](store/feature.png), [phone captures](store/) and [privacy draft](PRIVACY.md) against the [Play listing guidance](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en). The sample score card illustrates sharing. Exclude it from gameplay screenshots. BrandTest renders the artwork into the debug app cache under store. Release builds include advertising dependencies when `adsEnabled=true`.

## Release checks

- Confirm the account and review [Google Play testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en). For applicable personal accounts created after 13 November 2023, plan for at least 12 continuously opted-in testers over 14 days before applying for production access.
- Current build targets API 36. Recheck [target API requirements](https://developer.android.com/google/play/requirements/target-sdk) at upload.
- Complete [physical playtesting](TESTING.md), check release performance, review lint warnings, test TalkBack and finalize the launcher icon, 512 px store icon, 1024 × 500 feature graphic and actual screenshots.
- Review asset rights, Android backup settings and data flows. Draft privacy summary: Scores, closest stop and preferences are saved in local app storage. Optional playtest history stays on the device until manually exported. See [telemetry](TELEMETRY.md) for retention, fields and deletion. Play Games sign-in is on and the leaderboard is off in 0.13.0. Verify the Android OAuth credentials and SDK disclosures. If the leaderboard is turned on, verify it too. From 0.14.0 rewarded ads are included with Google's sample ad. Set `adMobTestAds=false` for the production release. Confirm backup behavior, publisher contact and support details before publishing a policy.
- Complete content rating, audience, ads and Data safety forms. Prepare signing and protected key backup with the owner. Verify the signed build via internal testing. Obtain approval before publishing.

## Closed testing

Use the [Google Groups setup and invitation template](CLOSED_TESTING.md) for the closed track.
