package br.edu.ifsp.scl.projetomoviesmanager.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "genre_table",
    indices = [Index(value = ["name"], unique = true)]
)
data class Genre(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "genre_id")
    val id: Int = 0,
    val name: String
)