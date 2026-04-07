package com.example.gk.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gk.data.model.Film
import com.example.gk.data.repository.FilmRepository
import kotlinx.coroutines.launch

class FilmViewModel : ViewModel() {

    private val filmRepository = FilmRepository()

    private val _films = MutableLiveData<List<Film>>()
    val films: LiveData<List<Film>> = _films

    private val _filmDetail = MutableLiveData<Film?>()
    val filmDetail: LiveData<Film?> = _filmDetail

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage


    fun getAllFilms() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filmRepository.getAllFilms()
            result.onSuccess { list ->
                _films.value = list
                _isLoading.value = false
            }
            result.onFailure { exception ->
                _errorMessage.value = "Lỗi tải film: ${exception.message}"
                _isLoading.value = false
            }
        }
    }

    fun getFilmById(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filmRepository.getFilmById(id)
            result.onSuccess { film ->
                _filmDetail.value = film
                _isLoading.value = false
            }
            result.onFailure { exception ->
                _errorMessage.value = "Lỗi tải film: ${exception.message}"
                _isLoading.value = false
            }
        }
    }

    fun addFilm(film: Film) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filmRepository.addFilm(film)
            result.onSuccess { id ->
                _successMessage.value = "Thêm film thành công"
                // Không gọi getAllFilms() - chỉ cần load khi cần
                _isLoading.value = false
            }
            result.onFailure { exception ->
                _errorMessage.value = "Lỗi thêm film: ${exception.message}"
                _isLoading.value = false
            }
        }
    }

    fun updateFilm(film: Film) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filmRepository.updateFilm(film)
            result.onSuccess {
                _successMessage.value = "Cập nhật film thành công"
                _isLoading.value = false
            }
            result.onFailure { exception ->
                _errorMessage.value = "Lỗi cập nhật film: ${exception.message}"
                _isLoading.value = false
            }
        }
    }

    fun deleteFilm(filmId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filmRepository.deleteFilm(filmId)
            result.onSuccess {
                _successMessage.value = "Xóa film thành công"
                _isLoading.value = false
            }
            result.onFailure { exception ->
                _errorMessage.value = "Lỗi xóa film: ${exception.message}"
                _isLoading.value = false
            }
        }
    }
}
