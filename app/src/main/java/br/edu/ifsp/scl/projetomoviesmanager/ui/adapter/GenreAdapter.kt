package br.edu.ifsp.scl.projetomoviesmanager.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.databinding.GenreItemLayoutBinding

class GenreAdapter(
    private val onDeleteClicked: (Genre) -> Unit
) : ListAdapter<Genre, GenreAdapter.GenreViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val binding = GenreItemLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GenreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GenreViewHolder(private val binding: GenreItemLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(genre: Genre) {
            binding.textGenreName.text = genre.name
            binding.buttonDeleteGenre.setOnClickListener { onDeleteClicked(genre) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Genre>() {
        override fun areItemsTheSame(a: Genre, b: Genre) = a.id == b.id
        override fun areContentsTheSame(a: Genre, b: Genre) = a == b
    }
}