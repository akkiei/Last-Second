package com.akashshukla.lastsecond.telemetry

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.io.Writer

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
        db.beginTransaction()
        try {
            db.insertWithOnConflict("attempts", null, fields, SQLiteDatabase.CONFLICT_IGNORE)
            db.execSQL("DELETE FROM attempts WHERE id <= (SELECT max(id) FROM attempts) - 10000")
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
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
        val header = Attempt.columns.joinToString(",")
        out.write(header + "\n")
        db.rawQuery("SELECT $header FROM attempts WHERE player=? ORDER BY id", arrayOf(player.toString())).use { c ->
            while (c.moveToNext()) {
                out.write(Attempt.columns.indices.joinToString(",") { c.getString(it) ?: "" } + "\n")
            }
        }
    }

    fun clear(player: Int) = query { db ->
        db.delete("attempts", "player=?", arrayOf(player.toString()))
    }
}
