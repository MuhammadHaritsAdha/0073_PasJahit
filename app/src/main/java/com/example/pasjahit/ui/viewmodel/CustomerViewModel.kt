package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.CustomerRequest
import com.example.pasjahit.data.remote.ApiClient
import com.example.pasjahit.data.repository.CustomerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val repository = CustomerRepository(apiService)

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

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

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _deleteTargetCustomer = MutableStateFlow<Customer?>(null)
    val deleteTargetCustomer: StateFlow<Customer?> = _deleteTargetCustomer.asStateFlow()

    init {
        loadCustomers()
    }

    fun loadCustomers(search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val query = search ?: _searchQuery.value
            val result = repository.getCustomers(if (query.isBlank()) null else query)
            result.fold(
                onSuccess = { list ->
                    _customers.value = list
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memuat data pelanggan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadCustomers(query)
    }

    fun openAddDialog() {
        _selectedCustomer.value = null
        _isDialogOpen.value = true
    }

    fun openEditDialog(customer: Customer) {
        _selectedCustomer.value = customer
        _isDialogOpen.value = true
    }

    fun closeDialog() {
        _isDialogOpen.value = false
        _selectedCustomer.value = null
    }

    fun openDeleteConfirm(customer: Customer) {
        _deleteTargetCustomer.value = customer
    }

    fun closeDeleteConfirm() {
        _deleteTargetCustomer.value = null
    }

    fun saveCustomer(name: String, phone: String, address: String?) {
        if (name.isBlank()) {
            _errorMessage.value = "Nama wajib diisi"
            return
        }
        if (phone.isBlank() || !phone.all { it.isDigit() } || phone.length !in 10..15) {
            _errorMessage.value = "Nomor HP harus berupa angka (10-15 digit)"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val request = CustomerRequest(name = name, phone = phone, address = address)
            val currentSelected = _selectedCustomer.value
            val result = if (currentSelected == null || currentSelected.id.isNullOrBlank()) {
                repository.createCustomer(request)
            } else {
                repository.updateCustomer(currentSelected.id, request)
            }

            result.fold(
                onSuccess = {
                    _successMessage.value = if (currentSelected == null) "Berhasil menambah pelanggan" else "Berhasil memperbarui pelanggan"
                    closeDialog()
                    loadCustomers()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Terjadi kesalahan saat menyimpan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun deleteCustomer(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.deleteCustomer(id)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menghapus pelanggan"
                    closeDeleteConfirm()
                    loadCustomers()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menghapus pelanggan"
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
