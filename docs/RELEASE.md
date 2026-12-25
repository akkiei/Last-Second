# Release preparation

**Internal testing only.** The release bundle is unsigned. Do not distribute it through Play until the publishing identity, app ID, name and signing arrangement are confirmed.

## Naming

Google Play lists [Last Second: Timing Game by TickLark](https://play.google.com/store/apps/details?id=com.ticklark.lastsecond). The project owner confirmed that the game concepts differ and wants to continue with Last Second. Keep the existing title throughout development. The current ID is com.akkiei.lastsecond.

## Draft listing

**Short description**

Tap before zero. Survive three lives, trick timers and your own nerves.

**Full description**

How close can you get to zero? Tap anywhere to stop the countdown. Wait too long and you lose a life. Stop within the last 40 milliseconds to earn a Perfect, then chain Perfects for up to four times the points.

Discover 30 timing challenges. Count in the dark, follow a spark or stop a falling clock before impact. Practice any challenge, earn up to 90 stars and take on double-point boss rounds. Try ten new rounds in the Daily Challenge and share your score. Play offline.

## Listing assets

Review the [512 px icon](store/icon.png), [1024 × 500 feature graphic](store/feature.png), [phone captures](store/) and [privacy draft](PRIVACY.md) against the [Play listing guidance](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en). The sample score card illustrates sharing. Exclude it from gameplay screenshots. BrandTest renders the artwork into the debug app cache under store. Only the separate adsTest variant includes advertising dependencies.

## Release checks

- Confirm the account and review [Google Play testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en). For applicable personal accounts created after 13 November 2023, plan for at least 12 continuously opted-in testers over 14 days before applying for production access.
- Current build targets API 36. Recheck [target API requirements](https://developer.android.com/google/play/requirements/target-sdk) at upload.
- Complete [physical playtesting](TESTING.md), check release performance, review lint warnings, test TalkBack and finalize the launcher icon, 512 px store icon, 1024 × 500 feature graphic and actual screenshots.
- Review asset rights, Android backup settings and data flows. Draft privacy summary: Scores, closest stop and preferences are saved in local app storage. Optional playtest history stays on the device until manually exported. See [telemetry](TELEMETRY.md) for retention, fields and deletion. Standard builds use Google Play Games for profiles and Classic rankings. Verify the configured Android OAuth credentials, public leaderboard and SDK disclosures. Ads remain isolated to adsTest. Confirm backup behavior, publisher contact and support details before publishing a policy.
- Complete content rating, audience, ads and Data safety forms. Prepare signing and protected key backup with the owner. Verify the signed build via internal testing. Obtain approval before publishing.

## Closed testing

Use the [Google Groups setup and invitation template](CLOSED_TESTING.md) for the closed track.
