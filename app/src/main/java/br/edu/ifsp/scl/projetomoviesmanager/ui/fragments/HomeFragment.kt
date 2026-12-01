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
import androidx.recyclerview.widget.LinearLayoutManager
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentHomeBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.adapter.MovieAdapter
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.NavArgs
import br.edu.ifsp.scl.projetomoviesmanager.ui.util.showConfirmDeleteDialog
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MovieViewModelFactory
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.SortOrder

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels {
        MovieViewModelFactory.from(requireContext())
    }

    private lateinit var movieAdapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter(
            onItemClicked = { item ->
                findNavController().navigate(
                    R.id.movieDetailFragment,
                    bundleOf(NavArgs.MOVIE_ID to item.movie.id)
                )
            },
            onDeleteClicked = { item ->
                showConfirmDeleteDialog(
                    getString(R.string.dialog_delete_movie_message, item.movie.title)
                ) {
                    moviesViewModel.deleteMovie(item.movie)
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.msg_movie_deleted, item.movie.title),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
        binding.recyclerViewMovies.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewMovies.adapter = movieAdapter
    }

    private fun setupListeners() {
        binding.fabAddMovie.setOnClickListener {
            findNavController().navigate(R.id.addMovieFragment)
        }
        binding.buttonManageGenres.setOnClickListener {
            findNavController().navigate(R.id.genresFragment)
        }
        binding.toggleSort.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            moviesViewModel.setSortOrder(
                if (checkedId == R.id.btn_sort_rating) SortOrder.BY_RATING else SortOrder.BY_NAME
            )
        }
    }

    private fun observeViewModel() {
        moviesViewModel.allMovies.observe(viewLifecycleOwner) { movies ->
            movieAdapter.submitList(movies)
            binding.textEmpty.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
        }
        moviesViewModel.sortOrder.observe(viewLifecycleOwner) { order ->
            binding.toggleSort.check(
                if (order == SortOrder.BY_RATING) R.id.btn_sort_rating else R.id.btn_sort_name
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}