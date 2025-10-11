package com.tourguide.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourguide.shared.models.Tour
import com.tourguide.shared.services.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GuideDashboardViewModel : ViewModel() {

    private val apiService = ApiService()

    private val _tours = MutableStateFlow<List<Tour>>(emptyList())
    val tours: StateFlow<List<Tour>> = _tours

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadGuideTours() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val guideTours = apiService.getGuideTours()
                _tours.value = guideTours

            } catch (e: Exception) {
                _error.value = "Failed to load tours: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleTourStatus(tourId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            try {
                apiService.updateTour(tourId, mapOf("isActive" to (!currentStatus).toString()))

                // Refresh the tours list
                loadGuideTours()

            } catch (e: Exception) {
                _error.value = "Failed to update tour status: ${e.localizedMessage}"
            }
        }
    }

    fun deleteTour(tourId: String) {
        viewModelScope.launch {
            try {
                apiService.deleteTour(tourId)

                // Refresh the tours list
                loadGuideTours()

            } catch (e: Exception) {
                _error.value = "Failed to delete tour: ${e.localizedMessage}"
            }
        }
    }
}
