package com.der1ckay.backlog

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

data class Game(
    val id: Long,
    val title: String,
    val platform: String,
    val status: String,
    val note: String
)

class GameStore(context: Context) : SQLiteOpenHelper(context, "backlog.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE games (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, platform TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT 'Backlog', note TEXT NOT NULL DEFAULT '')")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun all(): List<Game> {
        val result = mutableListOf<Game>()
        readableDatabase.rawQuery("SELECT id,title,platform,status,note FROM games ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) result += Game(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4))
        }
        return result
    }

    fun add(title: String, platform: String) {
        val values = ContentValues().apply { put("title", title.trim()); put("platform", platform.trim()) }
        writableDatabase.insert("games", null, values)
    }

    fun updateStatus(id: Long, status: String) {
        writableDatabase.execSQL("UPDATE games SET status=? WHERE id=?", arrayOf(status, id))
    }

    fun updateNote(id: Long, note: String) {
        writableDatabase.execSQL("UPDATE games SET note=? WHERE id=?", arrayOf(note, id))
    }

    fun delete(id: Long) {
        writableDatabase.delete("games", "id=?", arrayOf(id.toString()))
    }
}
