package com.akashshukla.lastsecond

import android.app.Application
import androidx.compose.runtime.LongState
import androidx.compose.runtime.mutableLongStateOf
import android.content.Context
import android.os.SystemClock.uptimeMillis
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akashshukla.lastsecond.game.*
import com.akashshukla.lastsecond.game.Run
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.store by preferencesDataStore("records")
private val high = intPreferencesKey("high")
private val close = longPreferencesKey("close")
private val sound = booleanPreferencesKey("sound")
private val vibrate = booleanPreferencesKey("vibrate")
private val reduce = booleanPreferencesKey("reduce")

data class Settings(val best: Int = 0, val closest: Long? = null, val audio: Boolean = true,
                    val haptic: Boolean = true, val reduced: Boolean = false)

data class Play(val round: Round, val phase: Phase, val run: Run, val result: Result?,
                val perfects: Int, val combo: Int, val closest: Long?, val record: Boolean)

class PlayModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    val settings = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { Settings(it[high] ?: 0, it[close], it[sound] ?: true, it[vibrate] ?: true, it[reduce] ?: false) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    fun preferences(s: Settings) = save {
        it[sound] = s.audio
        it[vibrate] = s.haptic
        it[reduce] = s.reduced
    }

    private fun save(change: (MutablePreferences) -> Unit) {
        viewModelScope.launch {
            try { store.edit { change(it) } }
            catch (e: IOException) { android.util.Log.w("Records", "Save failed", e) }
        }
    }

    private var engine: GameEngine? = null
    private var baseline = 0
    private val screen = MutableStateFlow<Play?>(null)
    val play = screen.asStateFlow()
    private val timer = mutableLongStateOf(0L)
    val time: LongState = timer

    private var lastPlayed: Result? = null

    fun consumeFeedback(result: Result): Boolean {
        if (lastPlayed === result) return false
        lastPlayed = result
        return true
    }

    fun start() {
        baseline = settings.value.best
        engine = GameEngine(uptimeMillis())
        update {}
    }

    fun home() {
        engine = null
        screen.value = null
    }

    fun resume() = update { resume(uptimeMillis()) }
    fun frame(now: Long) {
        val game = engine ?: return
        val phase = game.phase
        game.frame(now)
        if (phase != game.phase) update {}
        if (game.phase == Phase.RUNNING) timer.longValue = game.remainingUs(now)
    }

    fun down(t: Long) = update { tap(t, uptimeMillis()) }
    fun next() = update { nextButton(uptimeMillis()) }

    private inline fun update(action: GameEngine.() -> Unit) {
        val game = engine ?: return
        val old = game.result
        game.action()
        with(game) {
            if (phase == Phase.READY) timer.longValue = round.curve.startMs * 1000
            if (old == null && result != null && (run.score > settings.value.best ||
                    (closestUs ?: Long.MAX_VALUE) < (settings.value.closest ?: Long.MAX_VALUE))) {
                val score = run.score
                val precision = closestUs
                save { p ->
                    p[high] = maxOf(score, p[high] ?: 0)
                    precision?.let { p[close] = minOf(it, p[close] ?: it) }
                }
            }
            screen.value = Play(round, phase, run, result, perfects, bestCombo, closestUs, run.score > baseline)
        }
    }
}
