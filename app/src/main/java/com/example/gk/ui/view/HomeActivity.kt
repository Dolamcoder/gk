package com.example.gk.ui.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.gk.databinding.ActivityHomeBinding
import com.example.gk.ui.view.LoginActivity
import com.example.gk.ui.view.UserActivity
import com.example.gk.ui.viewmodel.UserViewModel

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var viewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        setupListeners()
        observeViewModel()

        viewModel.loadCurrentUser()
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnGoToFilm.setOnClickListener {
            startActivity(Intent(this, FilmActivity::class.java))
        }

        binding.btnGoToUsers.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.currentUser.observe(this) { user ->
            if (user != null) {
                binding.tvUserInfo.text = "Xin chào ${user.name}\nEmail: ${user.email}\nQuyền: ${user.role}"
            }
        }

//        viewModel.isLoggedIn.observe(this) {
//            if (!it) {
//                startActivity(Intent(this, LoginActivity::class.java))
//                finish()
//            }
//        }

        viewModel.error.observe(this) {
            Toast.makeText(this, "Lỗi: $it", Toast.LENGTH_LONG).show()
        }
    }
}