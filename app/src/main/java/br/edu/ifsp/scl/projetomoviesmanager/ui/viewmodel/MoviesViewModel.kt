package br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.data.model.MovieWithGenre
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.GenreRepository
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.MovieRepository
import kotlinx.coroutines.launch

enum class SortOrder { BY_NAME, BY_RATING }

class MoviesViewModel(
    private val movieRepository: MovieRepository,
    private val genreRepository: GenreRepository
) : ViewModel() {

    private val _sortOrder = MutableLiveData(SortOrder.BY_NAME)
    val sortOrder: LiveData<SortOrder> = _sortOrder

    val allMovies: LiveData<List<MovieWithGenre>> = _sortOrder.switchMap { order ->
        when (order) {
            SortOrder.BY_RATING -> movieRepository.allMoviesSortedByRating
            else -> movieRepository.allMoviesSortedByName
        }
    }

    val allGenres: LiveData<List<Genre>> = genreRepository.allGenres

    fun setSortOrder(order: SortOrder) {
        if (_sortOrder.value != order) _sortOrder.value = order
    }

    // ---------- Filmes ----------

    fun getMovieWithGenre(id: Int): LiveData<MovieWithGenre?> =
        movieRepository.observeMovieWithGenre(id)

    suspend fun getMovieById(id: Int): Movie? = movieRepository.getMovieById(id)

    /** @return true se inseriu; false se já existe um filme com esse título. */
    suspend fun insertMovie(movie: Movie): Boolean {
        if (movieRepository.getMovieByTitle(movie.title) != null) return false
        return movieRepository.insert(movie) != -1L
    }

    fun updateMovie(movie: Movie) = viewModelScope.launch {
        movieRepository.update(movie)
    }

    fun deleteMovie(movie: Movie) = viewModelScope.launch {
        movieRepository.delete(movie)
    }

    // ---------- Gêneros ----------

    /** @return true se inseriu; false se o nome é vazio ou já existe. */
    suspend fun insertGenre(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || genreRepository.getGenreByName(trimmed) != null) return false
        return genreRepository.insert(Genre(name = trimmed)) != -1L
    }

    /** @return false se existem filmes usando o gênero (a remoção é bloqueada). */
    suspend fun deleteGenre(genre: Genre): Boolean {
        if (genreRepository.countMoviesWithGenre(genre.id) > 0) return false
        genreRepository.delete(genre)
        return true
    }
}