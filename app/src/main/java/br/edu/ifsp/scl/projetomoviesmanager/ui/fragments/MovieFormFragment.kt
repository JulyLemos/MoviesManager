package br.edu.ifsp.scl.projetomoviesmanager.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentMovieFormBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.NavArgs
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.showAddGenreDialog
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MovieViewModelFactory
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Formulário usado tanto para cadastrar (movieId == 0) quanto para editar um filme.
 * Na edição, o nome (título) não pode ser alterado.
 */
class MovieFormFragment : Fragment() {

    private var _binding: FragmentMovieFormBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels {
        MovieViewModelFactory.from(requireContext())
    }

    private val movieId: Int by lazy { arguments?.getInt(NavArgs.MOVIE_ID, 0) ?: 0 }
    private val isEditing get() = movieId != 0

    private var currentMovie: Movie? = null
    private var genres: List<Genre> = emptyList()
    private var pendingGenreName: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.switchWatched.setOnCheckedChangeListener { _, watched -> updateRatingState(watched) }
        updateRatingState(binding.switchWatched.isChecked)

        binding.buttonNewGenre.setOnClickListener {
            showAddGenreDialog { name -> addGenre(name) }
        }
        binding.buttonSave.setOnClickListener { save() }

        if (isEditing) {
            binding.layoutTitle.isEnabled = false
            binding.buttonSave.setText(R.string.action_save_changes)
            loadMovie(fillFields = savedInstanceState == null)
        } else {
            observeGenres()
        }
    }

    /** A nota só pode ser informada depois de assistir o filme. */
    private fun updateRatingState(watched: Boolean) {
        binding.layoutRating.isEnabled = watched
        if (!watched) binding.editRating.setText("")
    }

    private fun loadMovie(fillFields: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            val movie = moviesViewModel.getMovieById(movieId)
            if (_binding == null) return@launch
            if (movie == null) {
                Toast.makeText(requireContext(), R.string.msg_movie_not_found, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
                return@launch
            }
            currentMovie = movie
            if (fillFields) {
                binding.editTitle.setText(movie.title)
                binding.editReleaseYear.setText(movie.releaseYear.toString())
                binding.editStudio.setText(movie.studio)
                binding.editDuration.setText(movie.duration.toString())
                binding.switchWatched.isChecked = movie.isWatched
                binding.editRating.setText(movie.userRating?.toString().orEmpty())
            } else {
                binding.editTitle.setText(movie.title)
            }
            observeGenres()
        }
    }

    private fun observeGenres() {
        moviesViewModel.allGenres.observe(viewLifecycleOwner) { list ->
            val selectedId = genres.getOrNull(binding.spinnerGenre.selectedItemPosition)?.id
                ?: currentMovie?.genreId
            genres = list
            binding.spinnerGenre.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                list.map { it.name }
            )
            val index = pendingGenreName
                ?.let { name -> list.indexOfFirst { it.name.equals(name, ignoreCase = true) } }
                ?.takeIf { it >= 0 }
                ?: list.indexOfFirst { it.id == selectedId }
            if (index >= 0) binding.spinnerGenre.setSelection(index)
            pendingGenreName = null
        }
    }

    private fun addGenre(name: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (moviesViewModel.insertGenre(name)) {
                pendingGenreName = name
            } else {
                Toast.makeText(requireContext(), R.string.msg_genre_invalid_or_duplicate, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun clearErrors() {
        binding.layoutTitle.error = null
        binding.layoutYear.error = null
        binding.layoutStudio.error = null
        binding.layoutDuration.error = null
        binding.layoutRating.error = null
    }

    private fun save() {
        clearErrors()
        val required = getString(R.string.error_required)

        val title = binding.editTitle.text?.toString().orEmpty().trim()
        val studio = binding.editStudio.text?.toString().orEmpty().trim()
        val year = binding.editReleaseYear.text?.toString().orEmpty().trim().toIntOrNull()
        val duration = binding.editDuration.text?.toString().orEmpty().trim().toIntOrNull()
        val isWatched = binding.switchWatched.isChecked
        val ratingText = binding.editRating.text?.toString().orEmpty().trim().replace(',', '.')
        val rating = if (isWatched && ratingText.isNotEmpty()) ratingText.toFloatOrNull() else null
        val genre = genres.getOrNull(binding.spinnerGenre.selectedItemPosition)

        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 5
        var valid = true

        if (!isEditing && title.isEmpty()) { binding.layoutTitle.error = required; valid = false }
        if (year == null || year !in MIN_YEAR..maxYear) {
            binding.layoutYear.error = getString(R.string.error_year, MIN_YEAR, maxYear); valid = false
        }
        if (studio.isEmpty()) { binding.layoutStudio.error = required; valid = false }
        if (duration == null || duration <= 0) {
            binding.layoutDuration.error = getString(R.string.error_duration); valid = false
        }
        if (isWatched && ratingText.isNotEmpty() && (rating == null || rating !in 0f..10f)) {
            binding.layoutRating.error = getString(R.string.error_rating); valid = false
        }
        if (genre == null) {
            Toast.makeText(requireContext(), R.string.error_genre, Toast.LENGTH_SHORT).show(); valid = false
        }
        if (!valid || year == null || duration == null || genre == null) return

        if (isEditing) {
            val old = currentMovie ?: return
            val updated = old.copy(
                releaseYear = year, studio = studio, duration = duration,
                isWatched = isWatched, userRating = rating, genreId = genre.id
            )
            moviesViewModel.updateMovie(updated)
            Toast.makeText(requireContext(), getString(R.string.msg_movie_updated, updated.title), Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        } else {
            val movie = Movie(
                title = title, releaseYear = year, duration = duration, studio = studio,
                isWatched = isWatched, userRating = rating, genreId = genre.id
            )
            viewLifecycleOwner.lifecycleScope.launch {
                val inserted = moviesViewModel.insertMovie(movie)
                if (_binding == null) return@launch
                if (inserted) {
                    Toast.makeText(requireContext(), getString(R.string.msg_movie_saved, title), Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } else {
                    binding.layoutTitle.error = getString(R.string.error_duplicate_title)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val MIN_YEAR = 1888
    }
}