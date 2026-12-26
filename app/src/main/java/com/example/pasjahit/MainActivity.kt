package com.example.pasjahit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pasjahit.ui.navigation.AppNavGraph
import com.example.pasjahit.ui.theme.PasJahitTheme
import com.example.pasjahit.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PasJahitTheme {
                val authViewModel: AuthViewModel = viewModel()
                AppNavGraph(viewModel = authViewModel)
            }
        }
    }
}
