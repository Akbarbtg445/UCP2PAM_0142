package com.example.ucppam2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucppam2.data.local.TokenManager
import com.example.ucppam2.data.remote.RetrofitClient
import com.example.ucppam2.data.repository.TernakRepository
import com.example.ucppam2.ui.navigation.AppNavigation
import com.example.ucppam2.ui.theme.UCPPAM2Theme
import com.example.ucppam2.ui.viewmodel.AuthViewModel
import com.example.ucppam2.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.createApiService(tokenManager)
        val repository = TernakRepository(apiService, tokenManager)

        setContent {
            UCPPAM2Theme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.provideFactory(repository)
                )
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModel.provideFactory(repository)
                )

                AppNavigation(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}