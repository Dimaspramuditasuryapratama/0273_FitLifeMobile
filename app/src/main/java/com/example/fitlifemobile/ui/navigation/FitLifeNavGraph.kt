package com.example.fitlifemobile.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fitlifemobile.ui.calculator.CalculatorScreen
import com.example.fitlifemobile.ui.calculator.CalculatorViewModel
import com.example.fitlifemobile.ui.food.FoodScreen
import com.example.fitlifemobile.ui.food.FoodViewModel
import com.example.fitlifemobile.ui.home.DashboardViewModel
import com.example.fitlifemobile.ui.home.HomeScreen
import com.example.fitlifemobile.ui.progress.ProgressScreen
import com.example.fitlifemobile.ui.progress.ProgressViewModel
import com.example.fitlifemobile.ui.settings.SettingsScreen
import com.example.fitlifemobile.ui.settings.SettingsViewModel

sealed class FitLifeRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Home : FitLifeRoute("home", "Beranda", Icons.Default.Home)
    data object Food : FitLifeRoute("food", "Makanan", Icons.Default.Restaurant)
    data object Progress : FitLifeRoute("progress", "Progres", Icons.Default.ShowChart)
    data object Calculator : FitLifeRoute("calculator", "Kalkulator", Icons.Default.Calculate)
    data object Settings : FitLifeRoute("settings", "Pengaturan", Icons.Default.Settings)
}

@Composable
fun FitLifeNavGraph(
    dashboardViewModel: DashboardViewModel,
    foodViewModel: FoodViewModel,
    progressViewModel: ProgressViewModel,
    calculatorViewModel: CalculatorViewModel,
    settingsViewModel: SettingsViewModel,
    onLoggedOut: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        FitLifeRoute.Home,
        FitLifeRoute.Food,
        FitLifeRoute.Progress,
        FitLifeRoute.Calculator,
        FitLifeRoute.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FitLifeRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(FitLifeRoute.Home.route) {
                HomeScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToFood = { navController.navigate(FitLifeRoute.Food.route) },
                    onNavigateToCalculator = { navController.navigate(FitLifeRoute.Calculator.route) }
                )
            }
            composable(FitLifeRoute.Food.route) {
                FoodScreen(viewModel = foodViewModel)
            }
            composable(FitLifeRoute.Progress.route) {
                ProgressScreen(viewModel = progressViewModel)
            }
            composable(FitLifeRoute.Calculator.route) {
                CalculatorScreen(viewModel = calculatorViewModel)
            }
            composable(FitLifeRoute.Settings.route) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onLoggedOut = onLoggedOut
                )
            }
        }
    }
}