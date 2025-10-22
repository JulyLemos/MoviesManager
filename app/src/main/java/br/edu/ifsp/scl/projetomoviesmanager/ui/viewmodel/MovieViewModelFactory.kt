package br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel

class MovieViewModelFactory(
    private val movieRepository: MovieRepository,
    private val genreRepository: GenreRepository): ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T{
        if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoviesViewModel(movieRepository, genreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}