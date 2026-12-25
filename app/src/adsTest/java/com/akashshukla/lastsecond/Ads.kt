package com.akashshukla.lastsecond

import android.os.SystemClock
import androidx.compose.runtime.*
import com.akashshukla.lastsecond.game.ContinueGate
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.*
import com.google.android.ump.*
import kotlinx.coroutines.*

private const val SAMPLE_REWARD = "ca-app-pub-3940256099942544/5224354917"

@Composable
fun rewardActions(): RewardActions {
    val activity = androidx.activity.compose.LocalActivity.current ?: return RewardActions()
    val info = remember { UserMessagingPlatform.getConsentInformation(activity) }
    val scope = rememberCoroutineScope()
    var ad by remember { mutableStateOf<RewardedAd?>(null) }
    var privacy by remember { mutableStateOf(false) }
    var generation by remember { mutableIntStateOf(0) }
    var loadedAt by remember { mutableLongStateOf(0L) }

    fun refresh() {
        ad = null
        privacy = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        val request = ++generation
        if (!info.canRequestAds()) return
        scope.launch {
            withContext(Dispatchers.IO) { MobileAds.initialize(activity.applicationContext) {} }
            if (!info.canRequestAds() || request != generation) return@launch
            RewardedAd.load(activity,SAMPLE_REWARD,AdRequest.Builder().build(),object : RewardedAdLoadCallback() {
                override fun onAdLoaded(value: RewardedAd) {
                    if (request == generation && info.canRequestAds()) {
                        loadedAt = SystemClock.elapsedRealtime()
                        ad = value
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    android.util.Log.i("RewardTest","No test ad available, code ${error.code}")
                }
            })
        }
    }
    DisposableEffect(activity) {
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            if (!activity.isDestroyed) UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { refresh() }
        }, { refresh() })
        onDispose { generation++ }
    }
    LaunchedEffect(ad) {
        if (ad != null) {
            delay(55 * 60 * 1000L)
            refresh()
        }
    }
    val show: ((() -> Unit) -> Unit)? = ad?.let { current ->
        { grant ->
            if (ad === current && info.canRequestAds() &&
                SystemClock.elapsedRealtime()-loadedAt < 3600000 && !activity.isFinishing) {
                ad = null
                val gate = ContinueGate(grant)
                current.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        gate.dismiss()
                        refresh()
                    }
                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        gate.fail()
                        refresh()
                    }
                }
                current.show(activity) { gate.reward() }
            }
        }
    }
    return RewardActions(show, if (privacy) ({
        ad = null
        generation++
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { refresh() }
    }) else null)
}
