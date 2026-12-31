package com.example.viewlist.data.backup

import android.content.Context
import android.util.Base64
import com.example.viewlist.data.db.AppDatabase
import com.example.viewlist.data.model.Entry
import com.example.viewlist.data.model.EntryGenreCrossRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Backup format (v2): a ZIP with
 *   backup.json      — entries; a gallery picture is referenced as "imageFile": "images/…"
 *   images/<name>    — the original picture files, byte for byte
 *
 * Export and import stream one picture at a time, so the size of the library doesn't matter.
 * (v1 put every picture into the JSON as Base64 and built it all in memory, which ran out of
 * memory with a few hundred pictures.) Import still accepts v1 .json files.
 */
class BackupManager(private val db: AppDatabase, private val context: Context) {

    data class ImportResult(val imported: Int, val skipped: Int)
    data class ExportResult(val entries: Int, val images: Int)

    suspend fun exportToZip(out: OutputStream): ExportResult = withContext(Dispatchers.IO) {
        val entries = db.entryDao().getAll()
        val arr = JSONArray()
        var images = 0

        ZipOutputStream(BufferedOutputStream(out)).use { zip ->
            // Pictures are already compressed (JPEG/PNG/WebP) — store them as-is, it's much faster
            zip.setLevel(Deflater.NO_COMPRESSION)
            for (entry in entries) {
                val obj = entryToJson(entry)
                val url = entry.imageUrl
                if (url.startsWith("/")) {
                    val file = File(url)
                    if (file.isFile) {
                        val name = "images/${images}_${entry.createdAt}.${safeExtension(file.name)}"
                        zip.putNextEntry(ZipEntry(name))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                        obj.put("imageFile", name)
                        images++
                    }
                } else if (url.isNotBlank()) {
                    obj.put("imageUrl", url)
                }
                arr.put(obj)
            }

            zip.setLevel(Deflater.DEFAULT_COMPRESSION)
            zip.putNextEntry(ZipEntry(MANIFEST))
            zip.write(
                JSONObject().apply {
                    put("version",    2)
                    put("app",        "Мій списочок")
                    put("exportedAt", System.currentTimeMillis())
                    put("entries",    arr)
                }.toString(2).toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()
        }
        ExportResult(entries.size, images)
    }

    /** Accepts a v2 .zip backup or a v1 .json backup (detected by content, not by file name). */
    suspend fun importBackup(input: InputStream): ImportResult = withContext(Dispatchers.IO) {
        val stream = BufferedInputStream(input)
        stream.mark(4)
        val isZip = stream.read() == 'P'.code && stream.read() == 'K'.code
        stream.reset()
        if (isZip) importZip(stream) else importEntries(stream.bufferedReader().readText()) { null }
    }

    private suspend fun importZip(input: InputStream): ImportResult {
        val imagesDir = File(context.filesDir, "images").also { it.mkdirs() }
        val extracted = mutableMapOf<String, File>()
        var manifest: String? = null

        try {
            ZipInputStream(input).use { zip ->
                while (true) {
                    val e = zip.nextEntry ?: break
                    when {
                        e.isDirectory -> Unit
                        e.name == MANIFEST -> manifest = zip.readBytes().toString(Charsets.UTF_8)
                        e.name.startsWith("images/") -> {
                            // Never use the archive's path on disk — a fresh random name only
                            val file = File(imagesDir, "${UUID.randomUUID()}.${safeExtension(e.name)}")
                            file.outputStream().use { zip.copyTo(it) }
                            extracted[e.name] = file
                        }
                    }
                    zip.closeEntry()
                }
            }
        } catch (t: Throwable) {
            extracted.values.forEach { it.delete() }
            throw t
        }

        val json = manifest ?: run {
            extracted.values.forEach { it.delete() }
            error("У архіві немає $MANIFEST")
        }

        val used = mutableSetOf<String>()
        val result = try {
            importEntries(json) { obj ->
                val name = obj.optString("imageFile")
                extracted[name]?.let { used += name; it.absolutePath }
            }
        } finally {
            // Pictures of skipped (already present) entries aren't needed
            extracted.filterKeys { it !in used }.values.forEach { it.delete() }
        }
        return result
    }

    /** [zipImage] resolves a v2 "imageFile" reference to a local path (null when absent). */
    private suspend fun importEntries(json: String, zipImage: (JSONObject) -> String?): ImportResult {
        val entriesArr = JSONObject(json).getJSONArray("entries")
        var imported   = 0
        var skipped    = 0

        for (i in 0 until entriesArr.length()) {
            val obj       = entriesArr.getJSONObject(i)
            val createdAt = obj.getLong("createdAt")

            if (db.entryDao().findByCreatedAt(createdAt) != null) {
                skipped++
                continue
            }

            val imageUrl = zipImage(obj) ?: when {
                obj.has("imageBase64") -> decodeLegacyImage(obj.getString("imageBase64"))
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

    private suspend fun entryToJson(entry: Entry): JSONObject {
        val genres = db.genreDao().getForEntry(entry.id)
        return JSONObject().apply {
            put("title",      entry.title)
            put("category",   entry.category)
            put("status",     entry.status)
            put("rating",     entry.rating.toDouble())
            put("impression", entry.impression)
            put("watchedAt",  entry.watchedAt)
            put("createdAt",  entry.createdAt)
            put("genres",     JSONArray(genres.map { it.name }))
        }
    }

    private fun decodeLegacyImage(b64: String): String {
        if (b64.isEmpty()) return ""
        val dir  = File(context.filesDir, "images").also { it.mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        file.writeBytes(Base64.decode(b64, Base64.NO_WRAP))
        return file.absolutePath
    }

    private fun safeExtension(name: String): String =
        name.substringAfterLast('.', "").lowercase()
            .takeIf { it.length in 1..5 && it.all(Char::isLetterOrDigit) } ?: "jpg"

    private companion object {
        const val MANIFEST = "backup.json"
    }
}
