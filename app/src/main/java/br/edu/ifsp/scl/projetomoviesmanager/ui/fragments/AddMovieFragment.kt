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
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentAddMovieBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import kotlinx.coroutines.launch

class AddMovieFragment : Fragment() {

    private var _binding: FragmentAddMovieBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels()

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

        binding.buttonDelete.visibility = View.GONE

        observeGenres()
        binding.buttonSave.setOnClickListener { saveMovie() }
    }

    private fun observeGenres() {
        moviesViewModel.allGenres.observe(viewLifecycleOwner) { genres ->
            val genreNames = genres.map { it.name }
            genreIdList = genres.map { it.id }

            // Cria o Adapter para o Spinner
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                genreNames
            )
            binding.spinnerGenre.adapter = adapter
        }
    }

    private fun saveMovie() {
        val title = binding.editTitle.text.toString().trim()
        val yearText = binding.editReleaseYear.text.toString().trim()
        val studio = binding.editStudio.text.toString().trim()
        val durationText = binding.editDuration.text.toString().trim()
        val ratingText = binding.editRating.text.toString().trim()
        val isWatched = binding.switchWatched.isChecked
        val selectedGenrePosition = binding.spinnerGenre.selectedItemPosition

        if (title.isEmpty() || yearText.isEmpty() || studio.isEmpty() || durationText.isEmpty() || selectedGenrePosition == -1) {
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

        val newMovie = Movie(
            title = title,
            releaseYear = releaseYear,
            studio = studio,
            duration = duration,
            isWatched = isWatched,
            userRating = rating,
            genreId = genreId
        )

        lifecycleScope.launch {
            val result = moviesViewModel.insertMovie(newMovie)

            if (result != null) {
                Toast.makeText(context, "Filme '$title' salvo com sucesso!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack() // Volta para a tela Home
            } else {
                Toast.makeText(context, "ERRO: Já existe um filme com este título.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}