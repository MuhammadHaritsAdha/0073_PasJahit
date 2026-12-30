package com.example.pasjahit.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasjahit.data.local.LocalFileRepository
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.LocalFileItem
import com.example.pasjahit.data.model.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class LocalFileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalFileRepository(application)

    private val _files = MutableStateFlow<List<LocalFileItem>>(emptyList())
    val files: StateFlow<List<LocalFileItem>> = _files.asStateFlow()

    private val _selectedFileItem = MutableStateFlow<LocalFileItem?>(null)
    val selectedFileItem: StateFlow<LocalFileItem?> = _selectedFileItem.asStateFlow()

    private val _rawContent = MutableStateFlow<String?>(null)
    val rawContent: StateFlow<String?> = _rawContent.asStateFlow()

    private val _csvRows = MutableStateFlow<List<List<String>>>(emptyList())
    val csvRows: StateFlow<List<List<String>>> = _csvRows.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _deleteTargetFile = MutableStateFlow<LocalFileItem?>(null)
    val deleteTargetFile: StateFlow<LocalFileItem?> = _deleteTargetFile.asStateFlow()

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch {
            _isLoading.value = true
            val list = repository.listExportedFiles()
            _files.value = list
            _isLoading.value = false
        }
    }

    fun openFile(item: LocalFileItem) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _selectedFileItem.value = item

            val result = repository.readFileContent(item.file)
            result.fold(
                onSuccess = { content ->
                    if (item.extension == "csv") {
                        _rawContent.value = null
                        _csvRows.value = parseCsvContent(content)
                    } else {
                        _rawContent.value = content
                        _csvRows.value = emptyList()
                    }
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal membaca file"
                    _isLoading.value = false
                }
            )
        }
    }

    fun closeViewer() {
        _selectedFileItem.value = null
        _rawContent.value = null
        _csvRows.value = emptyList()
    }

    fun openDeleteConfirm(item: LocalFileItem) {
        _deleteTargetFile.value = item
    }

    fun closeDeleteConfirm() {
        _deleteTargetFile.value = null
    }

    fun deleteFile(item: LocalFileItem) {
        viewModelScope.launch {
            _isLoading.value = true
            val deleted = repository.deleteFile(item.file)
            if (deleted) {
                _successMessage.value = "Berhasil menghapus file"
                if (_selectedFileItem.value?.path == item.path) {
                    closeViewer()
                }
                closeDeleteConfirm()
                loadFiles()
            } else {
                _errorMessage.value = "Gagal menghapus file"
                _isLoading.value = false
            }
        }
    }

    fun exportOrderNota(order: Order, customerName: String?, modelName: String?, formatCsv: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = if (formatCsv) {
                repository.exportOrderNotaCsv(order, customerName, modelName)
            } else {
                repository.exportOrderNotaTxt(order, customerName, modelName)
            }
            result.fold(
                onSuccess = { file ->
                    _successMessage.value = "Berhasil menyimpan: ${file.name}"
                    _isLoading.value = false
                    loadFiles()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal mengekspor nota"
                    _isLoading.value = false
                }
            )
        }
    }

    fun exportOrdersRecap(orders: List<Order>, customers: List<Customer>, models: List<GarmentModel>, formatCsv: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = if (formatCsv) {
                repository.exportOrdersRecapCsv(orders, customers, models)
            } else {
                repository.exportOrdersRecapTxt(orders, customers, models)
            }
            result.fold(
                onSuccess = { file ->
                    _successMessage.value = "Berhasil menyimpan: ${file.name}"
                    _isLoading.value = false
                    loadFiles()
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Gagal mengekspor rekap"
                    _isLoading.value = false
                }
            )
        }
    }

    fun importFileFromUri(uri: Uri, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            withContext(Dispatchers.IO) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val originalName = getFileNameFromUri(context, uri) ?: "pasjahit_import_${System.currentTimeMillis()}.txt"
                        val ext = originalName.substringAfterLast('.', "").lowercase()
                        if (ext != "txt" && ext != "csv") {
                            withContext(Dispatchers.Main) {
                                _errorMessage.value = "Format file tidak didukung (.txt / .csv sahaja)"
                                _isLoading.value = false
                            }
                            return@withContext
                        }

                        val exportDir = File(context.filesDir, "exports")
                        if (!exportDir.exists()) {
                            exportDir.mkdirs()
                        }

                        val destFile = File(exportDir, originalName)
                        destFile.outputStream().use { output ->
                            inputStream.copyTo(output)
                        }

                        withContext(Dispatchers.Main) {
                            _successMessage.value = "Berhasil mengimpor: $originalName"
                            loadFiles()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _errorMessage.value = "Gagal membuka file"
                            _isLoading.value = false
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        _errorMessage.value = e.localizedMessage ?: "Gagal mengimpor file"
                        _isLoading.value = false
                    }
                }
            }
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) name = it.getString(index)
                }
            }
        }
        if (name == null) {
            name = uri.path?.substringAfterLast('/')
        }
        return name
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun parseCsvContent(content: String): List<List<String>> {
        val result = mutableListOf<List<String>>()
        val lines = content.lines()
        for (line in lines) {
            if (line.isBlank()) continue
            val tokens = mutableListOf<String>()
            var sb = StringBuilder()
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                val c = line[i]
                if (c == '"') {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                } else if (c == ',' && !inQuotes) {
                    tokens.add(sb.toString())
                    sb = StringBuilder()
                } else {
                    sb.append(c)
                }
                i++
            }
            tokens.add(sb.toString())
            result.add(tokens)
        }
        return result
    }
}
