package com.example.gk.ui.view

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.gk.MainActivity
import com.example.gk.databinding.ActivityLoginBinding
import com.example.gk.ui.view.RegisterActivity
import com.example.gk.ui.viewmodel.UserViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val password = binding.etLoginPassword.text.toString().trim()
            viewModel.login(email, password)
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) {
            binding.pbLogin.visibility = if (it) ProgressBar.VISIBLE else ProgressBar.GONE
            binding.btnLogin.isEnabled = !it
        }

        viewModel.success.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.error.observe(this) {
            Toast.makeText(this, "Lỗi: $it", Toast.LENGTH_LONG).show()
        }
        viewModel.navigateTo.observe(this) { role ->
            when (role) {
                "admin" -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                }
                "user" -> {
                    startActivity(Intent(this, MainActivity::class.java))
                }
            }
        }

    }
}