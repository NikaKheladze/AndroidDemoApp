package com.example.demoapp.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.demoapp.data.model.Item

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "demoapp.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_ITEMS = "items"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        onCreate(db)
    }

    // CREATE
    fun insertItem(item: Item): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, item.id)
            put(COLUMN_TITLE, item.title)
            put(COLUMN_DESCRIPTION, item.description)
            put(COLUMN_TIMESTAMP, item.timestamp)
        }
        return db.insert(TABLE_ITEMS, null, values)
    }

    // READ
    fun getAllItems(): List<Item> {
        val items = mutableListOf<Item>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ITEMS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getString(it.getColumnIndexOrThrow(COLUMN_ID))
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                val timestamp = it.getLong(it.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                items.add(Item(id, title, description, timestamp))
            }
        }
        return items
    }

    fun getItemById(id: String): Item? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ITEMS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(id),
            null,
            null,
            null
        )

        cursor.use {
            if (it.moveToFirst()) {
                val itemId = it.getString(it.getColumnIndexOrThrow(COLUMN_ID))
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                val timestamp = it.getLong(it.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                return Item(itemId, title, description, timestamp)
            }
        }
        return null
    }

    // UPDATE
    fun updateItem(item: Item): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, item.title)
            put(COLUMN_DESCRIPTION, item.description)
            put(COLUMN_TIMESTAMP, item.timestamp)
        }
        return db.update(
            TABLE_ITEMS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(item.id)
        )
    }

    // DELETE
    fun deleteItem(id: String): Int {
        val db = writableDatabase
        return db.delete(TABLE_ITEMS, "$COLUMN_ID = ?", arrayOf(id))
    }

    fun deleteAllItems(): Int {
        val db = writableDatabase
        return db.delete(TABLE_ITEMS, null, null)
    }
}
