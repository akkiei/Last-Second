package com.akkiei.lastsecond

import androidx.datastore.preferences.core.*
import com.akkiei.lastsecond.game.*

private val collectionKey = stringSetPreferencesKey("challenge_records")
private val recentKey = stringPreferencesKey("recent_challenges")
private val openerKey = stringPreferencesKey("first_challenge")
private val bossKey = stringPreferencesKey("last_boss")
private val dayKey = longPreferencesKey("last_played_day")
private val bagKey = stringPreferencesKey("shuffle_bag")

fun Preferences.progress(): CollectionState {
    fun tricks(key: Preferences.Key<String>) = get(key).orEmpty().split(',').mapNotNull { name ->
        Trick.entries.find { it.name == name }
    }
    val records = get(collectionKey).orEmpty().mapNotNull { entry ->
        val parts = entry.split('|')
        val t = Trick.entries.find { it.name == parts.first() } ?: return@mapNotNull null
        if (parts.size !in 5..6) return@mapNotNull null
        t to Mastery(parts[1].toInt(), parts[2].toInt(), parts[3].toLongOrNull(), parts[4].toBoolean(),
            parts.getOrNull(5).orEmpty().filter { it in "ELS" }.takeLast(6))
    }.toMap()
    return CollectionState(records, tricks(recentKey), Trick.entries.find { it.name == get(openerKey) },
        get(dayKey) ?: 0, tricks(bagKey), Boss.entries.find { it.name == get(bossKey) })
}

fun MutablePreferences.writeProgress(state: CollectionState) {
    this[collectionKey] = state.records.map { (t, m) ->
        listOf(t.name, m.attempts, m.stars, m.bestUs ?: "", m.hardSeen, m.recent).joinToString("|")
    }.toSet()
    this[recentKey] = state.recent.joinToString(",")
    this[bagKey] = state.bag.joinToString(",")
    this[openerKey] = state.opener?.name.orEmpty()
    this[bossKey] = state.lastBoss?.name.orEmpty()
    this[dayKey] = state.lastDay
}
