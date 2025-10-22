package br.edu.ifsp.scl.projetomoviesmanager.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie
import br.edu.ifsp.scl.projetomoviesmanager.databinding.MovieItemLayoutBinding

class MovieAdapter(
    private val onItemClicked: (Movie) -> Unit,
    private val genres: List<Pair<Int, String>>
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private var movies: List<Movie> = emptyList()

    fun submitList(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = MovieItemLayoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.bind(movie, onItemClicked)
    }

    override fun getItemCount(): Int = movies.size

    inner class MovieViewHolder(private val binding: MovieItemLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie, onItemClicked: (Movie) -> Unit) {
            binding.apply {

                textTitle.text = movie.title
                textSubtitle.text = "${movie.releaseYear} (${movie.studio})"

                textRating.text = movie.userRating?.let {
                    String.format("%.1f/10", it)
                } ?: "N/A"

                if (movie.isWatched) {
                    textWatchedStatus.text = "ASSISTIDO"
                    textWatchedStatus.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                } else {
                    textWatchedStatus.text = "PENDENTE"
                    textWatchedStatus.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                }

                movieItemContainer.setOnClickListener {
                    onItemClicked(movie)
                }
            }
        }
    }
}