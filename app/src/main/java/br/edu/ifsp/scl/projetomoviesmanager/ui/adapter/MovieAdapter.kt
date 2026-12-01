package br.edu.ifsp.scl.projetomoviesmanager.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.edu.ifsp.scl.projetomoviesmanager.R
import br.edu.ifsp.scl.projetomoviesmanager.data.model.MovieWithGenre
import br.edu.ifsp.scl.projetomoviesmanager.databinding.MovieItemLayoutBinding
import java.util.Locale

class MovieAdapter(
    private val onItemClicked: (MovieWithGenre) -> Unit,
    private val onDeleteClicked: (MovieWithGenre) -> Unit
) : ListAdapter<MovieWithGenre, MovieAdapter.MovieViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = MovieItemLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MovieViewHolder(private val binding: MovieItemLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MovieWithGenre) {
            val movie = item.movie
            val context = itemView.context

            binding.textTitle.text = movie.title
            binding.textSubtitle.text = context.getString(
                R.string.movie_subtitle, movie.releaseYear, item.genreName, movie.duration
            )
            binding.textStudio.text = movie.studio

            binding.textRating.text = movie.userRating
                ?.let { String.format(Locale.getDefault(), "%.1f/10", it) }
                ?: context.getString(R.string.rating_none)

            if (movie.isWatched) {
                binding.textWatchedStatus.setText(R.string.status_watched)
                binding.textWatchedStatus.setTextColor(context.getColor(android.R.color.holo_green_dark))
            } else {
                binding.textWatchedStatus.setText(R.string.status_pending)
                binding.textWatchedStatus.setTextColor(context.getColor(android.R.color.holo_red_dark))
            }

            binding.root.setOnClickListener { onItemClicked(item) }
            binding.buttonDeleteItem.setOnClickListener { onDeleteClicked(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<MovieWithGenre>() {
        override fun areItemsTheSame(a: MovieWithGenre, b: MovieWithGenre) = a.movie.id == b.movie.id
        override fun areContentsTheSame(a: MovieWithGenre, b: MovieWithGenre) = a == b
    }
}