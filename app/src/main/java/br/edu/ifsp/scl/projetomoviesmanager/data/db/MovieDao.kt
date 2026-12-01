package br.edu.ifsp.scl.projetomoviesmanager.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.data.model.MovieWithGenre

@Dao
interface MovieDao {

    /** Retorna o id gerado ou -1 se o título já existir. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: Movie): Long

    @Update
    suspend fun update(movie: Movie)

    @Delete
    suspend fun delete(movie: Movie)

    @Query("SELECT * FROM movie_table WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): Movie?

    @Query("SELECT * FROM movie_table WHERE title = :title COLLATE NOCASE LIMIT 1")
    suspend fun getMovieByTitle(title: String): Movie?

    @Query(
        "SELECT m.*, g.name AS genreName FROM movie_table AS m " +
                "INNER JOIN genre_table AS g ON m.genreId = g.genre_id " +
                "WHERE m.id = :movieId"
    )
    fun observeMovieWithGenre(movieId: Int): LiveData<MovieWithGenre?>

    @Query(
        "SELECT m.*, g.name AS genreName FROM movie_table AS m " +
                "INNER JOIN genre_table AS g ON m.genreId = g.genre_id " +
                "ORDER BY m.title COLLATE NOCASE ASC"
    )
    fun getAllMoviesSortedByName(): LiveData<List<MovieWithGenre>>

    // Filmes sem nota ficam no final da lista.
    @Query(
        "SELECT m.*, g.name AS genreName FROM movie_table AS m " +
                "INNER JOIN genre_table AS g ON m.genreId = g.genre_id " +
                "ORDER BY m.userRating IS NULL, m.userRating DESC, m.title COLLATE NOCASE ASC"
    )
    fun getAllMoviesSortedByRating(): LiveData<List<MovieWithGenre>>
}