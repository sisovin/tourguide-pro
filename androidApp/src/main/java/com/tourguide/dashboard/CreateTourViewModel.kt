package com.tourguide.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourguide.shared.services.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CreateTourViewModel : ViewModel() {

    private val apiService = ApiService()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _tourCreated = MutableStateFlow(false)
    val tourCreated: StateFlow<Boolean> = _tourCreated

    fun createTour(tourData: Map<String, Any>) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _tourCreated.value = false

                apiService.createTour(tourData)

                _tourCreated.value = true

            } catch (e: Exception) {
                _error.value = "Failed to create tour: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
