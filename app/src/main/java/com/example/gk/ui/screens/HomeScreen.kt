package com.example.gk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gk.ui.viewmodel.UserViewModel

@Composable
fun HomeScreen(
    onNavigateToFilm: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    val currentUser by viewModel.currentUser.observeAsState(null)
    val isLoggedIn by viewModel.isLoggedIn.observeAsState(false)

    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
    }

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            onNavigateToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Trang Chính",
                fontSize = 24.sp,
                style = MaterialTheme.typography.headlineLarge
            )

            Button(onClick = {
                viewModel.logout()
                onNavigateToLogin()
            }) {
                Text("Đăng Xuất")
            }
        }

        // User Info Card
        if (currentUser != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            ) {
                Text(
                    text = "Xin chào ${currentUser?.name}\nEmail: ${currentUser?.email}\nQuyền: ${currentUser?.role}",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 16.sp
                )
            }
        }

        // Navigation Buttons
        Button(
            onClick = { onNavigateToFilm() },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(bottom = 16.dp)
        ) {
            Text("Quản lý Phim", fontSize = 18.sp)
        }

        Button(
            onClick = { onNavigateToUsers() },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("Quản lý Người dùng", fontSize = 18.sp)
        }
    }
}

