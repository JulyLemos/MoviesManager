package br.edu.ifsp.scl.projetomoviesmanager.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.data.model.MovieWithGenre
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentMovieDetailBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.NavArgs
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.showConfirmDeleteDialog
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MovieViewModelFactory
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import java.util.Locale

/** Tela somente leitura com todos os detalhes do filme. */
class MovieDetailFragment : Fragment() {

    private var _binding: FragmentMovieDetailBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels {
        MovieViewModelFactory.from(requireContext())
    }

    private val movieId: Int by lazy { arguments?.getInt(NavArgs.MOVIE_ID, 0) ?: 0 }
    private var current: MovieWithGenre? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        moviesViewModel.getMovieWithGenre(movieId).observe(viewLifecycleOwner) { item ->
            if (item != null) {
                current = item
                bind(item)
            }
        }

        binding.buttonEdit.setOnClickListener {
            findNavController().navigate(
                R.id.editMovieFragment,
                bundleOf(NavArgs.MOVIE_ID to movieId)
            )
        }

        binding.buttonDelete.setOnClickListener {
            val movie = current?.movie ?: return@setOnClickListener
            showConfirmDeleteDialog(getString(R.string.dialog_delete_movie_message, movie.title)) {
                moviesViewModel.deleteMovie(movie)
                Toast.makeText(
                    requireContext(),
                    getString(R.string.msg_movie_deleted, movie.title),
                    Toast.LENGTH_SHORT
                ).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun bind(item: MovieWithGenre) {
        val movie = item.movie
        binding.valueTitle.text = movie.title
        binding.valueYear.text = movie.releaseYear.toString()
        binding.valueGenre.text = item.genreName
        binding.valueStudio.text = movie.studio
        binding.valueDuration.text = getString(R.string.duration_minutes, movie.duration)
        binding.valueWatched.setText(
            if (movie.isWatched) R.string.status_watched_full else R.string.status_pending_full
        )
        binding.valueRating.text = movie.userRating
            ?.let { String.format(Locale.getDefault(), "%.1f/10", it) }
            ?: getString(R.string.rating_none)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}