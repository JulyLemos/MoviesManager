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
import androidx.navigation.fragment.navArgs
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentAddMovieBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import kotlinx.coroutines.launch

class EditMovieFragment : Fragment() {

    private var _binding: FragmentAddMovieBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels()

    private val movieId: Int by lazy { arguments?.getInt("movieId") ?: -1 }
    private var currentMovie: Movie? = null
    private var genreIdList: List<Int> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddMovieBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonDelete.visibility = View.VISIBLE

        binding.editTitle.isEnabled = false

        setupListeners()
        loadMovieData()
        observeGenres()
    }

    private fun loadMovieData() {
        lifecycleScope.launch {
            currentMovie = moviesViewModel.getMovieById(movieId)

            currentMovie?.let { movie ->
                binding.editTitle.setText(movie.title)
                binding.editReleaseYear.setText(movie.releaseYear.toString())
                binding.editStudio.setText(movie.studio)
                binding.editDuration.setText(movie.duration.toString())
                binding.editRating.setText(movie.userRating?.toString() ?: "")
                binding.switchWatched.isChecked = movie.isWatched
            } ?: run {
                Toast.makeText(context, "Filme não encontrado.", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun observeGenres() {
        moviesViewModel.allGenres.observe(viewLifecycleOwner) { genres ->
            val genreNames = genres.map { it.name }
            genreIdList = genres.map { it.id }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                genreNames
            )
            binding.spinnerGenre.adapter = adapter

            currentMovie?.let { movie ->
                val genreIndex = genreIdList.indexOf(movie.genreId)
                if (genreIndex != -1) {
                    binding.spinnerGenre.setSelection(genreIndex)
                }
            }
        }
    }

    private fun setupListeners() {
        binding.buttonSave.setOnClickListener { updateMovie() }
        binding.buttonDelete.setOnClickListener { deleteMovie() }
    }

    private fun updateMovie() {
        val oldMovie = currentMovie ?: return

        val yearText = binding.editReleaseYear.text.toString().trim()
        val studio = binding.editStudio.text.toString().trim()
        val durationText = binding.editDuration.text.toString().trim()
        val ratingText = binding.editRating.text.toString().trim()
        val isWatched = binding.switchWatched.isChecked
        val selectedGenrePosition = binding.spinnerGenre.selectedItemPosition

        if (yearText.isEmpty() || studio.isEmpty() || durationText.isEmpty() || selectedGenrePosition == -1) {
            Toast.makeText(context, "Por favor, preencha todos os campos obrigatórios.", Toast.LENGTH_SHORT).show()
            return
        }

        val releaseYear = yearText.toIntOrNull()
        val duration = durationText.toIntOrNull()
        val rating = ratingText.toFloatOrNull()
        val genreId = genreIdList.getOrNull(selectedGenrePosition) ?: return

        if (releaseYear == null || duration == null || rating != null && (rating < 0 || rating > 10)) {
            Toast.makeText(context, "Verifique o formato dos campos numéricos e a nota (0-10).", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedMovie = oldMovie.copy(
            releaseYear = releaseYear,
            studio = studio,
            duration = duration,
            isWatched = isWatched,
            userRating = rating,
            genreId = genreId
        )

        moviesViewModel.updateMovie(updatedMovie)
        Toast.makeText(context, "Filme '${updatedMovie.title}' atualizado.", Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }

    private fun deleteMovie() {
        currentMovie?.let { movie ->
            moviesViewModel.deleteMovie(movie)
            Toast.makeText(context, "Filme '${movie.title}' deletado.", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}