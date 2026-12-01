package br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.edu.ifsp.scl.projetomoviesmanager.data.db.MovieManagerDatabase
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.GenreRepository
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.MovieRepository

class MovieViewModelFactory(
    private val movieRepository: MovieRepository,
    private val genreRepository: GenreRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
            return MoviesViewModel(movieRepository, genreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

    companion object {
        fun from(context: Context): MovieViewModelFactory {
            val db = MovieManagerDatabase.getDatabase(context)
            return MovieViewModelFactory(
                MovieRepository(db.movieDao()),
                GenreRepository(db.genreDao())
            )
        }
    }
}