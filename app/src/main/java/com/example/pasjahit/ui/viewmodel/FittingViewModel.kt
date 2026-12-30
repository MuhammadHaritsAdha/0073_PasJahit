package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.Fitting
import com.example.pasjahit.data.model.FittingRequest
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.Order
import com.example.pasjahit.data.remote.ApiClient
import com.example.pasjahit.data.repository.CustomerRepository
import com.example.pasjahit.data.repository.FittingRepository
import com.example.pasjahit.data.repository.GarmentModelRepository
import com.example.pasjahit.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FittingViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val fittingRepository = FittingRepository(apiService)
    private val orderRepository = OrderRepository(apiService)
    private val customerRepository = CustomerRepository(apiService)
    private val garmentModelRepository = GarmentModelRepository(apiService)

    private val _fittings = MutableStateFlow<List<Fitting>>(emptyList())
    val fittings: StateFlow<List<Fitting>> = _fittings.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _garmentModels = MutableStateFlow<List<GarmentModel>>(emptyList())
    val garmentModels: StateFlow<List<GarmentModel>> = _garmentModels.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow("Semua")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isDialogOpen = MutableStateFlow(false)
    val isDialogOpen: StateFlow<Boolean> = _isDialogOpen.asStateFlow()

    private val _selectedFitting = MutableStateFlow<Fitting?>(null)
    val selectedFitting: StateFlow<Fitting?> = _selectedFitting.asStateFlow()

    private val _deleteTargetFitting = MutableStateFlow<Fitting?>(null)
    val deleteTargetFitting: StateFlow<Fitting?> = _deleteTargetFitting.asStateFlow()

    init {
        loadFittings()
        loadOrdersForDropdown()
    }

    fun loadFittings() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val query = _searchQuery.value.ifBlank { null }
            val st = if (_selectedStatus.value == "Semua") null else _selectedStatus.value

            val result = fittingRepository.getFittings(query, st)
            result.fold(
                onSuccess = { list ->
                    _fittings.value = list
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memuat jadwal fitting"
                    _isLoading.value = false
                }
            )
        }
    }

    fun loadOrdersForDropdown() {
        viewModelScope.launch {
            launch {
                val custRes = customerRepository.getCustomers()
                custRes.onSuccess { _customers.value = it }
            }
            launch {
                val modRes = garmentModelRepository.getGarmentModels()
                modRes.onSuccess { _garmentModels.value = it }
            }
            val result = orderRepository.getOrders()
            result.onSuccess { _orders.value = it }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadFittings()
    }

    fun setStatusFilter(status: String) {
        _selectedStatus.value = status
        loadFittings()
    }

    fun openAddDialog() {
        _selectedFitting.value = null
        _isDialogOpen.value = true
        loadOrdersForDropdown()
    }

    fun openEditDialog(fitting: Fitting) {
        _selectedFitting.value = fitting
        _isDialogOpen.value = true
        loadOrdersForDropdown()
    }

    fun closeDialog() {
        _isDialogOpen.value = false
        _selectedFitting.value = null
    }

    fun openDeleteConfirm(fitting: Fitting) {
        _deleteTargetFitting.value = fitting
    }

    fun closeDeleteConfirm() {
        _deleteTargetFitting.value = null
    }

    fun saveFitting(orderId: String, fittingDate: String, status: String, notes: String?) {
        if (orderId.isBlank() || fittingDate.isBlank()) {
            _errorMessage.value = "Pesanan terkait dan tanggal fitting wajib diisi"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val request = FittingRequest(
                orderId = orderId,
                fittingDate = fittingDate,
                status = status,
                notes = notes?.ifBlank { null }
            )
            val current = _selectedFitting.value
            val result = if (current == null || current.id.isNullOrBlank()) {
                fittingRepository.createFitting(request)
            } else {
                fittingRepository.updateFitting(current.id, request)
            }

            result.fold(
                onSuccess = {
                    _successMessage.value = if (current == null) "Berhasil menambah jadwal fitting" else "Berhasil memperbarui jadwal fitting"
                    closeDialog()
                    loadFittings()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Terjadi kesalahan saat menyimpan jadwal fitting"
                    _isLoading.value = false
                }
            )
        }
    }

    fun deleteFitting(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = fittingRepository.deleteFitting(id)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menghapus jadwal fitting"
                    closeDeleteConfirm()
                    loadFittings()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menghapus jadwal fitting"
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
