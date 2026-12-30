package com.example.pasjahit.ui.screen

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.Fitting
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.Order
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.components.SearchFilterBar
import com.example.pasjahit.ui.components.StatusBadge
import com.example.pasjahit.ui.viewmodel.FittingViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun convertIsoToDisplay(isoStr: String?): String {
    if (isoStr.isNullOrBlank()) return ""
    return try {
        val parsers = listOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        )
        var date: Date? = null
        for (p in parsers) {
            try {
                date = p.parse(isoStr)
                if (date != null) break
            } catch (_: Exception) {}
        }
        if (date != null) {
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
            formatter.format(date)
        } else {
            isoStr
        }
    } catch (_: Exception) {
        isoStr
    }
}

fun combineDateTimeToIso(epochMillis: Long, hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return isoFormatter.format(calendar.time)
}

fun formatDisplayDateTime(epochMillis: Long, hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = epochMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(calendar.time)
}

fun getOrderDisplayName(
    order: Order,
    customers: List<Customer>,
    garmentModels: List<GarmentModel>
): String {
    val custName = order.customerName
        ?: order.customer?.name
        ?: customers.find { it.id == order.customerId }?.name
        ?: "Pelanggan"
    val modName = order.modelName
        ?: order.garmentModel?.name
        ?: garmentModels.find { it.id == order.modelId }?.name
        ?: "Model Pakaian"
    return "$custName — $modName"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FittingScreen(
    viewModel: FittingViewModel,
    userRole: String?,
    onBack: () -> Unit
) {
    val fittings by viewModel.fittings.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val garmentModels by viewModel.garmentModels.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isDialogOpen by viewModel.isDialogOpen.collectAsState()
    val selectedFitting by viewModel.selectedFitting.collectAsState()
    val deleteTargetFitting by viewModel.deleteTargetFitting.collectAsState()

    val isAdmin = userRole?.lowercase() == "admin"
    val snackbarHostState = remember { SnackbarHostState() }

    var detailFitting by remember { mutableStateOf<Fitting?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val statuses = listOf("Semua", "TERJADWAL", "SELESAI", "DIBATALKAN")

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
                title = { Text(stringResource(R.string.fitting_screen_title)) },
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
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.fitting_add_title)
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

                if (fittings.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.fitting_empty_title),
                        buttonText = stringResource(R.string.fitting_add_title),
                        onActionClick = { viewModel.openAddDialog() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(fittings) { fitting ->
                            FittingItemCard(
                                fitting = fitting,
                                orders = orders,
                                customers = customers,
                                garmentModels = garmentModels,
                                onClick = { detailFitting = fitting }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // Detail Bottom Sheet
            if (detailFitting != null) {
                val fit = detailFitting!!
                val matchedOrder = orders.find { it.id == fit.orderId }
                val customerName = fit.customerName
                    ?: matchedOrder?.customerName
                    ?: matchedOrder?.customer?.name
                    ?: customers.find { it.id == matchedOrder?.customerId }?.name
                    ?: "Pelanggan"
                val modelName = fit.modelName
                    ?: matchedOrder?.modelName
                    ?: matchedOrder?.garmentModel?.name
                    ?: garmentModels.find { it.id == matchedOrder?.modelId }?.name
                    ?: "Model Pakaian"
                val displayDate = convertIsoToDisplay(fit.fittingDate)

                ModalBottomSheet(
                    onDismissRequest = { detailFitting = null },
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
                                text = stringResource(R.string.detail_title_fitting),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusBadge(status = fit.status)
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
                                text = "${stringResource(R.string.label_fitting_date)}: $displayDate",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!fit.notes.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                Text(
                                    text = "${stringResource(R.string.label_notes)}: ${fit.notes}",
                                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val f = detailFitting
                                    detailFitting = null
                                    if (f != null) viewModel.openEditDialog(f)
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                Text(stringResource(R.string.action_edit))
                            }

                            if (isAdmin) {
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
                                Button(
                                    onClick = {
                                        val f = detailFitting
                                        detailFitting = null
                                        if (f != null) viewModel.openDeleteConfirm(f)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                    Text(stringResource(R.string.action_delete))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_large)))
                    }
                }
            }

            if (isDialogOpen) {
                FittingFormDialog(
                    fitting = selectedFitting,
                    orders = orders,
                    customers = customers,
                    garmentModels = garmentModels,
                    onDismiss = { viewModel.closeDialog() },
                    onSave = { orderId, fittingDate, status, notes ->
                        viewModel.saveFitting(orderId, fittingDate, status, notes)
                    }
                )
            }

            if (deleteTargetFitting != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.fitting_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.fitting_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetFitting?.id?.let { viewModel.deleteFitting(it) }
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
fun FittingItemCard(
    fitting: Fitting,
    orders: List<Order>,
    customers: List<Customer>,
    garmentModels: List<GarmentModel>,
    onClick: () -> Unit
) {
    val matchedOrder = orders.find { it.id == fitting.orderId }
    val customerName = fitting.customerName
        ?: matchedOrder?.customerName
        ?: matchedOrder?.customer?.name
        ?: customers.find { it.id == matchedOrder?.customerId }?.name
        ?: "Pelanggan"
    val modelName = fitting.modelName
        ?: matchedOrder?.modelName
        ?: matchedOrder?.garmentModel?.name
        ?: garmentModels.find { it.id == matchedOrder?.modelId }?.name
        ?: "Model Pakaian"
    val displayDate = convertIsoToDisplay(fitting.fittingDate)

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
                    text = displayDate,
                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))

            StatusBadge(status = fitting.status)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FittingFormDialog(
    fitting: Fitting?,
    orders: List<Order>,
    customers: List<Customer>,
    garmentModels: List<GarmentModel>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    var orderId by remember { mutableStateOf(fitting?.orderId ?: orders.firstOrNull()?.id ?: "") }
    var fittingDateIso by remember { mutableStateOf(fitting?.fittingDate ?: "") }
    var fittingDateDisplay by remember { mutableStateOf(convertIsoToDisplay(fitting?.fittingDate)) }
    var status by remember { mutableStateOf(fitting?.status ?: "TERJADWAL") }
    var notes by remember { mutableStateOf(fitting?.notes ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Date & Time picker states
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedEpochMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val timePickerState = rememberTimePickerState(initialHour = 10, initialMinute = 0, is24Hour = true)

    val title = if (fitting == null) stringResource(R.string.fitting_add_title) else stringResource(R.string.fitting_edit_title)
    val errorFields = stringResource(R.string.fitting_error_fields)

    // Order dropdown expansion for Add mode
    var expandedOrderDropdown by remember { mutableStateOf(false) }
    var expandedStatusDropdown by remember { mutableStateOf(false) }

    val selectedOrderObj = orders.find { it.id == orderId }
    val selectedOrderDisplay = if (selectedOrderObj != null) {
        getOrderDisplayName(selectedOrderObj, customers, garmentModels)
    } else {
        stringResource(R.string.label_select_order)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
            ) {
                if (fitting == null) {
                    // Add Mode: Order Dropdown Selector (No UUID shown)
                    ExposedDropdownMenuBox(
                        expanded = expandedOrderDropdown,
                        onExpandedChange = { expandedOrderDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = if (orderId.isBlank()) "" else selectedOrderDisplay,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.label_select_order)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOrderDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedOrderDropdown,
                            onDismissRequest = { expandedOrderDropdown = false }
                        ) {
                            if (orders.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Tidak ada pesanan tersedia") },
                                    onClick = { expandedOrderDropdown = false }
                                )
                            }
                            orders.forEach { ord ->
                                val nameStr = getOrderDisplayName(ord, customers, garmentModels)
                                DropdownMenuItem(
                                    text = { Text(nameStr) },
                                    onClick = {
                                        orderId = ord.id ?: ""
                                        expandedOrderDropdown = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // Edit Mode: Static Read-Only text (No UUID shown)
                    val readOnlyName = if (selectedOrderObj != null) {
                        getOrderDisplayName(selectedOrderObj, customers, garmentModels)
                    } else {
                        val cName = fitting.customerName ?: "Pelanggan"
                        val mName = fitting.modelName ?: "Model Pakaian"
                        "$cName — $mName"
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                        Text(
                            text = stringResource(R.string.label_order_info),
                            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = readOnlyName,
                            fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Date & Time Picker Field (Clickable)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fittingDateDisplay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.fitting_date_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    ) {}
                }

                // Status Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedStatusDropdown,
                    onExpandedChange = { expandedStatusDropdown = it }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.fitting_status_label)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatusDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStatusDropdown,
                        onDismissRequest = { expandedStatusDropdown = false }
                    ) {
                        listOf("TERJADWAL", "SELESAI", "DIBATALKAN").forEach { st ->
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

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.fitting_notes_label)) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (localError != null) {
                    Text(
                        text = localError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = dimensionResource(R.dimen.text_size_caption).value.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (orderId.isBlank() || fittingDateIso.isBlank()) {
                        localError = errorFields
                        return@Button
                    }
                    onSave(orderId, fittingDateIso, status, notes.ifBlank { null })
                }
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

    // DatePickerDialog flow -> TimePickerDialog flow
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedEpochMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text(stringResource(R.string.button_next))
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

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.label_select_datetime)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                        val h = timePickerState.hour
                        val m = timePickerState.minute
                        fittingDateIso = combineDateTimeToIso(selectedEpochMillis, h, m)
                        fittingDateDisplay = formatDisplayDateTime(selectedEpochMillis, h, m)
                    }
                ) {
                    Text(stringResource(R.string.customer_save_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.customer_cancel_button))
                }
            }
        )
    }
}
