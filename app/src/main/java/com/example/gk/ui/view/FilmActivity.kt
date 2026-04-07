package com.example.gk.ui.view

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gk.R
import com.example.gk.data.model.Film
import com.example.gk.databinding.ActivityFilmBinding
import com.example.gk.ui.adapter.FilmAdapter
import com.example.gk.ui.viewmodel.FilmViewModel

class FilmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFilmBinding
    private lateinit var viewModel: FilmViewModel
    private lateinit var filmAdapter: FilmAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFilmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[FilmViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.getAllFilms()
    }

    private fun setupRecyclerView() {
        filmAdapter = FilmAdapter(
            onEdit = { film -> editFilm(film) },
            onDelete = { filmId -> deleteFilm(filmId) }
        )
        binding.rvFilms.layoutManager = LinearLayoutManager(this)
        binding.rvFilms.adapter = filmAdapter
    }

    private fun setupListeners() {
        binding.btnAddFilm.setOnClickListener {
            showAddFilmDialog()
        }
    }

    private fun showAddFilmDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Thêm Phim")

        val view = layoutInflater.inflate(R.layout.dialog_add_film, null)
        val etTitle = view.findViewById<EditText>(R.id.etFilmTitle)
        val etDescription = view.findViewById<EditText>(R.id.etFilmDescription)

        builder.setView(view)
        builder.setPositiveButton("Thêm") { _, _ ->
            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isNotEmpty()) {
                val film = Film(
                    id = "",
                    title = title,
                    description = description
                )
                viewModel.addFilm(film)
            } else {
                Toast.makeText(this, "Vui lòng nhập tên phim", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun editFilm(film: Film) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Sửa Phim")

        val view = layoutInflater.inflate(R.layout.dialog_add_film, null)
        val etTitle = view.findViewById<EditText>(R.id.etFilmTitle)
        val etDescription = view.findViewById<EditText>(R.id.etFilmDescription)

        etTitle.setText(film.title)
        etDescription.setText(film.description)

        builder.setView(view)
        builder.setPositiveButton("Cập nhật") { _, _ ->
            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isNotEmpty()) {
                val updatedFilm = film.copy(
                    title = title,
                    description = description
                )
                viewModel.updateFilm(updatedFilm)
                viewModel.getAllFilms()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun deleteFilm(filmId: String) {
        AlertDialog.Builder(this)
            .setTitle("Xóa Phim")
            .setMessage("Bạn chắc chắn muốn xóa phim này?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteFilm(filmId)
                viewModel.getAllFilms()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) {
            binding.pbFilm.visibility = if (it) ProgressBar.VISIBLE else ProgressBar.GONE
        }

        viewModel.films.observe(this) { films ->
            if (films.isEmpty()) {
                binding.tvEmptyFilm.visibility = TextView.VISIBLE
                binding.rvFilms.visibility = View.GONE
            } else {
                binding.tvEmptyFilm.visibility = TextView.GONE
                binding.rvFilms.visibility = View.VISIBLE
                filmAdapter.submitList(films)
            }
        }

        viewModel.successMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            viewModel.getAllFilms()
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "Lỗi: $it", Toast.LENGTH_LONG).show()
        }
    }
}