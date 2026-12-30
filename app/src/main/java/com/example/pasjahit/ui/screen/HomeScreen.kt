package com.example.pasjahit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pasjahit.R
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.QuickMenuCard
import com.example.pasjahit.ui.viewmodel.AuthViewModel
import com.example.pasjahit.ui.viewmodel.HomeViewModel

data class DashboardModule(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    homeViewModel: HomeViewModel = viewModel(),
    onNavigateToCustomers: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToFittings: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToFiles: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val name by viewModel.userName.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val isAdmin = role?.lowercase() == "admin"

    val orderCount by homeViewModel.orderCount.collectAsState()
    val fittingCount by homeViewModel.fittingCount.collectAsState()
    val customerCount by homeViewModel.customerCount.collectAsState()
    val upcomingFittings by homeViewModel.upcomingFittings.collectAsState()
    val orders by homeViewModel.orders.collectAsState()
    val customers by homeViewModel.customers.collectAsState()
    val garmentModels by homeViewModel.garmentModels.collectAsState()

    LaunchedEffect(Unit) {
        homeViewModel.loadDashboardStats()
    }

    val greeting = stringResource(R.string.greeting_prefix)
    val userName = name ?: stringResource(R.string.unknown_value)
    val userRoleLabel = role?.uppercase() ?: "TAILOR"

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))
        ) {
            // Header / Greeting
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                        Text(
                            text = "$greeting $userName",
                            fontSize = dimensionResource(R.dimen.text_size_header).value.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(
                                        horizontal = dimensionResource(R.dimen.padding_badge_h),
                                        vertical = dimensionResource(R.dimen.padding_badge_v)
                                    )
                            ) {
                                Text(
                                    text = userRoleLabel,
                                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onNavigateToProfile,
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.icon_size_medium))
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = stringResource(R.string.profile_screen_title),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                            )
                        }

                        IconButton(
                            onClick = {
                                viewModel.logout()
                                onLogout()
                            },
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.icon_size_medium))
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.logout_button),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                            )
                        }
                    }
                }
            }

            // Quick Stats Row (3 Real summary cards)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                ) {
                    AtelierCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onNavigateToOrders
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.stat_active_orders),
                                fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = orderCount.toString(),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AtelierCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onNavigateToFittings
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.stat_ready_fitting),
                                fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = fittingCount.toString(),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AtelierCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onNavigateToCustomers
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.stat_total_customers),
                                fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = customerCount.toString(),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Other Access Section Title ("Akses Lainnya")
            item {
                Text(
                    text = stringResource(R.string.menu_section_other_access),
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Other Access Row (Karyawan & File Tersimpan)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                ) {
                    if (isAdmin) {
                        QuickMenuCard(
                            title = stringResource(R.string.module_employees),
                            subtitle = stringResource(R.string.module_employees_desc),
                            icon = Icons.Default.Badge,
                            onClick = onNavigateToUsers,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    QuickMenuCard(
                        title = stringResource(R.string.module_files),
                        subtitle = stringResource(R.string.module_files_desc),
                        icon = Icons.Default.FolderOpen,
                        onClick = onNavigateToFiles,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Upcoming Fittings Section ("Jadwal Fitting Terdekat")
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_upcoming_fittings),
                        fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onNavigateToFittings) {
                        Text(stringResource(R.string.action_see_all))
                    }
                }
            }

            if (upcomingFittings.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_upcoming_fittings),
                        fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(upcomingFittings) { fit ->
                    FittingItemCard(
                        fitting = fit,
                        orders = orders,
                        customers = customers,
                        garmentModels = garmentModels,
                        onClick = onNavigateToFittings
                    )
                }
            }
        }
    }
}
