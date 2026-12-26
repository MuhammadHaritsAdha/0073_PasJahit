package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.CreateUserRequest
import com.example.pasjahit.data.model.UpdateUserRequest
import com.example.pasjahit.data.model.UserItem
import com.example.pasjahit.data.remote.ApiClient
import com.example.pasjahit.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val repository = UserRepository(apiService)

    private val _users = MutableStateFlow<List<UserItem>>(emptyList())
    val users: StateFlow<List<UserItem>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isDialogOpen = MutableStateFlow(false)
    val isDialogOpen: StateFlow<Boolean> = _isDialogOpen.asStateFlow()

    private val _selectedUser = MutableStateFlow<UserItem?>(null)
    val selectedUser: StateFlow<UserItem?> = _selectedUser.asStateFlow()

    private val _deleteTargetUser = MutableStateFlow<UserItem?>(null)
    val deleteTargetUser: StateFlow<UserItem?> = _deleteTargetUser.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers(search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val query = search ?: _searchQuery.value
            val result = repository.getUsers(if (query.isBlank()) null else query)
            result.fold(
                onSuccess = { list ->
                    _users.value = list
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memuat data karyawan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadUsers(query)
    }

    fun openAddDialog() {
        _selectedUser.value = null
        _isDialogOpen.value = true
    }

    fun openEditDialog(user: UserItem) {
        _selectedUser.value = user
        _isDialogOpen.value = true
    }

    fun closeDialog() {
        _isDialogOpen.value = false
        _selectedUser.value = null
    }

    fun openDeleteConfirm(user: UserItem) {
        _deleteTargetUser.value = user
    }

    fun closeDeleteConfirm() {
        _deleteTargetUser.value = null
    }

    fun createUser(name: String, email: String, password: String, role: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank() || role.isBlank()) {
            _errorMessage.value = "Semua field wajib diisi"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val request = CreateUserRequest(name = name, email = email, password = password, role = role)
            val result = repository.createUser(request)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menambah karyawan"
                    closeDialog()
                    loadUsers()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menambah karyawan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun updateUser(id: String, name: String, email: String, password: String?, role: String) {
        if (name.isBlank() || email.isBlank() || role.isBlank()) {
            _errorMessage.value = "Nama, email, dan role wajib diisi"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val request = UpdateUserRequest(
                name = name,
                email = email,
                role = role,
                password = if (password.isNullOrBlank()) null else password
            )
            val result = repository.updateUser(id, request)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil memperbarui karyawan"
                    closeDialog()
                    loadUsers()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memperbarui karyawan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun deleteUser(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.deleteUser(id)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menghapus karyawan"
                    closeDeleteConfirm()
                    loadUsers()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menghapus karyawan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
