# Play Console answers for closed testing · 0.14.0 (10)

These answers are for builds with ads. If 0.13.0 (9) is the only uploaded build, answer No to Ads and Advertising ID, leave out approximate location and device IDs, and mark app interactions and diagnostics as not shared.

Upload files are in [store/upload](store/upload). Menu names can vary between Play Console versions.

## Main store listing

| Field | Value |
| --- | --- |
| App name | Last Second |
| Short description | [short-description.txt](store/short-description.txt) |
| Full description | [full-description.txt](store/full-description.txt) |
| App icon | `icon.png` |
| Feature graphic | `feature.png` |
| Phone screenshots | Everything in `phone-screenshots`, in order. Do not include the icon or feature graphic. |
| Type and category | Game, Arcade |
| Contact email | A monitored address. It is shown publicly. |

## App content

| Declaration | Answer |
| --- | --- |
| Privacy policy | `https://akkiei.github.io/Last-Second/privacy.html` |
| Ads | Yes, the app contains ads |
| Sign in details | No. Google Play Games sign-in is optional and unlocks no content while the leaderboard is off. |
| Target age | 13-15, 16-17, 18 and over. Including younger ages adds Families policy requirements. |
| Advertising ID | Yes. Purposes: advertising or marketing, analytics, and fraud prevention. |
| News, health, financial, government | No |

## Data safety

Closed testing requires this form. Google says the developer is solely responsible for the answers, so review them against the [Play Games Services](https://developer.android.com/games/pgs/data-collection) and [AdMob](https://developers.google.com/admob/android/privacy/play-data-disclosure) data disclosures before submitting.

| Question | Suggested answer |
| --- | --- |
| Collects or shares required data types | Yes, through Play Games Services and AdMob |
| Encrypted in transit | Yes |
| Account creation | The game has no account system of its own. Google holds Play Games profiles. Google's pages do not say how to classify this. |
| Way to request deletion | Play Games data can be deleted through the Play Games profile or Google Account. Review whether that covers all declared data, including AdMob, before answering Yes. |

| Data type | Collected | Shared | Required or optional | Purpose |
| --- | --- | --- | --- | --- |
| Personal info: User IDs (gamer profile) | Yes | No | Optional | App functionality |
| App activity: App interactions (Play Games, AdMob) | Yes | Yes | Required | Analytics, advertising, fraud prevention |
| App info and performance: Crash logs, Diagnostics (Play Games, AdMob) | Yes | Yes | Required | Analytics, advertising, fraud prevention |
| Location: Approximate location (AdMob, estimated from IP address) | Yes | Yes | Required | Advertising, analytics, fraud prevention |
| Device or other IDs (AdMob) | Yes | Yes | Required | Advertising, analytics, fraud prevention |

"Shared: No" for the gamer profile treats Google as a service provider. AdMob says it collects and shares its data automatically, so those rows say Yes. Google calls advertising ID collection optional, but the device ID row also covers the app set ID. Settings, progress, scores and play history stay on the device and are not declared. Exports and score cards are sent only when the player chooses. If the leaderboard is turned on, also declare scores under App activity: Other actions.

## Content rating

Choose the **Game** category. Answer No to violence, fear, sexual content, language, drugs, gambling, purchases, location sharing and user communication. The only online feature is optional Google Play Games sign-in.

## Release notes

```
<en-US>
First closed test of Last Second. Stop the clock just before zero.
• 30 timing challenges with demos and practice
• A new Daily Challenge every day
• Optional Google Play Games sign-in
• Optional video ad for one extra life
Tell us what felt confusing, unfair or repetitive.
</en-US>
```
