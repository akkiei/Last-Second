# Last Second closed testing with Google Groups

## Collect feedback

On 0.14.0, use the group's feedback channel. Ask which challenge felt unclear or repetitive, whether players want rankings with Google sign-in and how they felt about the optional extra life.

From 0.15.0 (currently local), open **Settings → Playtest feedback**, select any answers, review and choose a destination in Android. Players can edit or cancel. Collect [Stats exports](TELEMETRY.md) separately only from willing testers.

## Create the group

At [Google Groups](https://groups.google.com/), choose **Create group**. Suggested settings follow the [Google Groups setup guide](https://support.google.com/groups/answer/2464926?hl=en).

| Field | Suggested value |
| --- | --- |
| Name | Last Second Android Testers |
| Address | `akkiei-last-second-testers@googlegroups.com` if available |
| Description | Join the Android closed test for Last Second. Share feedback on timing, challenge instructions. |
| Who can join | Anyone can ask, with owner approval |
| Who can see conversations | Members |
| Who can see members | Owners and managers |
| Who can post | Members |

Keep tester identities and private links outside Git. Use a private feedback channel for screenshots containing account details. Never request credentials or raw telemetry in group posts.

## Configure the track

1. In [Play Console](https://play.google.com/console/), select Last Second. Open **Test and release → Testing → Closed testing → Manage track → Testers**.
2. Choose **Google Groups**, enter the actual group email address, supply a monitored feedback address or URL and save. Check that testers' countries are included. Follow [Google's closed testing guide](https://support.google.com/googleplay/android-developer/answer/9845334?hl=en).
3. For sign-in, complete [Play Games setup](PLAY_GAMES.md) for `com.akkiei.lastsecond`. Register the Play app signing certificate. Under **Grow users → Play Games Services → Setup and management → Testers → Release tracks**, choose **Add tracks** and enable this closed track. Check OAuth test audience access if applicable. [Google's Play Games tester instructions](https://developer.android.com/games/pgs/console/setup)
4. After release approval, roll out a signed bundle to the closed track. Copy the opt-in link from Play Console once available. Verify the complete flow with a tester account before inviting the rest of the group.
5. Monitor opt-ins in Play Console. For personal developer accounts created after 13 November 2023, at least 12 testers must remain opted in continuously for the preceding 14 days when applying for production access. Track feedback and fixes for the application. [Production access requirements](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)

## Invitation template

> Help test Last Second on Android! Use the same Google account for all three steps.
>
> 1. Join [group link] and wait for approval.
> 2. Open [Play Console opt-in link] and join the test. If you are in the internal test for this game, leave it first.
> 3. Install Last Second from Google Play and stay opted in for at least 14 days.
>
> Try a Classic run, Blackout practice and the Daily Challenge. Tell us where you got stuck, which instructions were unclear and what felt repetitive. You can also try Google Play Games sign-in in Settings. Send feedback to [feedback channel] with your device model and game version.
