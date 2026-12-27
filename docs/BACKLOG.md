# Last Second backlog

## ADS-01 · Optional AdMob continue

0.15.0 local check. A sample reward and the one-reward limit passed on the emulator. UMP reported no forms for the app ID. Configure the applicable messages under AdMob Privacy & messaging and verify eligibility, refusal and privacy options before live ads.

**Priority P1 · Test integration available in 0.11.0.** **From 0.14.0, `adsEnabled=true` adds the same optional offer to debug, playtest and release, using Google's sample ad.** The separate adsTest APK uses the [Google sample app ID](https://developers.google.com/admob/android/quick-start) and rewarded test unit. UMP runs at launch. The offer requires consent eligibility, an available ad and a classic loss after round five. With `adsEnabled=false`, debug, playtest and release exclude the ad and consent SDKs. Measure ad-free replay and retention before any production trial.

On the API 37 emulator a sample reward after round six restored one life in round seven. Losing it ended the run without another offer. JVM tests cover reversed and duplicate callbacks, failure and no reward. Production IDs are configured. Consent message configuration, failure testing and rollout remain open. Set `adMobTestAds=false` in `gradle.properties` for the production release.

Local checks cover failure, missing offers, duplicate callbacks, dismissal without reward, sample reward, one continue, replay and database upgrade. The [optional offers report](TELEMETRY.md) includes observed offers, impressions, rewards, display failures, resumed runs and immediate replays. No production campaign or revenue measurement has run.

### Player experience

- [x] After the last life in a classic run, keep **Play Again** immediately available in its usual position. Show a separate **Watch ad for 1 extra life** button only when an eligible rewarded ad is ready. Keep Home available. Never open an ad automatically or place the offer under a preceding tap.
- [x] On earning the reward, keep the score, apply the normal late combo reset, restore exactly one life and show Ready before the next round. Allow one earned continue per run. No offers in onboarding, practice or Daily Challenge.
- [x] Keep banners, app-open ads and forced interstitials out of the initial rollout. Keep countdowns, instructions, ordinary results and retries uninterrupted.

Google’s [rewarded ad guidance](https://admob.google.com/home/resources/best-practices-for-in-app-rewarded-video-ads/) describes matching rewards to useful moments in play. Its [reward policies](https://support.google.com/admob/answer/7313578?hl=en) require a clear offer, affirmative choice for this format, freedom to decline and delivery of earned rewards. The one-life cap and placement are product decisions for Last Second.

### Implementation and acceptance checks

- [ ] Confirm target audience and applicable age settings. Configure [Google UMP](https://developers.google.com/admob/android/privacy), refresh consent information on launch, offer privacy options when required and gate requests on eligibility. Review SDK data collection, the privacy policy, Play Data safety and the Contains ads declaration before rollout.
- [x] Use [AdMob rewarded ads for Android](https://developers.google.com/admob/android/rewarded) and test ad units in development and playtests. Preload outside active timing. Hide unavailable offers and preserve offline play. Never delay retry waiting for an ad.
- [ ] Grant the life only from the earned-reward callback, once per run. Handle dismissal and reward callbacks in either order. Test duplicate taps, recreation, backgrounding, skipped ads, no fill, offline mode and display failure. No stale callback may alter a different run.
- [ ] Pause game audio and haptics while the ad is open. Verify Ready starts only after the ad closes and the player returns.
- [ ] Use a staged rollout with an ad-free comparison group. Track offers, opt-ins, impressions, rewards, resumed runs, failures, immediate retries, return rate and revenue per active player. Tag post-continue attempts so they can be excluded from difficulty analysis. Keep local logging controls intact and exclude advertising identifiers from playtest exports.
- [ ] Compare gameplay and retention against baseline before expanding. Disable offers if they block replay, disrupt timing or fail to deliver earned lives.

## ADS-02 · Optional one-time purchase

**Priority P2 · Deferred.** After validating ADS-01, evaluate a one-time purchase that grants the same single continue per run without watching an ad. Explain this exact benefit before checkout and support purchase restoration.

## LEAD-01 · Decide the leaderboard for production

**Priority P1 · Off through 0.17.0.** The local feedback form asks about ranking preferences. `leaderboardEnabled=false` in [gradle.properties](../gradle.properties) hides the World Leaderboard button and stops score submission. Google Play Games sign-in and the guest prompt stay on. The leaderboard code remains and can be restored with the flag.

It was turned off for closed testing while choosing between Google's leaderboard and an app-owned one. Rankings also need Google sign-in, which adds review access and Data safety work. Score submission was not verified on a device.

- [ ] Ask closed testers whether they want world rankings and whether needing Google sign-in for them would put them off.
- [ ] Choose Google Play Games or an app-owned leaderboard (LEAD-02) before applying for production.
- [ ] If Google Play Games is chosen, follow the release steps beside the flag in `gradle.properties` and the [setup guide](PLAY_GAMES.md).

## LEAD-02 · App-owned leaderboard

**Priority P2 · Deferred, not started.** Let players join worldwide Classic rankings with a nickname and no Google sign-in. This gives control over design and allows daily or weekly boards. It also makes the publisher responsible for a server, player data, cheating and nickname moderation.

### Proposed approach

Use Firebase Anonymous Authentication and Cloud Firestore behind the existing `ClassicBoard` interface. The [free Spark plan](https://firebase.google.com/pricing) needs no payment method and [allows](https://firebase.google.com/docs/firestore/quotas) 50,000 reads and 20,000 writes per day. Its pricing table does not offer Cloud Functions, so server code would need the paid Blaze plan. Firebase [API keys can be in public code](https://firebase.google.com/docs/projects/api-keys) when security rules and key restrictions are in place.

### Implementation and acceptance checks

- [ ] Add nickname entry, a rankings screen, and loading, empty, offline and error states. Never block or delay gameplay.
- [ ] Write security rules so players change only their own entry, scores stay in valid ranges and an entry cannot be lowered. Test the rules with the Firebase emulator.
- [ ] Decide how to handle faked scores. Rules cannot prove that a score was earned. Consider Play Integrity, server checks and manual removal.
- [ ] Limit nickname length and characters and filter offensive names. Review Google's [user-generated content policy](https://support.google.com/googleplay/android-developer/answer/9876937), which requires accepted terms, reporting and blocking. It does not mention nicknames, so assume it applies.
- [ ] Provide in-app and web deletion for leaderboard data. Google's [account deletion rules](https://support.google.com/googleplay/android-developer/answer/13327111) do not say whether anonymous accounts count.
- [ ] Decide what happens after a reinstall or phone change. Without a linked account, players may lose access to their entry.
- [ ] Update the privacy policy, Data safety form and content rating. Review the [Firebase data disclosure](https://firebase.google.com/docs/android/play-data-disclosure), which lists IP addresses and user IDs for Authentication.
- [ ] Set usage alerts and page rankings so popular boards stay within the read limit.
