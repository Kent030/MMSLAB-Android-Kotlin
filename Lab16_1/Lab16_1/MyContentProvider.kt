package com.example.lab16_1

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri

class MyContentProvider : ContentProvider() {

    private lateinit var dbrw: SQLiteDatabase

    override fun onCreate(): Boolean {
        val context = context ?: return false
        dbrw = MyDBHelper(context).writableDatabase
        return true
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val book = values ?: return null
        val rowId = dbrw.insert("myTable", null, book)
        return Uri.parse("content://com.example.lab16_1/$rowId")
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        val name = selection ?: return 0
        val price = values ?: return 0
        return dbrw.update("myTable", price, "book=?", arrayOf(name))
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        val name = selection ?: return 0
        return dbrw.delete("myTable", "book=?", arrayOf(name))
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        return if (selection == null) {
            dbrw.query("myTable", null, null, null, null, null, null)
        } else {
            dbrw.query("myTable", null, "book=?", arrayOf(selection), null, null, null)
        }
    }

    override fun getType(uri: Uri): String? = null
}
