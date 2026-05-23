package com.example.viewlist.data.backup

import android.content.Context
import android.util.Base64
import com.example.viewlist.data.db.AppDatabase
import com.example.viewlist.data.model.Entry
import com.example.viewlist.data.model.EntryGenreCrossRef
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class BackupManager(private val db: AppDatabase, private val context: Context) {

    data class ImportResult(val imported: Int, val skipped: Int)

    suspend fun exportToJson(): String {
        val entries = db.entryDao().getAll()
        val arr = JSONArray()

        for (entry in entries) {
            val genres = db.genreDao().getForEntry(entry.id)
            val obj = JSONObject().apply {
                put("title",      entry.title)
                put("category",   entry.category)
                put("status",     entry.status)
                put("rating",     entry.rating.toDouble())
                put("impression", entry.impression)
                put("watchedAt",  entry.watchedAt)
                put("createdAt",  entry.createdAt)
                put("genres",     JSONArray(genres.map { it.name }))
            }

            val imageUrl = entry.imageUrl
            if (imageUrl.startsWith("/")) {
                val file = File(imageUrl)
                if (file.exists()) {
                    obj.put("imageBase64", Base64.encodeToString(file.readBytes(), Base64.NO_WRAP))
                }
            } else {
                obj.put("imageUrl", imageUrl)
            }

            arr.put(obj)
        }

        return JSONObject().apply {
            put("version",    1)
            put("app",        "Мій списочок")
            put("exportedAt", System.currentTimeMillis())
            put("entries",    arr)
        }.toString(2)
    }

    suspend fun importFromJson(json: String): ImportResult {
        val root       = JSONObject(json)
        val entriesArr = root.getJSONArray("entries")
        var imported   = 0
        var skipped    = 0

        for (i in 0 until entriesArr.length()) {
            val obj       = entriesArr.getJSONObject(i)
            val createdAt = obj.getLong("createdAt")

            if (db.entryDao().findByCreatedAt(createdAt) != null) {
                skipped++
                continue
            }

            val imageUrl = when {
                obj.has("imageBase64") -> {
                    val b64 = obj.getString("imageBase64")
                    if (b64.isNotEmpty()) {
                        val bytes = Base64.decode(b64, Base64.NO_WRAP)
                        val dir   = File(context.filesDir, "images").also { it.mkdirs() }
                        val file  = File(dir, "${UUID.randomUUID()}.jpg")
                        file.writeBytes(bytes)
                        file.absolutePath
                    } else ""
                }
                else -> obj.optString("imageUrl", "")
            }

            val newId = db.entryDao().insert(
                Entry(
                    id         = 0L,
                    title      = obj.getString("title"),
                    category   = obj.optString("category", "Фільм"),
                    status     = obj.getString("status"),
                    rating     = obj.optDouble("rating", 0.0).toFloat(),
                    impression = obj.optString("impression", ""),
                    imageUrl   = imageUrl,
                    watchedAt  = obj.optLong("watchedAt", 0L),
                    createdAt  = createdAt,
                )
            )

            val genresArr = obj.optJSONArray("genres")
            if (genresArr != null) {
                for (j in 0 until genresArr.length()) {
                    val genreId = db.genreDao().getOrCreate(genresArr.getString(j))
                    db.genreDao().insertCrossRef(EntryGenreCrossRef(newId, genreId))
                }
            }

            imported++
        }

        return ImportResult(imported, skipped)
    }
}
