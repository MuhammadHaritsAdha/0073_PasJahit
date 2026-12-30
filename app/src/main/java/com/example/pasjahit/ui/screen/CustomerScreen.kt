package com.example.pasjahit.ui.screen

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.components.SearchFilterBar
import com.example.pasjahit.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    viewModel: CustomerViewModel,
    userRole: String?,
    onBack: () -> Unit
) {
    val customers by viewModel.customers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isDialogOpen by viewModel.isDialogOpen.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val deleteTargetCustomer by viewModel.deleteTargetCustomer.collectAsState()

    val isAdmin = userRole?.lowercase() == "admin"
    val snackbarHostState = remember { SnackbarHostState() }

    var detailCustomer by remember { mutableStateOf<Customer?>(null) }
    val sheetState = rememberModalBottomSheetState()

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
                title = { Text(stringResource(R.string.customer_screen_title)) },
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
                    contentDescription = stringResource(R.string.customer_add_title)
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

                if (customers.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.customer_empty_title),
                        buttonText = stringResource(R.string.customer_add_title),
                        onActionClick = { viewModel.openAddDialog() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(customers) { customer ->
                            CustomerItemCard(
                                customer = customer,
                                onClick = { detailCustomer = customer }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // Detail Bottom Sheet
            if (detailCustomer != null) {
                ModalBottomSheet(
                    onDismissRequest = { detailCustomer = null },
                    sheetState = sheetState
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                    ) {
                        Text(
                            text = stringResource(R.string.detail_title_customer),
                            fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Text(
                                text = detailCustomer?.name ?: "",
                                fontSize = dimensionResource(R.dimen.text_size_header).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stringResource(R.string.label_phone)}: ${detailCustomer?.phone ?: ""}",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${stringResource(R.string.label_address)}: ${detailCustomer?.address ?: "-"}",
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val c = detailCustomer
                                    detailCustomer = null
                                    if (c != null) viewModel.openEditDialog(c)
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
                                        val c = detailCustomer
                                        detailCustomer = null
                                        if (c != null) viewModel.openDeleteConfirm(c)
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
                CustomerFormDialog(
                    customer = selectedCustomer,
                    onDismiss = { viewModel.closeDialog() },
                    onSave = { name, phone, address ->
                        viewModel.saveCustomer(name, phone, address)
                    }
                )
            }

            if (deleteTargetCustomer != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.customer_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.customer_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetCustomer?.id?.let { viewModel.deleteCustomer(it) }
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
fun CustomerItemCard(
    customer: Customer,
    onClick: () -> Unit
) {
    AtelierCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
        ) {
            Text(
                text = customer.name,
                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = customer.phone,
                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CustomerFormDialog(
    customer: Customer?,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var phone by remember { mutableStateOf(customer?.phone ?: "") }
    var address by remember { mutableStateOf(customer?.address ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    val title = if (customer == null) stringResource(R.string.customer_add_title) else stringResource(R.string.customer_edit_title)
    val errorNameMin = stringResource(R.string.error_name_min)
    val errorPhoneInvalid = stringResource(R.string.error_phone_digits)

    val isNameError = name.isNotBlank() && name.length < 2
    val isPhoneError = phone.isNotBlank() && phone.length !in 10..15

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { input ->
                        name = input.filter { it.isLetter() || it.isWhitespace() }.take(50)
                    },
                    label = { Text(stringResource(R.string.customer_name_label)) },
                    singleLine = true,
                    isError = isNameError,
                    supportingText = {
                        if (isNameError) {
                            Text(
                                text = errorNameMin,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        phone = input.filter { it.isDigit() }.take(15)
                    },
                    label = { Text(stringResource(R.string.customer_phone_label)) },
                    singleLine = true,
                    isError = isPhoneError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        if (isPhoneError) {
                            Text(
                                text = errorPhoneInvalid,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(R.string.customer_address_label)) },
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
                    if (name.length < 2) {
                        localError = errorNameMin
                        return@Button
                    }
                    if (phone.length !in 10..15) {
                        localError = errorPhoneInvalid
                        return@Button
                    }
                    onSave(name, phone, address.ifBlank { null })
                },
                enabled = name.length >= 2 && phone.length in 10..15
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
}
