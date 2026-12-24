package com.akashshukla.lastsecond

import androidx.test.platform.app.InstrumentationRegistry
import com.akashshukla.lastsecond.game.GameEngine
import com.akashshukla.lastsecond.telemetry.*
import java.io.File
import java.io.StringWriter
import org.junit.Assert.*
import org.junit.Test

class HistoryTest {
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
            store.record(Recorder(1).snapshot(game, Settings()))
            assertEquals(1, History(file).read(2).size)
            val csv = StringWriter()
            store.export(2, csv)
            val lines = csv.toString().trim().lines()
            assertEquals(2, lines.size)
            val data = lines[0].split(',').zip(lines[1].split(',')).toMap()
            assertEquals("2", data["player"])
            assertEquals("LATE", data["outcome"])
            assertEquals("-3000", data["remaining_us"])
            assertEquals("5003", data["tap_ms"])
            assertEquals("", data["shift_ms"])
            store.clear(2)
            assertTrue(store.read(2).isEmpty())
            assertEquals(1, store.read(1).size)
        } finally { android.database.sqlite.SQLiteDatabase.deleteDatabase(file) }
    }
}
