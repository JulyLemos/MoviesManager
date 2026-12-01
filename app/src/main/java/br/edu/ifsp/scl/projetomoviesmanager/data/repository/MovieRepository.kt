package br.edu.ifsp.scl.projetomoviesmanager.data.repository

import androidx.lifecycle.LiveData
import br.edu.ifsp.scl.projetomoviesmanager.data.db.MovieDao
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.data.model.MovieWithGenre

class MovieRepository(private val dao: MovieDao) {

    val allMoviesSortedByName = dao.getAllMoviesSortedByName()
    val allMoviesSortedByRating = dao.getAllMoviesSortedByRating()

    fun observeMovieWithGenre(id: Int): LiveData<MovieWithGenre?> = dao.observeMovieWithGenre(id)

    suspend fun insert(movie: Movie): Long = dao.insert(movie)

    suspend fun update(movie: Movie) = dao.update(movie)

    suspend fun delete(movie: Movie) = dao.delete(movie)

    suspend fun getMovieById(id: Int) = dao.getMovieById(id)

    suspend fun getMovieByTitle(title: String) = dao.getMovieByTitle(title)
}