package com.example.pasjahit.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.Order
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.components.SearchFilterBar
import com.example.pasjahit.ui.components.StatusBadge
import com.example.pasjahit.ui.components.ThousandSeparatorVisualTransformation
import com.example.pasjahit.ui.viewmodel.LocalFileViewModel
import com.example.pasjahit.ui.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun convertOrderDateToDisplay(isoStr: String?): String {
    if (isoStr.isNullOrBlank()) return ""
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val date = parser.parse(isoStr)
        if (date != null) {
            val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
            formatter.format(date)
        } else {
            isoStr
        }
    } catch (_: Exception) {
        isoStr
    }
}

fun convertMillisToIsoDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    return formatter.format(Date(millis))
}

fun convertMillisToDisplayDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    viewModel: OrderViewModel,
    localFileViewModel: LocalFileViewModel,
    userRole: String?,
    onBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val garmentModels by viewModel.garmentModels.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isDialogOpen by viewModel.isDialogOpen.collectAsState()
    val selectedOrder by viewModel.selectedOrder.collectAsState()
    val deleteTargetOrder by viewModel.deleteTargetOrder.collectAsState()

    val context = LocalContext.current
    val fileSuccessMsg by localFileViewModel.successMessage.collectAsState()
    val fileErrorMsg by localFileViewModel.errorMessage.collectAsState()

    val isAdmin = userRole?.lowercase() == "admin"
    val snackbarHostState = remember { SnackbarHostState() }

    var detailOrder by remember { mutableStateOf<Order?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val statuses = listOf("Semua", "ANTRIAN", "DIPOTONG", "DIJAHIT", "SIAP_FITTING", "SELESAI")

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

    LaunchedEffect(fileSuccessMsg, fileErrorMsg) {
        fileSuccessMsg?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            snackbarHostState.showSnackbar(msg)
            localFileViewModel.clearMessages()
        }
        fileErrorMsg?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            snackbarHostState.showSnackbar(msg)
            localFileViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.order_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.dialog_ok)
                        )
                    }
                },
                actions = {
                    var showExportMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showExportMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = stringResource(R.string.action_export_recap)
                            )
                        }
                        DropdownMenu(
                            expanded = showExportMenu,
                            onDismissRequest = { showExportMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_export_recap) + " (.txt)") },
                                onClick = {
                                    showExportMenu = false
                                    localFileViewModel.exportOrdersRecap(orders, customers, garmentModels, formatCsv = false)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_export_recap) + " (.csv)") },
                                onClick = {
                                    showExportMenu = false
                                    localFileViewModel.exportOrdersRecap(orders, customers, garmentModels, formatCsv = true)
                                }
                            )
                        }
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.order_add_title)
                )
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
                SearchFilterBar(
                    query = searchQuery,
                    onQueryChanged = { viewModel.setSearchQuery(it) }
                )

                // Status Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                ) {
                    statuses.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { viewModel.setStatusFilter(status) },
                            label = { Text(status) }
                        )
                    }
                }

                if (orders.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.order_empty_title),
                        buttonText = stringResource(R.string.order_add_title),
                        onActionClick = { viewModel.openAddDialog() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(orders) { order ->
                            OrderItemCard(
                                order = order,
                                customers = customers,
                                garmentModels = garmentModels,
                                onClick = { detailOrder = order }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // Detail Bottom Sheet
            if (detailOrder != null) {
                val ord = detailOrder!!
                val customerName = ord.customerName ?: customers.find { it.id == ord.customerId }?.name ?: "Pelanggan"
                val modelName = ord.modelName ?: garmentModels.find { it.id == ord.modelId }?.name ?: "Model Pakaian"
                val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                    maximumFractionDigits = 0
                }
                val formattedPrice = try { rupiahFormat.format(ord.price) } catch (_: Exception) { "Rp ${ord.price}" }

                ModalBottomSheet(
                    onDismissRequest = { detailOrder = null },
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
                            Text(
                                text = stringResource(R.string.detail_title_order),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusBadge(status = ord.status)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Text(
                                text = customerName,
                                fontSize = dimensionResource(R.dimen.text_size_header).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = modelName,
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${stringResource(R.string.label_price)}: $formattedPrice",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stringResource(R.string.label_duedate)}: ${convertOrderDateToDisplay(ord.dueDate)}",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

                            Text(
                                text = "Ukuran Tubuh (cm):",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "LD: ${ord.chest} | LP: ${ord.waist} | Panggul: ${ord.hip} | Bahu: ${ord.shoulder} | P.Baju: ${ord.length}",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!ord.notes.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                Text(
                                    text = "${stringResource(R.string.label_notes)}: ${ord.notes}",
                                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

                        // Row 1: Ekspor Nota (Full Width OutlinedButton)
                        var showNotaMenu by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showNotaMenu = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                                Text(
                                    text = stringResource(R.string.action_export_nota),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            DropdownMenu(
                                expanded = showNotaMenu,
                                onDismissRequest = { showNotaMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.export_txt)) },
                                    onClick = {
                                        showNotaMenu = false
                                        localFileViewModel.exportOrderNota(ord, customerName, modelName, formatCsv = false)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.export_csv)) },
                                    onClick = {
                                        showNotaMenu = false
                                        localFileViewModel.exportOrderNota(ord, customerName, modelName, formatCsv = true)
                                    }
                                )
                            }
                        }

                        // Row 2: Edit and Delete buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val o = detailOrder
                                    detailOrder = null
                                    if (o != null) viewModel.openEditDialog(o)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                Text(
                                    text = stringResource(R.string.action_edit),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isAdmin) {
                                Button(
                                    onClick = {
                                        val o = detailOrder
                                        detailOrder = null
                                        if (o != null) viewModel.openDeleteConfirm(o)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                    Text(
                                        text = stringResource(R.string.action_delete),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_large)))
                    }
                }
            }

            if (isDialogOpen) {
                OrderFormDialog(
                    order = selectedOrder,
                    customers = customers,
                    garmentModels = garmentModels,
                    onDismiss = { viewModel.closeDialog() },
                    onSave = { customerId, modelId, chest, waist, hip, shoulder, length, price, dueDate, status, notes ->
                        viewModel.saveOrder(customerId, modelId, chest, waist, hip, shoulder, length, price, dueDate, status, notes)
                    }
                )
            }

            if (deleteTargetOrder != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.order_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.order_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetOrder?.id?.let { viewModel.deleteOrder(it) }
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
fun OrderItemCard(
    order: Order,
    customers: List<Customer>,
    garmentModels: List<GarmentModel>,
    onClick: () -> Unit
) {
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }
    val formattedPrice = try {
        rupiahFormat.format(order.price)
    } catch (_: Exception) {
        "Rp ${order.price}"
    }

    val customerName = order.customerName ?: customers.find { it.id == order.customerId }?.name ?: "Pelanggan"
    val modelName = order.modelName ?: garmentModels.find { it.id == order.modelId }?.name ?: "Model Pakaian"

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
                    text = customerName,
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = modelName,
                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formattedPrice,
                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))

            StatusBadge(status = order.status)
        }
    }
}

