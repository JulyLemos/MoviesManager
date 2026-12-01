package br.edu.ifsp.scl.projetomoviesmanager.data.repository

import br.edu.ifsp.scl.projetomoviesmanager.data.db.GenreDao
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre

class GenreRepository(private val dao: GenreDao) {

    val allGenres = dao.getAllGenres()

    suspend fun insert(genre: Genre): Long = dao.insert(genre)

    suspend fun delete(genre: Genre) = dao.delete(genre)

    suspend fun getGenreByName(name: String) = dao.getGenreByName(name)

    suspend fun countMoviesWithGenre(genreId: Int) = dao.countMoviesWithGenre(genreId)
}