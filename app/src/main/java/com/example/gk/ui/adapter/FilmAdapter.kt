package com.example.gk.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gk.data.model.Film
import com.example.gk.databinding.ItemFilmBinding

class FilmAdapter(
    private val onEdit: (Film) -> Unit,
    private val onDelete: (String) -> Unit
) : ListAdapter<Film, FilmAdapter.FilmViewHolder>(FilmDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        val binding = ItemFilmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FilmViewHolder(binding, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FilmViewHolder(
        private val binding: ItemFilmBinding,
        private val onEdit: (Film) -> Unit,
        private val onDelete: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(film: Film) {
            binding.tvFilmTitle.text = film.title
            binding.tvFilmDescription.text = film.description

            binding.btnEditFilm.setOnClickListener {
                onEdit(film)
            }

            binding.btnDeleteFilm.setOnClickListener {
                onDelete(film.id)
            }
        }
    }

    class FilmDiffCallback : DiffUtil.ItemCallback<Film>() {
        override fun areItemsTheSame(oldItem: Film, newItem: Film): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Film, newItem: Film): Boolean {
            return oldItem == newItem
        }
    }
}



