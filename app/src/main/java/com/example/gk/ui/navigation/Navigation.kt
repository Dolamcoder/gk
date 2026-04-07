package com.example.gk.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gk.ui.screens.LoginScreen
import com.example.gk.ui.screens.RegisterScreen
import com.example.gk.ui.screens.HomeScreen
import com.example.gk.ui.screens.FilmScreen
import com.example.gk.ui.screens.UserManagementScreen
import com.example.gk.ui.viewmodel.UserViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val userViewModel: UserViewModel = viewModel()

    LaunchedEffect(Unit) {
        userViewModel.checkLoginStatus()
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToHome = { navController.navigate("home") { popUpTo("login") { inclusive = true } } },
                onNavigateToMain = { navController.navigate("main") { popUpTo("login") { inclusive = true } } },
                viewModel = userViewModel
            )
        }

        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate("home") { popUpTo("register") { inclusive = true } } },
                viewModel = userViewModel
            )
        }

        composable("home") {
            HomeScreen(
                onNavigateToFilm = { navController.navigate("films") },
                onNavigateToUsers = { navController.navigate("users") },
                onNavigateToLogin = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                viewModel = userViewModel
            )
        }

        composable("films") {
            FilmScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable("users") {
            UserManagementScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable("main") {
            // Main user screen - same as home for now
            HomeScreen(
                onNavigateToFilm = { navController.navigate("films") },
                onNavigateToUsers = { navController.navigate("users") },
                onNavigateToLogin = { navController.navigate("login") { popUpTo("main") { inclusive = true } } },
                viewModel = userViewModel
            )
        }
    }
}

