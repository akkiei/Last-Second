package com.akkiei.lastsecond

import android.app.Application
import android.net.Uri
import com.akkiei.lastsecond.telemetry.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.LongState
import androidx.compose.runtime.mutableLongStateOf
import android.content.Context
import android.os.SystemClock.uptimeMillis
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Run
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.store by preferencesDataStore("records")
private val dailyKey = stringPreferencesKey("daily_v1")
private val high = intPreferencesKey("high")
private val close = longPreferencesKey("close")
private val sound = booleanPreferencesKey("sound")
private val vibrate = booleanPreferencesKey("vibrate")
private val reduce = booleanPreferencesKey("reduce")

private val recording = booleanPreferencesKey("record_playtests")
private val slot = intPreferencesKey("tester_slot")
private val promptRuns = intPreferencesKey("sign_in_prompt_runs")
private val promptsShown = intPreferencesKey("sign_in_prompts_shown")

private fun Preferences.promptSchedule() = PromptSchedule(this[promptRuns] ?: 0, this[promptsShown] ?: 0)
private fun MutablePreferences.write(schedule: PromptSchedule) {
    this[promptRuns] = schedule.runs
    this[promptsShown] = schedule.shown
}

data class Settings(val best: Int = 0, val closest: Long? = null, val audio: Boolean = true,
                    val haptic: Boolean = true, val reduced: Boolean = false,
                    val logging: Boolean = false, val player: Int = 1)

data class Play(val round: Round, val phase: Phase, val run: Run, val result: Result?,
                val perfects: Int, val combo: Int, val closest: Long?, val record: Boolean,
                val discoveries: List<Trick> = emptyList(), val stars: Int = 0, val dailyDay: Long? = null,
                val canContinue: Boolean = false, val continued: Boolean = false,
                val day: Long = 0, val serial: Long = 0) {
    val lastDaily get() = dailyDay != null && round.number == DAILY_LENGTH
}

class PlayModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    val settings = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { Settings(it[high] ?: 0, it[close], it[sound] ?: true, it[vibrate] ?: true, it[reduce] ?: false,
            it[recording] ?: (BuildConfig.BUILD_TYPE == "playtest"), it[slot] ?: 1) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val signInPromptDue = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.promptSchedule().due }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun signInPromptShown() = save { it.write(it.promptSchedule().afterPrompt()) }

    fun preferences(s: Settings) = save {
        it[sound] = s.audio
        it[vibrate] = s.haptic
        it[reduce] = s.reduced
    }

    private val history = History(app.noBackupFilesDir.resolve("attempts.db"))
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val historyIO = Dispatchers.IO.limitedParallelism(1)
    private val records = MutableStateFlow<List<Observation>>(emptyList())
    val observations = records.asStateFlow()
    val notice = MutableStateFlow<String?>(null)
    private var recorder: Recorder? = null

    private fun onHistory(action: () -> Unit) {
        viewModelScope.launch(historyIO) {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { notice.value = "Could not access playtest data." }
        }
    }

    fun logging(enabled: Boolean) = save { it[recording] = enabled }
    fun selectPlayer(player: Int) {
        require(player in 1..5)
        records.value = emptyList()
        save { it[slot] = player }
    }

    fun loadHistory(player: Int) = onHistory {
        val rows = history.read(player)
        if (player == settings.value.player) records.value = rows
    }

    fun clearHistory(player: Int) = onHistory {
        history.clear(player)
        if (player == settings.value.player) records.value = emptyList()
        notice.value = "Tester $player history cleared."
    }

    fun exportHistory(player: Int, uri: Uri) = onHistory {
        val resolver = getApplication<Application>().contentResolver
        checkNotNull(resolver.openOutputStream(uri, "wt")).bufferedWriter().use { history.export(player, it) }
        notice.value = "Saved tester $player CSV."
    }

    private fun record(game: GameEngine) {
        val row = recorder?.snapshot(game, settings.value) ?: return
        onHistory { history.record(row) }
    }

    private fun save(change: (MutablePreferences) -> Unit) {
        viewModelScope.launch {
            try { store.edit { change(it) } }
            catch (e: IOException) { android.util.Log.w("Records", "Save failed", e) }
        }
    }

    private var serial = 0L
    private var runDay = java.time.LocalDate.now().toEpochDay()
    private val calendar = MutableStateFlow<DailyProgress?>(null)
    val daily = calendar.asStateFlow()

    fun startDaily() {
        val today = java.time.LocalDate.now().toEpochDay()
        val previous = calendar.value
        if (engine != null || !loaded.value || (previous != null && previous.day > today)) return
        val attempt = previous?.takeIf { it.day == today } ?: DailyProgress(today)
        if (attempt.finished) return
        calendar.value = attempt
        save { it[dailyKey] = attempt.encode() }
        serial++
        runDay = today
        recorder = null
        discoveries.clear()
        engine = dailyEngine(uptimeMillis(), attempt)
        update {}
    }

    fun rewarded(runSerial: Long) {
        if (serial == runSerial) update { revive(uptimeMillis()) }
    }

    private val collection = MutableStateFlow(CollectionState())
    val progress = collection.asStateFlow()
    private var deck = RoundPicker()
    private val discoveries = mutableListOf<Trick>()
    val loaded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val saved = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
                .first()
            collection.value = saved.progress()
            calendar.value = DailyProgress.decode(saved[dailyKey])
            loaded.value = true
        }
    }

    private fun complete(game: GameEngine) {
        if (game.round.practice) return
        if (game.dailyDay != null) {
            val summary = game.checkpoint()
            calendar.value = summary
            save { it[dailyKey] = summary.encode() }
            return
        }
        record(game)
        val t = game.round.trick
        val records = collection.value.records.toMutableMap()
        if (game.round.boss == null && t != Trick.PLAIN) {
            if (t !in records) discoveries += t
            records[t] = (records[t] ?: Mastery()).after(game.round, checkNotNull(game.result))
        }
        val snapshot = deck.progress(records)
        collection.value = snapshot
        save { it.writeProgress(snapshot) }
    }

    fun practice(r: Round) {
        recorder = null
        discoveries.clear()
        engine = GameEngine(uptimeMillis()) { r.copy(introduction = false, practice = true) }
        update {}
    }

    fun acknowledge() = update { acknowledge(uptimeMillis()) }

    private var engine: GameEngine? = null
    private var baseline = 0
    private val screen = MutableStateFlow<Play?>(null)
    val play = screen.asStateFlow()
    private val timer = mutableLongStateOf(0L)
    val time: LongState = timer
    private val elapsed = mutableLongStateOf(0L)
    val elapsedMs: LongState = elapsed

    private var lastPlayed: Result? = null

    fun consumeFeedback(result: Result): Boolean {
        if (lastPlayed === result) return false
        lastPlayed = result
        return true
    }

    private var rankedRun: RankedRun? = null

    internal fun finishRankedRun(board: ClassicBoard, play: Play) {
        if (play.serial != serial) return
        rankedRun?.finish(board, play)
        rankedRun = null
    }

    internal fun start(board: ClassicBoard? = null) {
        rankedRun = board?.let { RankedRun(it) }
        serial++
        runDay = java.time.LocalDate.now().toEpochDay()
        recorder = settings.value.let { if (it.logging) Recorder(it.player) else null }
        baseline = settings.value.best
        discoveries.clear()
        deck = RoundPicker(initial = progress.value, today = java.time.LocalDate.now().toEpochDay())
        engine = GameEngine(uptimeMillis(), pick = deck::next)
        update {}
    }

    fun home() {
        rankedRun = null
        engine?.let { if (it.result == null) record(it) }
        recorder = null
        engine = null
        screen.value = null
    }

    fun resume() = update {
        if (phase == Phase.RUNNING) recorder?.restart()
        resume(uptimeMillis())
    }
    fun frame(now: Long) {
        val game = engine ?: return
        val phase = game.phase
        game.frame(now)
        if (phase != game.phase) update {}
        if (game.phase == Phase.RUNNING) {
            timer.longValue = game.remainingUs(now)
            elapsed.longValue = game.elapsedMs(now)
        }
    }

    fun down(t: Long) = update { tap(t, uptimeMillis()) }
    fun next() = update { nextButton(uptimeMillis()) }

    private inline fun update(action: GameEngine.() -> Unit) {
        val game = engine ?: return
        // frame() can finish a timeout before calling update. Compare with the last published state.
        val old = screen.value?.result
        val wasOver = screen.value?.phase == Phase.GAME_OVER
        game.action()
        with(game) {
            if (phase == Phase.INTRO || phase == Phase.READY) timer.longValue = round.curve.startMs * 1000
            if (old == null && result != null) complete(game)
            if (!wasOver && phase == Phase.GAME_OVER && !round.practice && !continued) save { it.write(it.promptSchedule().afterRun()) }
            if (!round.practice && dailyDay == null && old == null && result != null && (run.score > settings.value.best ||
                    (closestUs ?: Long.MAX_VALUE) < (settings.value.closest ?: Long.MAX_VALUE))) {
                val score = run.score
                val precision = closestUs
                save { p ->
                    p[high] = maxOf(score, p[high] ?: 0)
                    precision?.let { p[close] = minOf(it, p[close] ?: it) }
                }
            }
            screen.value = Play(round, phase, run, result, perfects, bestCombo, closestUs, !round.practice && dailyDay == null && run.score > baseline,
                discoveries.toList(), progress.value.stars, dailyDay, canContinue,
                continued, runDay, serial)
        }
    }
}
