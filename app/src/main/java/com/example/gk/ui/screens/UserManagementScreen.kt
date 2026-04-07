package com.example.gk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import com.example.gk.data.model.User
import com.example.gk.ui.viewmodel.UserViewModel

@Composable
fun UserManagementScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: UserViewModel = viewModel()
) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.observeAsState(false)
    val users by viewModel.users.observeAsState(emptyList())
    val success by viewModel.success.observeAsState("")
    val error by viewModel.error.observeAsState("")
    val showAddDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getAllUsers()
    }

    LaunchedEffect(success) {
        if (success.isNotEmpty()) {
            Toast.makeText(context, success, Toast.LENGTH_SHORT).show()
            viewModel.getAllUsers()
        }
    }

    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            Toast.makeText(context, "Lỗi: $error", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            
            Text(
                text = "Danh sách Người dùng",
                fontSize = 24.sp,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.weight(1f)
            )

            Button(onClick = { showAddDialog.value = true }) {
                Text("Thêm")
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (users.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Không có người dùng nào")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(users) { user ->
                    UserItem(user, viewModel)
                }
            }
        }
    }

    if (showAddDialog.value) {
        AddUserDialog(
            onDismiss = { showAddDialog.value = false },
            onAdd = { name, email, password ->
                viewModel.register(email, password, name)
                showAddDialog.value = false
            }
        )
    }
}

@Composable
fun UserItem(user: User, viewModel: UserViewModel) {
    var selectedRole by remember { mutableStateOf(user.role) }
    val showRoleDialog = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = user.name, fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)
            Text(text = user.email, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFF5F5F5)
                ) {
                    Text(
                        text = "Role: ${user.role}",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }

            Button(
                onClick = { showRoleDialog.value = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Cập nhật quyền")
            }
        }
    }

    if (showRoleDialog.value) {
        RoleSelectionDialog(
            currentRole = selectedRole,
            onDismiss = { showRoleDialog.value = false },
            onConfirm = { newRole ->
                if (newRole != user.role) {
                    viewModel.updateUserRole(user.id, newRole)
                }
                showRoleDialog.value = false
            }
        )
    }
}

@Composable
fun RoleSelectionDialog(
    currentRole: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(currentRole) }
    val roles = listOf("user", "admin")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn Quyền") },
        text = {
            Column {
                roles.forEach { role ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role }
                        )
                        Text(text = role, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedRole) }) {
                Text("Xác nhận")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm Người dùng") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên người dùng") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(name, email, password) }) {
                Text("Thêm")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

