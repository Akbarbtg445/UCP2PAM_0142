package com.example.ucppam2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam2.data.model.HewanDto
import com.example.ucppam2.data.model.HewanRequest
import com.example.ucppam2.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HewanListState {
    data object Loading : HewanListState
    data class Success(val list: List<HewanDto>) : HewanListState
    data class Error(val message: String) : HewanListState
}

sealed interface HewanDetailState {
    data object Idle : HewanDetailState
    data object Loading : HewanDetailState
    data class Success(val hewan: HewanDto) : HewanDetailState
    data class Error(val message: String) : HewanDetailState
}

sealed interface OperationState {
    data object Idle : OperationState
    data object Loading : OperationState
    data class Success(val message: String) : OperationState
    data class Error(val message: String) : OperationState
}

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private var allHewanCache: List<HewanDto> = emptyList()

    private val _listState = MutableStateFlow<HewanListState>(HewanListState.Loading)
    val listState: StateFlow<HewanListState> = _listState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _detailState = MutableStateFlow<HewanDetailState>(HewanDetailState.Idle)
    val detailState: StateFlow<HewanDetailState> = _detailState.asStateFlow()

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _listState.value = HewanListState.Loading
            repository.getAllHewan()
                .onSuccess { data ->
                    allHewanCache = data
                    applySearchFilter(_searchQuery.value)
                }
                .onFailure { err ->
                    _listState.value = HewanListState.Error(err.message ?: "Gagal memuat data")
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applySearchFilter(query)
    }

    private fun applySearchFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allHewanCache
        } else {
            allHewanCache.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.jenis.contains(query, ignoreCase = true) ||
                        it.status.contains(query, ignoreCase = true)
            }
        }
        _listState.value = HewanListState.Success(filtered)
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _detailState.value = HewanDetailState.Loading
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _detailState.value = HewanDetailState.Success(hewan)
                }
                .onFailure { err ->
                    _detailState.value = HewanDetailState.Error(err.message ?: "Data tidak ditemukan")
                }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _operationState.value = OperationState.Error("Nama, jenis, dan harga valid wajib diisi.")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = harga,
            status = status
        )
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            repository.createHewan(request)
                .onSuccess { msg ->
                    _operationState.value = OperationState.Success(msg)
                    loadAllHewan()
                }
                .onFailure { err ->
                    _operationState.value = OperationState.Error(err.message ?: "Gagal menambah data")
                }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _operationState.value = OperationState.Error("Nama, jenis, dan harga valid wajib diisi.")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = harga,
            status = status
        )
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            repository.updateHewan(id, request)
                .onSuccess { msg ->
                    _operationState.value = OperationState.Success(msg)
                    loadAllHewan()
                }
                .onFailure { err ->
                    _operationState.value = OperationState.Error(err.message ?: "Gagal memperbarui data")
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            repository.deleteHewan(id)
                .onSuccess { msg ->
                    _operationState.value = OperationState.Success(msg)
                    loadAllHewan()
                }
                .onFailure { err ->
                    _operationState.value = OperationState.Error(err.message ?: "Gagal menghapus data")
                }
        }
    }

    fun resetOperationState() {
        _operationState.value = OperationState.Idle
    }

    fun resetDetailState() {
        _detailState.value = HewanDetailState.Idle
    }

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(repository) as T
                }
            }
    }
}