package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.Order
import com.example.pasjahit.data.model.OrderRequest
import com.example.pasjahit.data.remote.ApiClient
import com.example.pasjahit.data.repository.CustomerRepository
import com.example.pasjahit.data.repository.GarmentModelRepository
import com.example.pasjahit.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val orderRepository = OrderRepository(apiService)
    private val customerRepository = CustomerRepository(apiService)
    private val garmentRepository = GarmentModelRepository(apiService)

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

    private val _selectedOrder = MutableStateFlow<Order?>(null)
    val selectedOrder: StateFlow<Order?> = _selectedOrder.asStateFlow()

    private val _deleteTargetOrder = MutableStateFlow<Order?>(null)
    val deleteTargetOrder: StateFlow<Order?> = _deleteTargetOrder.asStateFlow()

    init {
        loadOrders()
        loadFormOptions()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val query = _searchQuery.value.ifBlank { null }
            val st = if (_selectedStatus.value == "Semua") null else _selectedStatus.value

            val result = orderRepository.getOrders(query, st)
            result.fold(
                onSuccess = { list ->
                    _orders.value = list
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memuat daftar pesanan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun loadFormOptions() {
        viewModelScope.launch {
            val cResult = customerRepository.getCustomers()
            cResult.onSuccess { _customers.value = it }

            val gResult = garmentRepository.getGarmentModels()
            gResult.onSuccess { _garmentModels.value = it }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadOrders()
    }

    fun setStatusFilter(status: String) {
        _selectedStatus.value = status
        loadOrders()
    }

    fun openAddDialog() {
        _selectedOrder.value = null
        _isDialogOpen.value = true
        loadFormOptions()
    }

    fun openEditDialog(order: Order) {
        _selectedOrder.value = order
        _isDialogOpen.value = true
        loadFormOptions()
    }

    fun closeDialog() {
        _isDialogOpen.value = false
        _selectedOrder.value = null
    }

    fun openDeleteConfirm(order: Order) {
        _deleteTargetOrder.value = order
    }

    fun closeDeleteConfirm() {
        _deleteTargetOrder.value = null
    }

    fun saveOrder(
        customerId: String,
        modelId: String,
        chestStr: String,
        waistStr: String,
        hipStr: String,
        shoulderStr: String,
        lengthStr: String,
        priceStr: String,
        dueDate: String,
        status: String,
        notes: String?
    ) {
        if (customerId.isBlank() || modelId.isBlank() || dueDate.isBlank()) {
            _errorMessage.value = "Pelanggan, model, dan target selesai wajib diisi"
            return
        }

        val chest = chestStr.toDoubleOrNull() ?: 0.0
        val waist = waistStr.toDoubleOrNull() ?: 0.0
        val hip = hipStr.toDoubleOrNull() ?: 0.0
        val shoulder = shoulderStr.toDoubleOrNull() ?: 0.0
        val length = lengthStr.toDoubleOrNull() ?: 0.0
        val price = priceStr.toDoubleOrNull() ?: 0.0

        if (chest <= 0 || waist <= 0 || hip <= 0 || shoulder <= 0 || length <= 0 || price < 1000) {
            _errorMessage.value = "Pastikan ukuran tubuh > 0 dan harga minimal Rp 1.000"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val request = OrderRequest(
                customerId = customerId,
                modelId = modelId,
                chest = chest,
                waist = waist,
                hip = hip,
                shoulder = shoulder,
                length = length,
                price = price,
                dueDate = dueDate,
                status = status,
                notes = notes?.ifBlank { null }
            )

            val current = _selectedOrder.value
            val result = if (current == null || current.id.isNullOrBlank()) {
                orderRepository.createOrder(request)
            } else {
                orderRepository.updateOrder(current.id, request)
            }

            result.fold(
                onSuccess = {
                    _successMessage.value = if (current == null) "Berhasil menambah pesanan" else "Berhasil memperbarui pesanan"
                    closeDialog()
                    loadOrders()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Terjadi kesalahan saat menyimpan pesanan"
                    _isLoading.value = false
                }
            )
        }
    }

    fun deleteOrder(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = orderRepository.deleteOrder(id)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menghapus pesanan"
                    closeDeleteConfirm()
                    loadOrders()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menghapus pesanan"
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
