package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.viewmodel.DairyViewModel

const val ROUTE_SIGNUP = "signup"
const val ROUTE_LOGIN = "login"
const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_FARMERS = "farmers"
const val ROUTE_MILK_COLLECTION = "milk_collection"
const val ROUTE_SETTINGS = "settings"

@Composable
fun AppNavigation(viewModel: DairyViewModel) {
    val navController = rememberNavController()
    val isOwnerRegistered by viewModel.isOwnerRegistered.collectAsState()

    // Control initial screen navigation when owner registration is determined
    LaunchedEffect(isOwnerRegistered) {
        val registered = isOwnerRegistered
        if (registered != null) {
            val startRoute = if (registered) ROUTE_LOGIN else ROUTE_SIGNUP
            navController.navigate(startRoute) {
                popUpTo(0) { inclusive = true } // Clear backstack so they can't go back
            }
        }
    }

    if (isOwnerRegistered == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Simple type-safe navigational container
        NavHost(
            navController = navController,
            startDestination = if (isOwnerRegistered == true) ROUTE_LOGIN else ROUTE_SIGNUP
        ) {
            composable(ROUTE_SIGNUP) {
                SignUpScreen(
                    viewModel = viewModel,
                    onSignUpSuccess = {
                        viewModel.checkOwnerRegistration()
                        navController.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_SIGNUP) { inclusive = true }
                        }
                    }
                )
            }

            composable(ROUTE_LOGIN) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate(ROUTE_DASHBOARD) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(ROUTE_DASHBOARD) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToMilkCollection = {
                        navController.navigate(ROUTE_MILK_COLLECTION)
                    },
                    onNavigateToFarmers = {
                        navController.navigate(ROUTE_FARMERS)
                    },
                    onNavigateToSettings = {
                        navController.navigate(ROUTE_SETTINGS)
                    },
                    onLogout = {
                        navController.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }

            composable(ROUTE_FARMERS) {
                FarmerManagementScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ROUTE_MILK_COLLECTION) {
                MilkCollectionScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
