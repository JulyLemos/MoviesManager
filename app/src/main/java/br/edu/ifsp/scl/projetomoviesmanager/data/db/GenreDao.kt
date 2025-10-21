package br.edu.ifsp.scl.projetomoviesmanager.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre

@Dao
interface GenreDao {

    @Insert
    suspend fun insert(genre: Genre)

    @Delete
    suspend fun delete(genre: Genre)

    @Query("SELECT * FROM genre_table ORDER BY name ASC")
    fun getAllGenres(): LiveData<List<Genre>>

    @Query("SELECT * FROM genre_table WHERE name = :name")
    suspend fun getGenreByName(name: String): Genre?
}