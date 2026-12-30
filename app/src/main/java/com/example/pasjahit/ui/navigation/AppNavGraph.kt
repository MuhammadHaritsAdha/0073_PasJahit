package com.example.pasjahit.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pasjahit.ui.components.PasJahitBottomBar
import com.example.pasjahit.ui.screen.CatalogScreen
import com.example.pasjahit.ui.screen.CustomerScreen
import com.example.pasjahit.ui.screen.FittingScreen
import com.example.pasjahit.ui.screen.HomeScreen
import com.example.pasjahit.ui.screen.LoginScreen
import com.example.pasjahit.ui.screen.OrderScreen
import com.example.pasjahit.ui.screen.ProfileScreen
import com.example.pasjahit.ui.screen.RegisterScreen
import com.example.pasjahit.ui.screen.SavedFilesScreen
import com.example.pasjahit.ui.screen.UserScreen
import com.example.pasjahit.ui.viewmodel.AuthViewModel
import com.example.pasjahit.ui.viewmodel.CustomerViewModel
import com.example.pasjahit.ui.viewmodel.FittingViewModel
import com.example.pasjahit.ui.viewmodel.GarmentModelViewModel
import com.example.pasjahit.ui.viewmodel.HomeViewModel
import com.example.pasjahit.ui.viewmodel.LocalFileViewModel
import com.example.pasjahit.ui.viewmodel.OrderViewModel
import com.example.pasjahit.ui.viewmodel.UserViewModel

@Composable
fun AppNavGraph(viewModel: AuthViewModel) {
    val navController = rememberNavController()
    val accessToken by viewModel.accessToken.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDestination = if (!accessToken.isNullOrBlank()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    Scaffold(
        bottomBar = {
            PasJahitBottomBar(
                currentRoute = currentRoute,
                onNavigateToRoute = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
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
                val homeViewModel: HomeViewModel = viewModel()
                HomeScreen(
                    viewModel = viewModel,
                    homeViewModel = homeViewModel,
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
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route)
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
                    onNavigateToOrders = {
                        navController.navigate(Screen.Order.route)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
