package com.example.pasjahit.ui.screen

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pasjahit.R
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.components.SearchFilterBar
import com.example.pasjahit.ui.components.ThousandSeparatorVisualTransformation
import com.example.pasjahit.ui.viewmodel.GarmentModelViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: GarmentModelViewModel,
    userRole: String?,
    onBack: () -> Unit
) {
    val models by viewModel.models.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isDialogOpen by viewModel.isDialogOpen.collectAsState()
    val selectedModel by viewModel.selectedModel.collectAsState()
    val deleteTargetModel by viewModel.deleteTargetModel.collectAsState()

    val isAdmin = userRole?.lowercase() == "admin"
    val snackbarHostState = remember { SnackbarHostState() }

    var detailModel by remember { mutableStateOf<GarmentModel?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val categories = listOf("Semua", "Atasan", "Bawahan", "Terusan/Gamis", "Jas/Blazer", "Lainnya")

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
                title = { Text(stringResource(R.string.catalog_screen_title)) },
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
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { viewModel.openAddDialog() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.catalog_add_title)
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
                SearchFilterBar(
                    query = searchQuery,
                    onQueryChanged = { viewModel.setSearchQuery(it) }
                )

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.setCategoryFilter(category) },
                            label = { Text(category) }
                        )
                    }
                }

                if (models.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.catalog_empty_title),
                        buttonText = stringResource(R.string.catalog_add_title),
                        onActionClick = { viewModel.openAddDialog() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(models) { model ->
                            GarmentModelItemCard(
                                model = model,
                                onClick = { detailModel = model }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // Detail Bottom Sheet
            if (detailModel != null) {
                ModalBottomSheet(
                    onDismissRequest = { detailModel = null },
                    sheetState = sheetState
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                    ) {
                        Text(
                            text = stringResource(R.string.detail_title_catalog),
                            fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (!detailModel?.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = detailModel?.imageUrl,
                                contentDescription = detailModel?.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Text(
                                text = detailModel?.name ?: "",
                                fontSize = dimensionResource(R.dimen.text_size_header).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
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
                                    text = detailModel?.category ?: "",
                                    fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                                maximumFractionDigits = 0
                            }
                            val priceStr = try { rupiahFormat.format(detailModel?.basePrice ?: 0.0) } catch (_: Exception) { "Rp ${detailModel?.basePrice}" }
                            Text(
                                text = "${stringResource(R.string.label_price)}: $priceStr",
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!detailModel?.description.isNullOrBlank()) {
                                Text(
                                    text = detailModel?.description ?: "",
                                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                        if (isAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        val m = detailModel
                                        detailModel = null
                                        if (m != null) viewModel.openEditDialog(m)
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                    Text(stringResource(R.string.action_edit))
                                }

                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
                                Button(
                                    onClick = {
                                        val m = detailModel
                                        detailModel = null
                                        if (m != null) viewModel.openDeleteConfirm(m)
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
                GarmentModelFormDialog(
                    model = selectedModel,
                    onDismiss = { viewModel.closeDialog() },
                    onSave = { name, category, price, desc, imageUrl ->
                        viewModel.saveGarmentModel(name, category, price, desc, imageUrl)
                    }
                )
            }

            if (deleteTargetModel != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.catalog_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.catalog_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetModel?.id?.let { viewModel.deleteGarmentModel(it) }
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
fun GarmentModelItemCard(
    model: GarmentModel,
    onClick: () -> Unit
) {
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }
    val formattedPrice = try {
        rupiahFormat.format(model.basePrice)
    } catch (_: Exception) {
        "Rp ${model.basePrice}"
    }

    AtelierCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Model Image Thumbnail
            if (!model.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = model.imageUrl,
                    contentDescription = model.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PJ",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
            ) {
                Text(
                    text = model.name,
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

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
                        text = model.category,
                        fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = formattedPrice,
                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarmentModelFormDialog(
    model: GarmentModel?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String?) -> Unit
) {
    var name by remember { mutableStateOf(model?.name ?: "") }
    val defaultCategory = stringResource(R.string.cat_atasan)
    var category by remember { mutableStateOf(model?.category ?: defaultCategory) }
    var basePriceDigits by remember { mutableStateOf(model?.basePrice?.toLong()?.toString() ?: "") }
    var description by remember { mutableStateOf(model?.description ?: "") }
    var imageUrl by remember { mutableStateOf(model?.imageUrl ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    val title = if (model == null) stringResource(R.string.catalog_add_title) else stringResource(R.string.catalog_edit_title)
    val errorMsg = stringResource(R.string.error_empty_fields)
    val errorMinPrice = stringResource(R.string.error_min_price)

    val priceVal = basePriceDigits.toLongOrNull() ?: 0L
    val isPriceError = basePriceDigits.isNotBlank() && priceVal < 1000

    var expandedCategoryDropdown by remember { mutableStateOf(false) }
    val categoriesList = listOf(
        stringResource(R.string.cat_atasan),
        stringResource(R.string.cat_bawahan),
        stringResource(R.string.cat_terusan),
        stringResource(R.string.cat_jas),
        stringResource(R.string.cat_lainnya)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.catalog_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expandedCategoryDropdown,
                    onExpandedChange = { expandedCategoryDropdown = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.catalog_category_label)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoryDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCategoryDropdown,
                        onDismissRequest = { expandedCategoryDropdown = false }
                    ) {
                        categoriesList.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategoryDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = basePriceDigits,
                    onValueChange = { input ->
                        basePriceDigits = input.filter { it.isDigit() }.take(12)
                    },
                    label = { Text(stringResource(R.string.catalog_price_label)) },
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

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text(stringResource(R.string.catalog_image_url_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.catalog_desc_label)) },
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
                    if (name.isBlank() || category.isBlank() || basePriceDigits.isBlank()) {
                        localError = errorMsg
                        return@Button
                    }
                    if (priceVal < 1000) {
                        localError = errorMinPrice
                        return@Button
                    }
                    onSave(name, category, basePriceDigits, description.ifBlank { null }, imageUrl.ifBlank { null })
                },
                enabled = name.isNotBlank() && category.isNotBlank() && priceVal >= 1000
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
