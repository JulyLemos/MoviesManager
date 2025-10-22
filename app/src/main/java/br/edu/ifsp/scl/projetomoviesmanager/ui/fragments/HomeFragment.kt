package br.edu.ifsp.scl.projetomoviesmanager.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.databinding.FragmentHomeBinding
import br.edu.ifsp.scl.projetomoviesmanager.ui.adapter.MovieAdapter
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.MoviesViewModel
import br.edu.ifsp.scl.projetomoviesmanager.ui.viewmodel.SortOrder

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val moviesViewModel: MoviesViewModel by activityViewModels()

    private lateinit var movieAdapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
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
            onItemClicked = { movie ->
                val bundle = Bundle().apply {
                    putInt("movieId", movie.id)
                }
                findNavController().navigate(R.id.editMovieFragment, bundle)
            },
            genres = emptyList()
        )

        binding.recyclerViewMovies.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = movieAdapter
        }
    }

    private fun setupListeners() {
        binding.fabAddMovie.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addMovieFragment)
        }

        binding.btnSortName.setOnClickListener {
            moviesViewModel.setSortOrder(SortOrder.BY_NAME)
        }

        binding.btnSortRating.setOnClickListener {
            moviesViewModel.setSortOrder(SortOrder.BY_RATING)
        }
    }

    private fun observeViewModel() {
        moviesViewModel.allMovies.observe(viewLifecycleOwner) { movies ->
            movieAdapter.submitList(movies)
        }

        moviesViewModel.sortOrder.observe(viewLifecycleOwner) { order ->
            when (order) {
                SortOrder.BY_NAME -> {
                    binding.btnSortName.isEnabled = false
                    binding.btnSortRating.isEnabled = true
                }
                SortOrder.BY_RATING -> {
                    binding.btnSortName.isEnabled = true
                    binding.btnSortRating.isEnabled = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}