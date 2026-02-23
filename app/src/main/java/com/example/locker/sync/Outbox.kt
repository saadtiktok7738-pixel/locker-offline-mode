package com.example.locker.sync

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

/** Pending decisions waiting to be sent. Rows hold results and ids, never images. */
class Outbox(context: Context) : SQLiteOpenHelper(context, "outbox.db", null, 1) {

    data class Row(val id: String, val json: String)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE outbox (id TEXT PRIMARY KEY, json TEXT NOT NULL, created INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun enqueue(personId: Long?, outcome: String, similarity: Float): String {
        val id = UUID.randomUUID().toString()
        val json = """{"id":"$id","person":${personId ?: "null"},"outcome":"$outcome","sim":$similarity,"t":${System.currentTimeMillis()}}"""
        writableDatabase.insert("outbox", null, ContentValues().apply {
            put("id", id); put("json", json); put("created", System.currentTimeMillis())
        })
        return id
    }

    fun pending(limit: Int = 50): List<Row> =
        readableDatabase.rawQuery("SELECT id, json FROM outbox ORDER BY created LIMIT ?", arrayOf(limit.toString())).use { c ->
            buildList { while (c.moveToNext()) add(Row(c.getString(0), c.getString(1))) }
        }

    fun remove(id: String) { writableDatabase.delete("outbox", "id = ?", arrayOf(id)) }

    fun size(): Int = readableDatabase.rawQuery("SELECT COUNT(*) FROM outbox", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
}
