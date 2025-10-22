package br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.GenreRepository
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.MovieRepository

class MovieViewModelFactory(
    private val movieRepository: MovieRepository,
    private val genreRepository: GenreRepository
): ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T{
        if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoviesViewModel(movieRepository, genreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}