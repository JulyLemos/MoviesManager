package br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.GenreRepository
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.MovieRepository
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
enum class SortOrder { BY_NAME, BY_RATING}
class MoviesViewModel(
    private val movieRepository: MovieRepository,
    private val genreRepository: GenreRepository) : ViewModel() {

    private val _sortOrder = MutableLiveData(SortOrder.BY_NAME)
    val sortOrder: LiveData<SortOrder> = _sortOrder

    val allMovies: LiveData<List<Movie>> = _sortOrder.switchMap { order ->
        when (order) {
            SortOrder.BY_NAME ->movieRepository.allMoviesSortedByName
            SortOrder.BY_RATING -> movieRepository.allMoviesSortedByRating
        }
    }

    val allGenres = genreRepository.allGenres

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    suspend fun insertMovie(movie: Movie): Long? {
        val existingMovie = movieRepository.getMovieByTitle(movie.title)
        return if (existingMovie != null) {
            null
        } else {
            movieRepository.insert(movie)
        }
    }

    fun updateMovie(movie: Movie) = viewModelScope.launch {
        movieRepository.update(movie)
    }

    fun deleteMovie(movie: Movie) = viewModelScope.launch {
        movieRepository.delete(movie)
    }

    suspend fun getMovieById(id: Int): Movie? {
        return movieRepository.getMovieById(id)
    }

    fun insertGenre(name: String) = viewModelScope.launch {
        if (genreRepository.getGenreByName(name) == null) {
            genreRepository.insert(Genre(name = name))
        }
    }
}