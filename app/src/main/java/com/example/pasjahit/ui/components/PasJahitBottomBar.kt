package com.example.pasjahit.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.pasjahit.R
import com.example.pasjahit.ui.navigation.Screen

data class BottomNavItem(
    val route: String,
    val titleRes: Int,
    val icon: ImageVector
)

@Composable
fun PasJahitBottomBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem(Screen.Home.route, R.string.nav_home, Icons.Default.Home),
        BottomNavItem(Screen.Customer.route, R.string.nav_customers, Icons.Default.People),
        BottomNavItem(Screen.Catalog.route, R.string.nav_catalog, Icons.Default.Style),
        BottomNavItem(Screen.Order.route, R.string.nav_orders, Icons.Default.ReceiptLong),
        BottomNavItem(Screen.Fitting.route, R.string.nav_fitting, Icons.Default.CalendarMonth)
    )

    val mainRoutes = items.map { it.route }
    if (currentRoute !in mainRoutes) return

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        onNavigateToRoute(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.titleRes)
                    )
                },
                label = {
                    Text(text = stringResource(item.titleRes))
                }
            )
        }
    }
}
