package br.edu.ifsp.scl.projetomoviesmanager.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre

@Dao
interface GenreDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(genre: Genre): Long

    @Delete
    suspend fun delete(genre: Genre)

    @Query("SELECT * FROM genre_table ORDER BY name COLLATE NOCASE ASC")
    fun getAllGenres(): LiveData<List<Genre>>

    @Query("SELECT * FROM genre_table WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getGenreByName(name: String): Genre?

    @Query("SELECT COUNT(*) FROM movie_table WHERE genreId = :genreId")
    suspend fun countMoviesWithGenre(genreId: Int): Int
}