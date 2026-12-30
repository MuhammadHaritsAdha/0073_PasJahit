package com.example.pasjahit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pasjahit.ui.screen.CatalogScreen
import com.example.pasjahit.ui.screen.CustomerScreen
import com.example.pasjahit.ui.screen.FittingScreen
import com.example.pasjahit.ui.screen.HomeScreen
import com.example.pasjahit.ui.screen.LoginScreen
import com.example.pasjahit.ui.screen.OrderScreen
import com.example.pasjahit.ui.screen.RegisterScreen
import com.example.pasjahit.ui.screen.SavedFilesScreen
import com.example.pasjahit.ui.screen.UserScreen
import com.example.pasjahit.ui.viewmodel.AuthViewModel
import com.example.pasjahit.ui.viewmodel.CustomerViewModel
import com.example.pasjahit.ui.viewmodel.FittingViewModel
import com.example.pasjahit.ui.viewmodel.GarmentModelViewModel
import com.example.pasjahit.ui.viewmodel.LocalFileViewModel
import com.example.pasjahit.ui.viewmodel.OrderViewModel
import com.example.pasjahit.ui.viewmodel.UserViewModel

@Composable
fun AppNavGraph(viewModel: AuthViewModel) {
    val navController = rememberNavController()
    val accessToken by viewModel.accessToken.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    val startDestination = if (!accessToken.isNullOrBlank()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToCustomers = {
                    navController.navigate(Screen.Customer.route)
                },
                onNavigateToCatalog = {
                    navController.navigate(Screen.Catalog.route)
                },
                onNavigateToOrders = {
                    navController.navigate(Screen.Order.route)
                },
                onNavigateToFittings = {
                    navController.navigate(Screen.Fitting.route)
                },
                onNavigateToUsers = {
                    navController.navigate(Screen.User.route)
                },
                onNavigateToFiles = {
                    navController.navigate(Screen.SavedFiles.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Customer.route) {
            val customerViewModel: CustomerViewModel = viewModel()
            CustomerScreen(
                viewModel = customerViewModel,
                userRole = role,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Catalog.route) {
            val garmentViewModel: GarmentModelViewModel = viewModel()
            CatalogScreen(
                viewModel = garmentViewModel,
                userRole = role,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Order.route) {
            val orderViewModel: OrderViewModel = viewModel()
            val localFileViewModel: LocalFileViewModel = viewModel()
            OrderScreen(
                viewModel = orderViewModel,
                localFileViewModel = localFileViewModel,
                userRole = role,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Fitting.route) {
            val fittingViewModel: FittingViewModel = viewModel()
            FittingScreen(
                viewModel = fittingViewModel,
                userRole = role,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.User.route) {
            val userViewModel: UserViewModel = viewModel()
            UserScreen(
                viewModel = userViewModel,
                currentUserEmail = userEmail,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.SavedFiles.route) {
            val localFileViewModel: LocalFileViewModel = viewModel()
            SavedFilesScreen(
                viewModel = localFileViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
