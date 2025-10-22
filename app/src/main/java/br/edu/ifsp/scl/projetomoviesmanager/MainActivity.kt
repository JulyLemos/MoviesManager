package br.edu.ifsp.scl.projetomoviesmanager

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.edu.ifsp.scl.projetomoviesmanager.data.db.MovieManagerDatabase
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.GenreRepository
import br.edu.ifsp.scl.projetomoviesmanager.data.repository.MovieRepository
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MovieViewModelFactory
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val moviesViewModel: MoviesViewModel by viewModels {
        val database = MovieManagerDatabase.getDatabase(applicationContext)
        val movieRepo = MovieRepository(database.movieDao())
        val genreRepo = GenreRepository(database.genreDao())
        MovieViewModelFactory(movieRepo, genreRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        populateInitialGenres()
    }

    private fun populateInitialGenres() {
        lifecycleScope.launch {
            moviesViewModel.insertGenre("Aventura")
            moviesViewModel.insertGenre("Ação")
            moviesViewModel.insertGenre("Comédia")
        }
    }
}