package br.edu.ifsp.scl.projetomoviesmanager.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentGenresBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.adapter.GenreAdapter
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.showAddGenreDialog
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.showConfirmDeleteDialog
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MovieViewModelFactory
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import kotlinx.coroutines.launch

/** Cadastro e remoção de gêneros. */
class GenresFragment : Fragment() {

    private var _binding: FragmentGenresBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels {
        MovieViewModelFactory.from(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGenresBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = GenreAdapter { genre ->
            showConfirmDeleteDialog(getString(R.string.dialog_delete_genre_message, genre.name)) {
                viewLifecycleOwner.lifecycleScope.launch {
                    val removed = moviesViewModel.deleteGenre(genre)
                    if (_binding == null) return@launch
                    Toast.makeText(
                        requireContext(),
                        if (removed) getString(R.string.msg_genre_deleted, genre.name)
                        else getString(R.string.msg_genre_in_use, genre.name),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        binding.recyclerViewGenres.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewGenres.adapter = adapter

        moviesViewModel.allGenres.observe(viewLifecycleOwner) { adapter.submitList(it) }

        binding.fabAddGenre.setOnClickListener {
            showAddGenreDialog { name ->
                viewLifecycleOwner.lifecycleScope.launch {
                    if (!moviesViewModel.insertGenre(name) && _binding != null) {
                        Toast.makeText(requireContext(), R.string.msg_genre_invalid_or_duplicate, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}