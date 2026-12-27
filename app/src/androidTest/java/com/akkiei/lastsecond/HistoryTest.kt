package com.akkiei.lastsecond

import androidx.test.platform.app.InstrumentationRegistry
import com.akkiei.lastsecond.game.GameEngine
import com.akkiei.lastsecond.telemetry.*
import java.io.File
import java.io.StringWriter
import org.junit.Assert.*
import org.junit.Test

class HistoryTest {
    @Test fun upgradesExistingHistoryWithoutLosingRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("legacy-history", ".db", context.noBackupFilesDir)
        try {
            android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
                db.execSQL("CREATE TABLE attempts (id INTEGER PRIMARY KEY, " +
                    Attempt.columns.joinToString(",") {
                        if (it in setOf("build", "run_id", "day", "challenge", "tier", "outcome")) "$it TEXT"
                        else "$it INTEGER"
                    } + ", UNIQUE(run_id,round_no))")
                db.execSQL("INSERT INTO attempts(player,run_id,round_no,outcome) VALUES(1,'old',1,'GOOD')")
                db.version = 1
            }
            val csv = StringWriter()
            History(file).export(1, csv)
            val rows = csv.toString().trim().lines()
            assertTrue(rows.first().endsWith(",events"))
            assertTrue(rows.last().contains(",GOOD,"))
            assertTrue(rows.last().endsWith(","))
        } finally { android.database.sqlite.SQLiteDatabase.deleteDatabase(file) }
    }

    @Test fun deduplicatesExportsAndIsolatesTesters() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("test-history", ".db", context.noBackupFilesDir)
        try {
            val store = History(file)
            val game = GameEngine(0)
            game.frame(800)
            game.tap(5803)
            val row = Recorder(2).snapshot(game, Settings())
            store.record(row)
            store.record(row)
            repeat(2) { store.event(row.runId, row.number, RunEvent.OFFER) }
            store.event(row.runId, row.number + 1, RunEvent.OPT_IN)
            store.event(row.runId, row.number, RunEvent.PLAY_AGAIN)
            store.record(Recorder(1).snapshot(game, Settings()))
            assertEquals(1, History(file).read(2).size)
            val csv = StringWriter()
            store.export(2, csv)
            val lines = csv.toString().trim().lines()
            assertEquals(2, lines.size)
            val data = lines[0].split(',').zip(lines[1].split(',')).toMap()
            assertEquals("OFFER|PLAY_AGAIN", data["events"])
            assertEquals("2", data["player"])
            assertEquals("LATE", data["outcome"])
            assertEquals("-3000", data["remaining_us"])
            assertEquals("5003", data["tap_ms"])
            assertEquals("", data["shift_ms"])
            store.clear(2)
            store.event(row.runId, row.number, RunEvent.EARNED)
            assertTrue(store.read(2).isEmpty())
            assertEquals(1, store.read(1).size)
        } finally { android.database.sqlite.SQLiteDatabase.deleteDatabase(file) }
    }
}
