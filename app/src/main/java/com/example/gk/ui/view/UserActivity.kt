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
import com.example.gk.databinding.ActivityUserBinding
import com.example.gk.ui.adapter.UserAdapter
import com.example.gk.ui.viewmodel.UserViewModel

class UserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserBinding
    private lateinit var viewModel: UserViewModel
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.getAllUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter { userId, newRole ->
            viewModel.updateUserRole(userId, newRole)
        }
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = userAdapter
    }

    private fun setupListeners() {
        binding.btnAddUser.setOnClickListener {
            showAddUserDialog()
        }
    }

    private fun showAddUserDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Thêm Người dùng")

        val view = layoutInflater.inflate(R.layout.dialog_add_user, null)
        val etName = view.findViewById<EditText>(R.id.etUserName)
        val etEmail = view.findViewById<EditText>(R.id.etUserEmail)
        val etPassword = view.findViewById<EditText>(R.id.etUserPassword)

        builder.setView(view)
        builder.setPositiveButton("Thêm") { _, _ ->
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.register(email, password, name)
                Toast.makeText(this, "Thêm người dùng thành công", Toast.LENGTH_SHORT).show()
                viewModel.getAllUsers()
            } else {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) {
            binding.pbUser.visibility = if (it) ProgressBar.VISIBLE else ProgressBar.GONE
        }

        viewModel.users.observe(this) { users ->
            if (users.isEmpty()) {
                binding.tvEmptyUser.visibility = TextView.VISIBLE
                binding.rvUsers.visibility = View.GONE
            } else {
                binding.tvEmptyUser.visibility = TextView.GONE
                binding.rvUsers.visibility = View.VISIBLE
                userAdapter.submitList(users)
            }
        }

        viewModel.success.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            viewModel.getAllUsers()
        }

        viewModel.error.observe(this) {
            Toast.makeText(this, "Lỗi: $it", Toast.LENGTH_LONG).show()
        }
    }
}