@Composable
fun MeasurementTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val numVal = value.toDoubleOrNull() ?: 0.0
    val isError = value.isNotBlank() && numVal <= 0
    val errorMsg = stringResource(R.string.error_measurement_positive)

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val filtered = input.filter { it.isDigit() || it == '.' }
            if (filtered.count { it == '.' } <= 1) {
                onValueChange(filtered)
            }
        },
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        supportingText = {
            if (isError) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderFormDialog(
    order: Order?,
    customers: List<Customer>,
    garmentModels: List<GarmentModel>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String?) -> Unit
) {
    var customerId by remember { mutableStateOf(order?.customerId ?: customers.firstOrNull()?.id ?: "") }
    var modelId by remember { mutableStateOf(order?.modelId ?: garmentModels.firstOrNull()?.id ?: "") }
    var chest by remember { mutableStateOf(order?.chest?.toString() ?: "") }
    var waist by remember { mutableStateOf(order?.waist?.toString() ?: "") }
    var hip by remember { mutableStateOf(order?.hip?.toString() ?: "") }
    var shoulder by remember { mutableStateOf(order?.shoulder?.toString() ?: "") }
    var length by remember { mutableStateOf(order?.length?.toString() ?: "") }
    var priceDigits by remember { mutableStateOf(order?.price?.toLong()?.toString() ?: "") }

    var dueDateIso by remember { mutableStateOf(order?.dueDate ?: "") }
    var dueDateDisplay by remember { mutableStateOf(convertOrderDateToDisplay(order?.dueDate)) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    var status by remember { mutableStateOf(order?.status ?: "ANTRIAN") }
    var notes by remember { mutableStateOf(order?.notes ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    val title = if (order == null) stringResource(R.string.order_add_title) else stringResource(R.string.order_edit_title)
    val errorFields = stringResource(R.string.order_error_fields)
    val errorMinPrice = stringResource(R.string.error_min_price)

    var expandedCustomerDropdown by remember { mutableStateOf(false) }
    var expandedModelDropdown by remember { mutableStateOf(false) }
    var expandedStatusDropdown by remember { mutableStateOf(false) }

    val selectedCustomerObj = customers.find { it.id == customerId }
    val selectedCustomerDisplay = selectedCustomerObj?.name ?: customerId.ifBlank { stringResource(R.string.order_customer_label) }

    val selectedModelObj = garmentModels.find { it.id == modelId }
    val selectedModelDisplay = selectedModelObj?.name ?: modelId.ifBlank { stringResource(R.string.order_model_label) }

    val priceVal = priceDigits.toLongOrNull() ?: 0L
    val isPriceError = priceDigits.isNotBlank() && priceVal < 1000

    val chestVal = chest.toDoubleOrNull() ?: 0.0
    val waistVal = waist.toDoubleOrNull() ?: 0.0
    val hipVal = hip.toDoubleOrNull() ?: 0.0
    val shoulderVal = shoulder.toDoubleOrNull() ?: 0.0
    val lengthVal = length.toDoubleOrNull() ?: 0.0

    val areMeasurementsValid = chestVal > 0 && waistVal > 0 && hipVal > 0 && shoulderVal > 0 && lengthVal > 0

    // Auto-fill price when model changes (if adding or price is empty)
    LaunchedEffect(modelId) {
        if (order == null && priceDigits.isBlank()) {
            val matchedModel = garmentModels.find { it.id == modelId }
            if (matchedModel != null) {
                priceDigits = matchedModel.basePrice.toLong().toString()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
                modifier = Modifier.height(400.dp)
            ) {
                item {
                    if (order == null) {
                        ExposedDropdownMenuBox(
                            expanded = expandedCustomerDropdown,
                            onExpandedChange = { expandedCustomerDropdown = it }
                        ) {
                            OutlinedTextField(
                                value = selectedCustomerDisplay,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.order_customer_label)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCustomerDropdown) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedCustomerDropdown,
                                onDismissRequest = { expandedCustomerDropdown = false }
                            ) {
                                customers.forEach { cust ->
                                    DropdownMenuItem(
                                        text = { Text(cust.name) },
                                        onClick = {
                                            customerId = cust.id ?: ""
                                            expandedCustomerDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Text(
                                text = stringResource(R.string.order_customer_label),
                                fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedCustomerObj?.name ?: order.customerName ?: "Pelanggan",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item {
                    if (order == null) {
                        ExposedDropdownMenuBox(
                            expanded = expandedModelDropdown,
                            onExpandedChange = { expandedModelDropdown = it }
                        ) {
                            OutlinedTextField(
                                value = selectedModelDisplay,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.order_model_label)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedModelDropdown) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedModelDropdown,
                                onDismissRequest = { expandedModelDropdown = false }
                            ) {
                                garmentModels.forEach { mod ->
                                    DropdownMenuItem(
                                        text = { Text(mod.name) },
                                        onClick = {
                                            modelId = mod.id ?: ""
                                            expandedModelDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Text(
                                text = stringResource(R.string.order_model_label),
                                fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedModelObj?.name ?: order.modelName ?: "Model Pakaian",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                        MeasurementTextField(
                            value = chest,
                            onValueChange = { chest = it },
                            label = stringResource(R.string.order_chest_label),
                            modifier = Modifier.weight(1f)
                        )
                        MeasurementTextField(
                            value = waist,
                            onValueChange = { waist = it },
                            label = stringResource(R.string.order_waist_label),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                        MeasurementTextField(
                            value = hip,
                            onValueChange = { hip = it },
                            label = stringResource(R.string.order_hip_label),
                            modifier = Modifier.weight(1f)
                        )
                        MeasurementTextField(
                            value = shoulder,
                            onValueChange = { shoulder = it },
                            label = stringResource(R.string.order_shoulder_label),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    MeasurementTextField(
                        value = length,
                        onValueChange = { length = it },
                        label = stringResource(R.string.order_length_label),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = priceDigits,
                        onValueChange = { input ->
                            priceDigits = input.filter { it.isDigit() }.take(12)
                        },
                        label = { Text(stringResource(R.string.order_price_label)) },
                        singleLine = true,
                        prefix = { Text(stringResource(R.string.currency_prefix)) },
                        visualTransformation = ThousandSeparatorVisualTransformation(),
                        isError = isPriceError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = {
                            if (isPriceError) {
                                Text(
                                    text = errorMinPrice,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = dueDateDisplay,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.order_duedate_label)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        ) {}
                    }
                }
                item {
                    ExposedDropdownMenuBox(
                        expanded = expandedStatusDropdown,
                        onExpandedChange = { expandedStatusDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = status,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.order_status_label)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatusDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedStatusDropdown,
                            onDismissRequest = { expandedStatusDropdown = false }
                        ) {
                            listOf("ANTRIAN", "DIPOTONG", "DIJAHIT", "SIAP_FITTING", "SELESAI").forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        status = st
                                        expandedStatusDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(stringResource(R.string.order_notes_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (localError != null) {
                    item {
                        Text(
                            text = localError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerId.isBlank() || modelId.isBlank() || dueDateIso.isBlank() || !areMeasurementsValid || priceVal < 1000) {
                        localError = errorFields
                        return@Button
                    }
                    onSave(customerId, modelId, chest, waist, hip, shoulder, length, priceDigits, dueDateIso, status, notes)
                },
                enabled = customerId.isNotBlank() && modelId.isNotBlank() && dueDateIso.isNotBlank() && areMeasurementsValid && priceVal >= 1000
            ) {
                Text(stringResource(R.string.customer_save_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.customer_cancel_button))
            }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        showDatePicker = false
                        dueDateIso = convertMillisToIsoDate(millis)
                        dueDateDisplay = convertMillisToDisplayDate(millis)
                    }
                ) {
                    Text(stringResource(R.string.dialog_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.customer_cancel_button))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
