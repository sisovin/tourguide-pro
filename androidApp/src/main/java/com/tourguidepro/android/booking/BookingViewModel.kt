package com.tourguidepro.android.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourguidepro.shared.api.ApiClient
import com.tourguidepro.shared.models.Booking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {
    private val apiClient = ApiClient("http://10.0.2.2:8080") // Android emulator localhost

    private val _booking = MutableStateFlow<Booking?>(null)
    val booking: StateFlow<Booking?> = _booking

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _currentStep = MutableStateFlow(1)
    val currentStep: StateFlow<Int> = _currentStep

    // Booking form data
    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes

    fun updateSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun updateNotes(notes: String) {
        _notes.value = notes
    }

    fun nextStep() {
        if (_currentStep.value < 3) {
            _currentStep.value = _currentStep.value + 1
        }
    }

    fun previousStep() {
        if (_currentStep.value > 1) {
            _currentStep.value = _currentStep.value - 1
        }
    }

    fun createBooking(tourId: String, token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val bookingResult = apiClient.createBooking(
                    tourId = tourId,
                    date = _selectedDate.value,
                    notes = _notes.value.takeIf { it.isNotBlank() },
                    token = token
                )
                _booking.value = bookingResult
                _currentStep.value = 3 // Move to confirmation
            } catch (e: Exception) {
                _error.value = "Failed to create booking: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun reset() {
        _booking.value = null
        _currentStep.value = 1
        _selectedDate.value = ""
        _notes.value = ""
        _error.value = null
    }
}
