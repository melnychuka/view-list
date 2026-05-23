package com.example.viewlist.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.viewlist.data.model.EntryGenreCrossRef
import com.example.viewlist.data.model.Genre
import kotlinx.coroutines.flow.Flow

@Dao
interface GenreDao {

    @Query("SELECT * FROM genres ORDER BY name ASC")
    fun getAllFlow(): Flow<List<Genre>>

    @Query("SELECT * FROM genres WHERE name LIKE '%' || :query || '%' ORDER BY name ASC LIMIT 8")
    suspend fun search(query: String): List<Genre>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(genre: Genre): Long

    @Query("SELECT id FROM genres WHERE name = :name LIMIT 1")
    suspend fun idByName(name: String): Long?

    suspend fun getOrCreate(name: String): Long =
        idByName(name) ?: insert(Genre(name = name))

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(ref: EntryGenreCrossRef)

    @Query("DELETE FROM entry_genre_cross_ref WHERE entryId = :entryId")
    suspend fun clearForEntry(entryId: Long)

    @Query("""
        SELECT genres.* FROM genres
        INNER JOIN entry_genre_cross_ref ON genres.id = entry_genre_cross_ref.genreId
        WHERE entry_genre_cross_ref.entryId = :entryId
        ORDER BY genres.name ASC
    """)
    suspend fun getForEntry(entryId: Long): List<Genre>
}
