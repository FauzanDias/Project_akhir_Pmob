package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.BitmapFactory

class ImageRepository(context: Context) {

    private val dbHelper = ImageDatabaseHelper(context)

    fun saveImage(id: String, bitmap: Bitmap) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("id", id)
            put("image", bitmapToBytes(bitmap))
        }
        db.insertWithOnConflict(
            "images",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getImage(id: String): Bitmap? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT image FROM images WHERE id = ?",
            arrayOf(id)
        )

        val bitmap = if (cursor.moveToFirst()) {
            val bytes = cursor.getBlob(0)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } else null

        cursor.close()
        return bitmap
    }

    private fun bitmapToBytes(bitmap: Bitmap): ByteArray {
        val stream = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream) // 🔥 KECILKAN
        return stream.toByteArray()
    }
}