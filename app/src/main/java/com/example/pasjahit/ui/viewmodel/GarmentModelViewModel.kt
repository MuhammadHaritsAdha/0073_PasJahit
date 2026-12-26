package com.example.pasjahit.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.GarmentModelRequest
import com.example.pasjahit.data.remote.ApiClient
import com.example.pasjahit.data.repository.GarmentModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GarmentModelViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = ApiClient.createApiService(application)
    private val repository = GarmentModelRepository(apiService)

    private val _models = MutableStateFlow<List<GarmentModel>>(emptyList())
    val models: StateFlow<List<GarmentModel>> = _models.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isDialogOpen = MutableStateFlow(false)
    val isDialogOpen: StateFlow<Boolean> = _isDialogOpen.asStateFlow()

    private val _selectedModel = MutableStateFlow<GarmentModel?>(null)
    val selectedModel: StateFlow<GarmentModel?> = _selectedModel.asStateFlow()

    private val _deleteTargetModel = MutableStateFlow<GarmentModel?>(null)
    val deleteTargetModel: StateFlow<GarmentModel?> = _deleteTargetModel.asStateFlow()

    init {
        loadGarmentModels()
    }

    fun loadGarmentModels() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val query = _searchQuery.value.ifBlank { null }
            val cat = if (_selectedCategory.value == "Semua") null else _selectedCategory.value

            val result = repository.getGarmentModels(query, cat)
            result.fold(
                onSuccess = { list ->
                    _models.value = list
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal memuat katalog model"
                    _isLoading.value = false
                }
            )
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadGarmentModels()
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
        loadGarmentModels()
    }

    fun openAddDialog() {
        _selectedModel.value = null
        _isDialogOpen.value = true
    }

    fun openEditDialog(model: GarmentModel) {
        _selectedModel.value = model
        _isDialogOpen.value = true
    }

    fun closeDialog() {
        _isDialogOpen.value = false
        _selectedModel.value = null
    }

    fun openDeleteConfirm(model: GarmentModel) {
        _deleteTargetModel.value = model
    }

    fun closeDeleteConfirm() {
        _deleteTargetModel.value = null
    }

    fun saveGarmentModel(name: String, category: String, basePriceStr: String, description: String?, imageUrl: String?) {
        if (name.isBlank() || category.isBlank() || basePriceStr.isBlank()) {
            _errorMessage.value = "Nama, kategori, dan harga dasar wajib diisi"
            return
        }

        val basePrice = basePriceStr.toDoubleOrNull()
        if (basePrice == null || basePrice < 0) {
            _errorMessage.value = "Harga dasar tidak valid"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val request = GarmentModelRequest(
                name = name,
                category = category,
                basePrice = basePrice,
                description = description?.ifBlank { null },
                imageUrl = imageUrl?.ifBlank { null }
            )
            val current = _selectedModel.value
            val result = if (current == null || current.id.isNullOrBlank()) {
                repository.createGarmentModel(request)
            } else {
                repository.updateGarmentModel(current.id, request)
            }

            result.fold(
                onSuccess = {
                    _successMessage.value = if (current == null) "Berhasil menambah model pakaian" else "Berhasil memperbarui model pakaian"
                    closeDialog()
                    loadGarmentModels()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Terjadi kesalahan saat menyimpan model"
                    _isLoading.value = false
                }
            )
        }
    }

    fun deleteGarmentModel(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.deleteGarmentModel(id)
            result.fold(
                onSuccess = {
                    _successMessage.value = "Berhasil menghapus model pakaian"
                    closeDeleteConfirm()
                    loadGarmentModels()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal menghapus model pakaian"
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
