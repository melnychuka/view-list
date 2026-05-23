package com.example.viewlist.data.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class EntryWithGenres(
    @Embedded val entry: Entry,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = EntryGenreCrossRef::class,
            parentColumn = "entryId",
            entityColumn = "genreId",
        ),
    )
    val genres: List<Genre>,
)
