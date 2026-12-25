# Last Second backlog

## ADS-01 · Optional AdMob continue

**Priority P1 · Test integration available in 0.11.0.** The separate adsTest APK uses the [Google sample app ID](https://developers.google.com/admob/android/quick-start) and rewarded test unit. UMP runs at launch. The offer requires consent eligibility, an available ad and a classic loss after round five. Debug, playtest and release exclude both Google SDKs. Measure ad-free replay and retention before any production trial.

On the API 37 emulator a sample reward after round six restored one life in round seven. Losing it ended the run without another offer. JVM tests cover reversed and duplicate callbacks, failure and no reward. Production IDs, audience decisions, consent message configuration, failure testing and rollout remain open.

### Player experience

- [x] After the last life in a classic run, keep **Play Again** immediately available in its usual position. Show a separate **Watch ad for 1 extra life** button only when an eligible rewarded ad is ready. Keep Home available. Never open an ad automatically or place the offer under a preceding tap.
- [x] On earning the reward, keep the score, apply the normal late combo reset, restore exactly one life and show Ready before the next round. Allow one earned continue per run. No offers in onboarding, practice or Daily Challenge.
- [x] Keep banners, app-open ads and forced interstitials out of the initial rollout. Keep countdowns, instructions, ordinary results and retries uninterrupted.

Google’s [rewarded ad guidance](https://admob.google.com/home/resources/best-practices-for-in-app-rewarded-video-ads/) describes matching rewards to useful moments in play. Its [reward policies](https://support.google.com/admob/answer/7313578?hl=en) require a clear offer, affirmative choice for this format, freedom to decline and delivery of earned rewards. The one-life cap and placement are product decisions for Last Second.

### Implementation and acceptance checks

- [ ] Confirm target audience and applicable age settings. Configure [Google UMP](https://developers.google.com/admob/android/privacy), refresh consent information on launch, offer privacy options when required and gate requests on eligibility. Review SDK data collection, the privacy policy, Play Data safety and the Contains ads declaration before rollout.
- [ ] Use [AdMob rewarded ads for Android](https://developers.google.com/admob/android/rewarded) and test ad units in development and playtests. Preload outside active timing. Hide unavailable offers and preserve offline play. Never delay retry waiting for an ad.
- [ ] Grant the life only from the earned-reward callback, once per run. Handle dismissal and reward callbacks in either order. Test duplicate taps, recreation, backgrounding, skipped ads, no fill, offline mode and display failure. No stale callback may alter a different run.
- [ ] Pause game audio and haptics while the ad is open. Verify Ready starts only after the ad closes and the player returns.
- [ ] Use a staged rollout with an ad-free comparison group. Track offers, opt-ins, impressions, rewards, resumed runs, failures, immediate retries, return rate and revenue per active player. Tag post-continue attempts so they can be excluded from difficulty analysis. Keep local logging controls intact and exclude advertising identifiers from playtest exports.
- [ ] Compare gameplay and retention against baseline before expanding. Disable offers if they block replay, disrupt timing or fail to deliver earned lives.

## ADS-02 · Optional one-time purchase

**Priority P2 · Deferred.** After validating ADS-01, evaluate a one-time purchase that grants the same single continue per run without watching an ad. Explain this exact benefit before checkout and support purchase restoration.
