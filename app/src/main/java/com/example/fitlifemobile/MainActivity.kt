package com.example.fitlifemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitlifemobile.data.local.ThemeManager
import com.example.fitlifemobile.data.local.TokenManager
import com.example.fitlifemobile.data.remote.RetrofitClient
import com.example.fitlifemobile.data.repository.AuthRepository
import com.example.fitlifemobile.data.repository.FoodRepository
import com.example.fitlifemobile.data.repository.ProfileRepository
import com.example.fitlifemobile.data.repository.WeightRepository
import com.example.fitlifemobile.ui.auth.AuthViewModel
import com.example.fitlifemobile.ui.auth.AuthViewModelFactory
import com.example.fitlifemobile.ui.auth.LoginScreen
import com.example.fitlifemobile.ui.auth.RegisterScreen
import com.example.fitlifemobile.ui.calculator.CalculatorViewModel
import com.example.fitlifemobile.ui.food.FoodViewModel
import com.example.fitlifemobile.ui.food.FoodViewModelFactory
import com.example.fitlifemobile.ui.home.DashboardViewModel
import com.example.fitlifemobile.ui.home.DashboardViewModelFactory
import com.example.fitlifemobile.ui.navigation.FitLifeNavGraph
import com.example.fitlifemobile.ui.onboarding.OnboardingScreen
import com.example.fitlifemobile.ui.onboarding.ProfileViewModel
import com.example.fitlifemobile.ui.onboarding.ProfileViewModelFactory
import com.example.fitlifemobile.ui.progress.ProgressViewModel
import com.example.fitlifemobile.ui.progress.ProgressViewModelFactory
import com.example.fitlifemobile.ui.settings.SettingsViewModel
import com.example.fitlifemobile.ui.settings.SettingsViewModelFactory
import com.example.fitlifemobile.ui.theme.FitLifeMobileTheme

private enum class AppScreen {
    LOADING,
    LOGIN,
    REGISTER,
    ONBOARDING,
    MAIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val themeManager = ThemeManager(applicationContext)
        val apiService = RetrofitClient.create(tokenManager)

        val authRepository = AuthRepository(apiService, tokenManager)
        val profileRepository = ProfileRepository(apiService)
        val foodRepository = FoodRepository(apiService)
        val weightRepository = WeightRepository(apiService)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(themeManager, authRepository)
            )
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

            FitLifeMobileTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf(AppScreen.LOADING) }

                    val authViewModel: AuthViewModel = viewModel(
                        factory = AuthViewModelFactory(authRepository)
                    )
                    val profileViewModel: ProfileViewModel = viewModel(
                        factory = ProfileViewModelFactory(profileRepository)
                    )
                    val calculatorViewModel: CalculatorViewModel = viewModel()
                    val foodViewModel: FoodViewModel = viewModel(
                        factory = FoodViewModelFactory(foodRepository)
                    )
                    val progressViewModel: ProgressViewModel = viewModel(
                        factory = ProgressViewModelFactory(weightRepository)
                    )
                    val dashboardViewModel: DashboardViewModel = viewModel(
                        factory = DashboardViewModelFactory(
                            profileRepository,
                            foodRepository,
                            weightRepository
                        )
                    )

                    LaunchedEffect(Unit) {
                        currentScreen = if (tokenManager.getToken().isNullOrBlank()) {
                            AppScreen.LOGIN
                        } else {
                            AppScreen.MAIN
                        }
                    }

                    when (currentScreen) {
                        AppScreen.LOADING -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        AppScreen.LOGIN -> {
                            LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToRegister = { currentScreen = AppScreen.REGISTER },
                                onLoginSuccess = { currentScreen = AppScreen.MAIN }
                            )
                        }

                        AppScreen.REGISTER -> {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { currentScreen = AppScreen.LOGIN },
                                onRegisterSuccess = { currentScreen = AppScreen.ONBOARDING }
                            )
                        }

                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                viewModel = profileViewModel,
                                onProfileSaved = { currentScreen = AppScreen.MAIN }
                            )
                        }

                        AppScreen.MAIN -> {
                            FitLifeNavGraph(
                                dashboardViewModel = dashboardViewModel,
                                foodViewModel = foodViewModel,
                                progressViewModel = progressViewModel,
                                calculatorViewModel = calculatorViewModel,
                                settingsViewModel = settingsViewModel,
                                onLoggedOut = { currentScreen = AppScreen.LOGIN }
                            )
                        }
                    }
                }
            }
        }
    }
}