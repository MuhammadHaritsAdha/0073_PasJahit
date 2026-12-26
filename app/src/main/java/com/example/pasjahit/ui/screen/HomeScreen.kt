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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.pasjahit.R
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.QuickMenuCard
import com.example.pasjahit.ui.viewmodel.AuthViewModel

data class DashboardModule(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val isAdminOnly: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    onNavigateToCustomers: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToFittings: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit
) {
    val name by viewModel.userName.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val isAdmin = role?.lowercase() == "admin"

    val greeting = stringResource(R.string.greeting_prefix)
    val userName = name ?: stringResource(R.string.unknown_value)
    val userRoleLabel = role?.uppercase() ?: "TAILOR"

    val modules = listOf(
        DashboardModule(
            titleRes = R.string.module_customers,
            subtitleRes = R.string.module_customers_desc,
            icon = Icons.Default.People,
            onClick = onNavigateToCustomers
        ),
        DashboardModule(
            titleRes = R.string.module_catalog,
            subtitleRes = R.string.module_catalog_desc,
            icon = Icons.Default.Style,
            onClick = onNavigateToCatalog
        ),
        DashboardModule(
            titleRes = R.string.module_orders,
            subtitleRes = R.string.module_orders_desc,
            icon = Icons.Default.ReceiptLong,
            onClick = onNavigateToOrders
        ),
        DashboardModule(
            titleRes = R.string.module_fitting,
            subtitleRes = R.string.module_fitting_desc,
            icon = Icons.Default.CalendarMonth,
            onClick = onNavigateToFittings
        ),
        DashboardModule(
            titleRes = R.string.module_employees,
            subtitleRes = R.string.module_employees_desc,
            icon = Icons.Default.Badge,
            isAdminOnly = true,
            onClick = onNavigateToUsers
        ),
        DashboardModule(
            titleRes = R.string.module_files,
            subtitleRes = R.string.module_files_desc,
            icon = Icons.Default.FolderOpen,
            onClick = {}
        )
    ).filter { !it.isAdminOnly || isAdmin }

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
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = stringResource(R.string.logout_button),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                        )
                    }
                }
            }

            // Quick Stats Row (Equal Height via IntrinsicSize.Max, 0 placeholder)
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
                            .fillMaxHeight()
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
                                text = "0",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AtelierCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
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
                                text = "0",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AtelierCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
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
                                text = "0",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Quick Menu Section Title
            item {
                Text(
                    text = stringResource(R.string.menu_section_title),
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Quick Menu Grid (2 columns with equal height rows via IntrinsicSize.Max)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                ) {
                    modules.chunked(2).forEach { rowModules ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                        ) {
                            rowModules.forEach { module ->
                                QuickMenuCard(
                                    title = stringResource(module.titleRes),
                                    subtitle = stringResource(module.subtitleRes),
                                    icon = module.icon,
                                    onClick = module.onClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (rowModules.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
