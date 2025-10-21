package br.edu.ifsp.scl.projetomoviesmanager.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: Movie): Long

    @Update
    suspend fun update(movie: Movie)

    @Delete
    suspend fun delete(movie: Movie)

    @Query("SELECT * FROM movie_table WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): Movie?

    @Query("SELECT * FROM movie_table ORDER BY title ASC")
    fun getAllMoviesSortedByName(): LiveData<List<Movie>>

    @Query("SELECT * FROM movie_table ORDER BY userRating DESC NULLS LAST, title ASC")
    fun getAllMoviesSortedByRating(): LiveData<List<Movie>>

    @Query("SELECT * FROM movie_table WHERE title = :title")
    suspend fun getMovieByTitle(title: String): Movie?
}