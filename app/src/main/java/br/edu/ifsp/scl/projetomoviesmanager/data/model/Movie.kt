package br.edu.ifsp.scl.projetomoviesmanager.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "movie_table",
        indices = [Index(value = ["title"], unique = true)],
        foreignKeys = [ForeignKey(
            entity = Genre::class,
            parentColumns = ["genre_id"],
            childColumns = ["genreId"],
            onDelete = ForeignKey.RESTRICT
            )]
        )

data class Movie (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val releaseYear: Int,
    val duration: Int,
    val studio: String,
    val isWatched: Boolean = false,
    val userRating: Float? = null,
    val genreId: Int
)