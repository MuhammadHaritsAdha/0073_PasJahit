package com.example.pasjahit.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.data.model.LocalFileItem
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.viewmodel.LocalFileViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatFileDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(epochMillis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedFilesScreen(
    viewModel: LocalFileViewModel,
    onNavigateToOrders: () -> Unit,
    onBack: () -> Unit
) {
    val files by viewModel.files.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedItem by viewModel.selectedFileItem.collectAsState()
    val rawContent by viewModel.rawContent.collectAsState()
    val csvRows by viewModel.csvRows.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val deleteTargetFile by viewModel.deleteTargetFile.collectAsState()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState()
    var showFabMenu by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importFileFromUri(it, context) }
    }

    LaunchedEffect(errorMessage, successMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.files_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.dialog_ok)
                        )
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(
                    onClick = { showFabMenu = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.action_import_file))
                }
                DropdownMenu(
                    expanded = showFabMenu,
                    onDismissRequest = { showFabMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_import_file)) },
                        onClick = {
                            showFabMenu = false
                            filePickerLauncher.launch(arrayOf("text/plain", "text/csv", "application/vnd.ms-excel", "*/*"))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_go_to_orders)) },
                        onClick = {
                            showFabMenu = false
                            onNavigateToOrders()
                        }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
            ) {
                if (files.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.files_empty_title),
                        buttonText = stringResource(R.string.action_go_to_orders),
                        onActionClick = onNavigateToOrders,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(files) { item ->
                            LocalFileItemCard(
                                item = item,
                                onClick = { viewModel.openFile(item) }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // File Viewer Bottom Sheet
            if (selectedItem != null) {
                val item = selectedItem!!
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeViewer() },
                    sheetState = sheetState
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatFileDate(item.lastModified)} | ${item.sizeKb} KB",
                                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                                    .background(
                                        if (item.extension == "csv") MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.primaryContainer
                                    )
                                    .padding(
                                        horizontal = dimensionResource(R.dimen.padding_badge_h),
                                        vertical = dimensionResource(R.dimen.padding_badge_v)
                                    )
                            ) {
                                Text(
                                    text = item.extension.uppercase(),
                                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.extension == "csv") MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        HorizontalDivider()

                        // Viewer Content
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(dimensionResource(R.dimen.padding_medium))
                        ) {
                            if (item.extension == "csv" && csvRows.isNotEmpty()) {
                                CsvTableView(rows = csvRows)
                            } else if (rawContent != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = rawContent ?: "",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = { viewModel.openDeleteConfirm(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                Text(stringResource(R.string.action_delete))
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_large)))
                    }
                }
            }

            if (deleteTargetFile != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.files_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.files_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetFile?.let { viewModel.deleteFile(it) }
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.customer_delete_button),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.closeDeleteConfirm() }) {
                            Text(stringResource(R.string.customer_cancel_button))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LocalFileItemCard(
    item: LocalFileItem,
    onClick: () -> Unit
) {
    AtelierCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
            ) {
                Text(
                    text = item.name,
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatFileDate(item.lastModified)} | ${item.sizeKb} KB",
                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                    .background(
                        if (item.extension == "csv") MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    )
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_badge_h),
                        vertical = dimensionResource(R.dimen.padding_badge_v)
                    )
            ) {
                Text(
                    text = item.extension.uppercase(),
                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.extension == "csv") MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun CsvTableView(rows: List<List<String>>) {
    if (rows.isEmpty()) return

    val header = rows.firstOrNull() ?: emptyList()
    val dataRows = rows.drop(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState())
    ) {
        // Table Header
        item {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(dimensionResource(R.dimen.padding_small))
            ) {
                header.forEach { col ->
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .padding(dimensionResource(R.dimen.padding_small))
                    ) {
                        Text(
                            text = col,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Table Rows
        items(dataRows) { row ->
            Row(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
            ) {
                row.forEach { cell ->
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .padding(dimensionResource(R.dimen.padding_small))
                    ) {
                        Text(
                            text = cell,
                            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider()
        }
    }
}
