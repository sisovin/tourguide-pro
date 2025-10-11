package com.tourguidepro.android.tours

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourguidepro.shared.api.ApiClient
import com.tourguidepro.shared.models.Tour
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TourViewModel : ViewModel() {
    private val apiClient = ApiClient("http://10.0.2.2:8080") // Android emulator localhost

    private val _tours = MutableStateFlow<List<Tour>>(emptyList())
    val tours: StateFlow<List<Tour>> = _tours

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _locationFilter = MutableStateFlow("")
    val locationFilter: StateFlow<String> = _locationFilter

    init {
        loadTours()
    }

    fun loadTours() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val toursList = apiClient.getTours(
                    search = _searchQuery.value.takeIf { it.isNotBlank() },
                    location = _locationFilter.value.takeIf { it.isNotBlank() }
                )
                _tours.value = toursList
            } catch (e: Exception) {
                _error.value = "Failed to load tours: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        loadTours()
    }

    fun updateLocationFilter(location: String) {
        _locationFilter.value = location
        loadTours()
    }
}
