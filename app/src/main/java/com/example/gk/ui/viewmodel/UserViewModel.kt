package com.example.gk.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gk.data.model.User
import com.example.gk.data.repository.UserRepository
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    private val _navigateTo = MutableLiveData<String>()
    val navigateTo: LiveData<String> = _navigateTo

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _success = MutableLiveData<String>()
    val success: LiveData<String> = _success
    fun getAllUsers() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getAllUsers()

            result.onSuccess {
                _users.value = it
                _isLoading.value = false
            }

            result.onFailure {
                _error.value = it.message
                _isLoading.value = false
            }
        }
    }
    fun updateUserRole(userId: String, role: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.updateUserRole(userId, role)

            result.onSuccess {
                _success.value = "Cập nhật role thành công"
                getAllUsers() // reload
            }

            result.onFailure {
                _error.value = it.message
                _isLoading.value = false
            }
        }
    }

    fun register(email: String, password: String, name: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.register(email, password, name)

            result.onSuccess {
                _success.value = "Đăng ký thành công"
                _isLoading.value = true
            }

            result.onFailure {
                _error.value = it.message
                _isLoading.value = false
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val result = repository.login(email, password)

            result.onSuccess {
                _success.value = "Đăng nhập thành công"
                val userResult = repository.getCurrentUser()
                userResult.onSuccess { user ->
                    if (user != null) {
                        when (user.role) {
                            "admin" -> _navigateTo.value = "admin"
                            "user" -> _navigateTo.value = "user"
                            else -> _error.value = "Không xác định quyền"
                        }
                    } else {
                        _error.value = "Không lấy được thông tin user"
                    }
                }
                    _isLoading.value = false
            }
            result.onFailure {
                _error.value = "Sai mật khẩu hoặc email không tồn tại"
                _isLoading.value = false
            }
        }
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            val result = repository.getCurrentUser()
            result.onSuccess {
                _currentUser.value = it
            }
            result.onFailure {
                _error.value = it.message
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
    }

    fun isAdmin(): Boolean {
        return _currentUser.value?.role == "admin"
    }
}
