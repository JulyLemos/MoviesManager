package br.edu.ifsp.scl.projetomoviesmanager.data.repository

import br.edu.ifsp.scl.projetomoviesmanager.data.db.MovieDao
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie

class MovieRepository(private val dao: MovieDao) {

    val allMoviesSortedByName = dao.getAllMoviesSortedByName()
    val allMoviesSortedByRating = dao.getAllMoviesSortedByRating()

    suspend fun insert(movie: Movie): Long {
        return dao.insert(movie)
    }

    suspend fun update(movie: Movie) {
        dao.update(movie)
    }

    suspend fun delete(movie: Movie) {
        dao.delete(movie)
    }

    suspend fun getMovieById(id: Int) = dao.getMovieById(id)
    suspend fun getMovieByTitle(title: String) = dao.getMovieByTitle(title)
}