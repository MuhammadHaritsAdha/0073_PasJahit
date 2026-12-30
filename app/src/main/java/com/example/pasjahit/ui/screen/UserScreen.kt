package com.example.pasjahit.ui.screen

import android.util.Patterns
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.data.model.UserItem
import com.example.pasjahit.ui.components.AtelierCard
import com.example.pasjahit.ui.components.EmptyStateView
import com.example.pasjahit.ui.components.LoadingIndicator
import com.example.pasjahit.ui.components.SearchFilterBar
import com.example.pasjahit.ui.viewmodel.UserViewModel

@Composable
fun RoleBadge(role: String, modifier: Modifier = Modifier) {
    val isAdmin = role.equals("admin", ignoreCase = true)
    val bgColor = if (isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isAdmin) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
            .background(bgColor)
            .padding(
                horizontal = dimensionResource(R.dimen.padding_badge_h),
                vertical = dimensionResource(R.dimen.padding_badge_v)
            )
    ) {
        Text(
            text = role.uppercase(),
            color = textColor,
            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    viewModel: UserViewModel,
    currentUserEmail: String?,
    onBack: () -> Unit
) {
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isDialogOpen by viewModel.isDialogOpen.collectAsState()
    val selectedUser by viewModel.selectedUser.collectAsState()
    val deleteTargetUser by viewModel.deleteTargetUser.collectAsState()

    val filteredUsers = users.filterNot { it.email.equals(currentUserEmail, ignoreCase = true) }

    val snackbarHostState = remember { SnackbarHostState() }
    var detailUser by remember { mutableStateOf<UserItem?>(null) }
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
                title = { Text(stringResource(R.string.user_screen_title)) },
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
                    contentDescription = stringResource(R.string.user_add_title)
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

                if (filteredUsers.isEmpty() && !isLoading) {
                    EmptyStateView(
                        title = stringResource(R.string.user_empty_title),
                        buttonText = stringResource(R.string.user_add_title),
                        onActionClick = { viewModel.openAddDialog() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_extra_large)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                    ) {
                        items(filteredUsers) { user ->
                            UserItemCard(
                                user = user,
                                onClick = { detailUser = user }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingIndicator()
            }

            // Detail Bottom Sheet
            if (detailUser != null) {
                val u = detailUser!!
                val isSelf = u.email.equals(currentUserEmail, ignoreCase = true)

                ModalBottomSheet(
                    onDismissRequest = { detailUser = null },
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
                                text = stringResource(R.string.detail_title_user),
                                fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            RoleBadge(role = u.role)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = u.name,
                                    fontSize = dimensionResource(R.dimen.text_size_header).value.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelf) {
                                    Text(
                                        text = stringResource(R.string.label_current_user),
                                        fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Text(
                                text = u.email,
                                fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Role: ${u.role.uppercase()}",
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
                                    val usr = detailUser
                                    detailUser = null
                                    if (usr != null) viewModel.openEditDialog(usr)
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                                Text(stringResource(R.string.action_edit))
                            }

                            if (!isSelf) {
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
                                Button(
                                    onClick = {
                                        val usr = detailUser
                                        detailUser = null
                                        if (usr != null) viewModel.openDeleteConfirm(usr)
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
                UserFormDialog(
                    user = selectedUser,
                    onDismiss = { viewModel.closeDialog() },
                    onCreate = { name, email, pwd, role ->
                        viewModel.createUser(name, email, pwd, role)
                    },
                    onUpdate = { id, name, email, pwd, role ->
                        viewModel.updateUser(id, name, email, pwd, role)
                    }
                )
            }

            if (deleteTargetUser != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirm() },
                    title = { Text(stringResource(R.string.user_delete_confirm_title)) },
                    text = { Text(stringResource(R.string.user_delete_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleteTargetUser?.id?.let { viewModel.deleteUser(it) }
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
fun UserItemCard(
    user: UserItem,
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
                    text = user.name,
                    fontSize = dimensionResource(R.dimen.text_size_subtitle).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.email,
                    fontSize = dimensionResource(R.dimen.text_size_body).value.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))

            RoleBadge(role = user.role)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormDialog(
    user: UserItem?,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit,
    onUpdate: (String, String, String, String?, String) -> Unit
) {
    var name by remember { mutableStateOf(user?.name ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(user?.role ?: "tailor") }
    var localError by remember { mutableStateOf<String?>(null) }

    val isEdit = user != null
    val title = if (!isEdit) stringResource(R.string.user_add_title) else stringResource(R.string.user_edit_title)

    val errorNameMin = stringResource(R.string.error_name_min)
    val errorEmailInvalid = stringResource(R.string.error_email_invalid)
    val errorPasswordMin = stringResource(R.string.error_password_min)
    val errorPasswordMismatch = stringResource(R.string.error_password_mismatch)

    val isNameError = name.isNotBlank() && name.length < 2
    val isEmailError = email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()
    val isPasswordError = password.isNotBlank() && password.length < 6
    val isConfirmPasswordError = !isEdit && confirmPassword.isNotBlank() && confirmPassword != password

    var expandedRoleDropdown by remember { mutableStateOf(false) }
    val rolesList = listOf("tailor", "admin")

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
                    label = { Text(stringResource(R.string.user_name_label)) },
                    singleLine = true,
                    isError = isNameError,
                    supportingText = {
                        if (isNameError) {
                            Text(text = errorNameMin, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    label = { Text(stringResource(R.string.user_email_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = isEmailError,
                    supportingText = {
                        if (isEmailError) {
                            Text(text = errorEmailInvalid, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.user_password_label) + if (isEdit) " (Opsional)" else "") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(image, contentDescription = stringResource(R.string.toggle_password_desc))
                        }
                    },
                    isError = isPasswordError,
                    supportingText = {
                        if (isPasswordError) {
                            Text(text = errorPasswordMin, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isEdit) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(stringResource(R.string.confirm_password_label)) },
                        singleLine = true,
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            val image = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(image, contentDescription = stringResource(R.string.toggle_password_desc))
                            }
                        },
                        isError = isConfirmPasswordError,
                        supportingText = {
                            if (isConfirmPasswordError) {
                                Text(text = errorPasswordMismatch, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = expandedRoleDropdown,
                    onExpandedChange = { expandedRoleDropdown = it }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.user_role_label)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoleDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRoleDropdown,
                        onDismissRequest = { expandedRoleDropdown = false }
                    ) {
                        rolesList.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    role = r
                                    expandedRoleDropdown = false
                                }
                            )
                        }
                    }
                }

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
                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        localError = errorEmailInvalid
                        return@Button
                    }
                    if (!isEdit && password.length < 6) {
                        localError = errorPasswordMin
                        return@Button
                    }
                    if (!isEdit && password != confirmPassword) {
                        localError = errorPasswordMismatch
                        return@Button
                    }
                    if (isEdit && password.isNotBlank() && password.length < 6) {
                        localError = errorPasswordMin
                        return@Button
                    }

                    if (!isEdit) {
                        onCreate(name, email, password, role)
                    } else {
                        user?.id?.let { onUpdate(it, name, email, password, role) }
                    }
                },
                enabled = name.length >= 2 && Patterns.EMAIL_ADDRESS.matcher(email).matches() && (isEdit || (password.length >= 6 && password == confirmPassword))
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
