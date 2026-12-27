package com.akkiei.lastsecond.telemetry

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.sqlite.transaction
import java.io.File
import java.io.Writer

// Per-round flags, never ad identifiers. Repeated callbacks count once.
enum class RunEvent { ELIGIBLE, ADS_OFF, OFFER, OPT_IN, IMPRESSION, DISMISSED, SHOW_FAILED, EARNED, RESUMED, PLAY_AGAIN }

/** Call on the serial IO dispatcher. Files live under noBackupFilesDir. */
class History(private val file: File) {
    private fun <T> query(block: (SQLiteDatabase) -> T): T {
        return SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            if (db.version == 0) {
                val fields = Attempt.columns.joinToString(",") {
                    if (it in setOf("build", "run_id", "day", "challenge", "tier", "outcome")) "$it TEXT"
                    else "$it INTEGER"
                }
                db.execSQL("CREATE TABLE IF NOT EXISTS attempts (id INTEGER PRIMARY KEY, $fields, UNIQUE(run_id,round_no))")
                db.version = 1
            }
            if (db.version == 1) {
                db.transaction {
                    db.execSQL("ALTER TABLE attempts ADD COLUMN events TEXT NOT NULL DEFAULT ''")
                    db.version = 2
                }
            }
            block(db)
        }
    }

    fun record(a: Attempt) = query { db ->
        val fields = ContentValues()
        val values = a.values()
        check(values.size == Attempt.columns.size)
        Attempt.columns.forEachIndexed { i, key ->
            when (val value = values[i]) {
                null -> fields.putNull(key)
                is Boolean -> fields.put(key, value)
                else -> fields.put(key, value.toString())
            }
        }
        db.transaction {
            db.insertWithOnConflict("attempts", null, fields, SQLiteDatabase.CONFLICT_IGNORE)
            db.execSQL("DELETE FROM attempts WHERE id <= (SELECT max(id) FROM attempts) - 10000")
        }
    }

    fun event(runId: String, round: Int, event: RunEvent) = query { db ->
        db.execSQL("""UPDATE attempts SET events = CASE WHEN events='' THEN ? ELSE events || '|' || ? END
            WHERE run_id=? AND round_no=? AND instr('|' || events || '|', '|' || ? || '|')=0""",
            arrayOf<Any>(event.name, event.name, runId, round, event.name))
    }

    fun read(player: Int) = query { db ->
        db.rawQuery("SELECT challenge,tier,round_no,outcome FROM attempts WHERE player=? ORDER BY id",
            arrayOf(player.toString())).use { c ->
            buildList {
                while (c.moveToNext()) add(Observation(c.getString(0), c.getString(1), c.getInt(2), c.getString(3)))
            }
        }
    }

    fun export(player: Int, out: Writer) = query { db ->
        val header = Attempt.columns.joinToString(",") + ",events"
        out.write(header + "\n")
        db.rawQuery("SELECT $header FROM attempts WHERE player=? ORDER BY id", arrayOf(player.toString())).use { c ->
            while (c.moveToNext()) {
                out.write((0 until c.columnCount).joinToString(",") { c.getString(it) ?: "" } + "\n")
            }
        }
    }

    fun clear(player: Int) = query { db ->
        db.delete("attempts", "player=?", arrayOf(player.toString()))
    }
}
