package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.Fitting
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

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val customerRepository = CustomerRepository(apiService)
    private val orderRepository = OrderRepository(apiService)
    private val fittingRepository = FittingRepository(apiService)
    private val garmentModelRepository = GarmentModelRepository(apiService)

    private val _orderCount = MutableStateFlow(0)
    val orderCount: StateFlow<Int> = _orderCount.asStateFlow()

    private val _fittingCount = MutableStateFlow(0)
    val fittingCount: StateFlow<Int> = _fittingCount.asStateFlow()

    private val _customerCount = MutableStateFlow(0)
    val customerCount: StateFlow<Int> = _customerCount.asStateFlow()

    private val _upcomingFittings = MutableStateFlow<List<Fitting>>(emptyList())
    val upcomingFittings: StateFlow<List<Fitting>> = _upcomingFittings.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _garmentModels = MutableStateFlow<List<GarmentModel>>(emptyList())
    val garmentModels: StateFlow<List<GarmentModel>> = _garmentModels.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadDashboardStats()
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            _isLoading.value = true
            launch {
                val custRes = customerRepository.getCustomers()
                custRes.onSuccess {
                    _customers.value = it
                    _customerCount.value = it.size
                }
            }
            launch {
                val modRes = garmentModelRepository.getGarmentModels()
                modRes.onSuccess { _garmentModels.value = it }
            }
            launch {
                val ordRes = orderRepository.getOrders()
                ordRes.onSuccess {
                    _orders.value = it
                    _orderCount.value = it.size
                }
            }
            launch {
                val fitRes = fittingRepository.getFittings(status = "TERJADWAL")
                fitRes.onSuccess { list ->
                    _upcomingFittings.value = list.take(3)
                    _fittingCount.value = list.size
                }
            }
            _isLoading.value = false
        }
    }
}
