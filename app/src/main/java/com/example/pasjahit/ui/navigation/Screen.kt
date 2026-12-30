package com.example.pasjahit.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Customer : Screen("customer")
    object Catalog : Screen("catalog")
    object Order : Screen("order")
    object Fitting : Screen("fitting")
    object User : Screen("user")
    object SavedFiles : Screen("saved_files")
    object Profile : Screen("profile")
}
