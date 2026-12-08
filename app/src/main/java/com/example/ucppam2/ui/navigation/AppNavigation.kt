package com.example.ucppam2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucppam2.ui.screen.HewanDetailScreen
import com.example.ucppam2.ui.screen.HewanFormScreen
import com.example.ucppam2.ui.screen.HewanListScreen
import com.example.ucppam2.ui.screen.LoginScreen
import com.example.ucppam2.ui.viewmodel.AuthViewModel
import com.example.ucppam2.ui.viewmodel.HewanViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object HewanList : Screen("hewan_list")
    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan_detail/$hewanId"
    }
    data object HewanCreate : Screen("hewan_create")
    data object HewanEdit : Screen("hewan_edit/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan_edit/$hewanId"
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.isLoggedIn()) {
        Screen.HewanList.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.HewanList.route) {
            HewanListScreen(
                username = authViewModel.getUsername(),
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.HewanDetail.createRoute(id))
                },
                onNavigateToCreate = {
                    navController.navigate(Screen.HewanCreate.route)
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.HewanEdit.createRoute(id))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            HewanDetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.HewanEdit.createRoute(id))
                }
            )
        }

        composable(Screen.HewanCreate.route) {
            HewanFormScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HewanEdit.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            HewanFormScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}