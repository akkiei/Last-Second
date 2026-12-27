package com.akkiei.lastsecond

import android.os.SystemClock.elapsedRealtime
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.*
import com.akkiei.lastsecond.game.AdSchedule
import com.akkiei.lastsecond.game.ContinueGate
import com.akkiei.lastsecond.telemetry.RunEvent
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.*
import com.google.android.ump.*
import kotlinx.coroutines.*

@Composable
fun rewardActions(idle: Boolean): RewardActions {
    val activity = LocalActivity.current ?: return RewardActions()
    val info = remember(activity) { UserMessagingPlatform.getConsentInformation(activity) }
    var ad by remember { mutableStateOf<RewardedAd?>(null) }
    var showing by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf(false) }
    var generation by remember { mutableIntStateOf(0) }
    var loadedAt by remember { mutableLongStateOf(0L) }
    var schedule by remember { mutableStateOf<AdSchedule?>(null) }
    var initialized by remember { mutableStateOf(false) }
    val foreground by rememberUpdatedState(idle)

    fun invalidate() {
        generation++
        ad = null
        schedule = null
    }

    fun consentUpdated() {
        if (activity.isDestroyed || activity.isFinishing) return
        invalidate()
        privacy = info.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (info.canRequestAds()) schedule = AdSchedule()
    }

    DisposableEffect(activity) {
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            if (!activity.isDestroyed && !activity.isFinishing) {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { consentUpdated() }
            }
        }, { consentUpdated() })
        onDispose { invalidate() }
    }

    // Delay new requests while the player is timing a round. Already-started requests
    // may finish in the background, but cannot cross a change in consent.
    LaunchedEffect(idle, schedule) {
        val plan = schedule ?: return@LaunchedEffect
        if (!idle) return@LaunchedEffect
        val request = generation
        delay(plan.waitMs(elapsedRealtime()))
        if (!info.canRequestAds()) return@LaunchedEffect
        if (!initialized) {
            withContext(Dispatchers.IO) { MobileAds.initialize(activity.applicationContext) {} }
            initialized = true
        }
        if (!foreground || request != generation || !info.canRequestAds()) return@LaunchedEffect
        schedule = null
        RewardedAd.load(activity, BuildConfig.REWARDED_AD_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(value: RewardedAd) {
                    if (request == generation && info.canRequestAds()) {
                        loadedAt = elapsedRealtime()
                        ad = value
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (request == generation && info.canRequestAds()) {
                        schedule = plan.failed(elapsedRealtime())
                    }
                }
            })
    }

    LaunchedEffect(ad, idle) {
        val current = ad ?: return@LaunchedEffect
        if (!idle) return@LaunchedEffect
        delay((loadedAt + AdSchedule.MAX_AGE_MS - elapsedRealtime()).coerceAtLeast(0L))
        if (ad === current) {
            ad = null
            schedule = AdSchedule()
        }
    }

    val show: ShowReward? = ad?.takeIf { idle }?.let { current ->
        show@{ event, grant ->
            if (ad !== current || !foreground || activity.isFinishing || activity.isDestroyed) return@show
            ad = null
            if (!info.canRequestAds()) return@show
            if (!AdSchedule.fresh(loadedAt, elapsedRealtime())) {
                schedule = AdSchedule()
                return@show
            }
            val request = generation
            event(RunEvent.OPT_IN)
            val gate = ContinueGate(grant)
            current.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdImpression() = event(RunEvent.IMPRESSION)
                override fun onAdDismissedFullScreenContent() {
                    event(RunEvent.DISMISSED)
                    showing = false
                    gate.dismiss()
                    if (request == generation) schedule = AdSchedule()
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    event(RunEvent.SHOW_FAILED)
                    showing = false
                    gate.fail()
                    if (request == generation) schedule = AdSchedule().failed(elapsedRealtime())
                }
            }
            showing = true
            current.show(activity) {
                event(RunEvent.EARNED)
                gate.reward()
            }
        }
    }
    return RewardActions(show, if (privacy) ({
        invalidate()
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { consentUpdated() }
    }) else null, showing)
}
