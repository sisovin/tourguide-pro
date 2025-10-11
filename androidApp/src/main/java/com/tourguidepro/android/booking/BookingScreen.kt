package com.tourguidepro.android.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tourguidepro.shared.models.Tour
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    tour: Tour,
    onBackClick: () -> Unit,
    onBookingComplete: () -> Unit,
    viewModel: BookingViewModel = viewModel()
) {
    val currentStep by viewModel.currentStep.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val booking by viewModel.booking.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Tour") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Progress indicator
            LinearProgressIndicator(
                progress = currentStep / 3f,
                modifier = Modifier.fillMaxWidth()
            )

            // Step indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepIndicator("Details", currentStep >= 1)
                StepIndicator("Payment", currentStep >= 2)
                StepIndicator("Confirm", currentStep >= 3)
            }

            // Tour summary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tour.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tour.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = "$${tour.price}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Step content
            when (currentStep) {
                1 -> BookingDetailsStep(
                    selectedDate = selectedDate,
                    notes = notes,
                    onDateChange = { viewModel.updateSelectedDate(it) },
                    onNotesChange = { viewModel.updateNotes(it) },
                    onNext = { viewModel.nextStep() },
                    canProceed = selectedDate.isNotBlank()
                )
                2 -> PaymentStep(
                    tour = tour,
                    onPrevious = { viewModel.previousStep() },
                    onPaymentComplete = {
                        // For demo purposes, simulate payment success
                        viewModel.nextStep()
                    }
                )
                3 -> ConfirmationStep(
                    tour = tour,
                    selectedDate = selectedDate,
                    notes = notes,
                    booking = booking,
                    isLoading = isLoading,
                    error = error,
                    onConfirm = {
                        // In a real app, you'd get the auth token from a secure storage
                        val token = "demo-token" // TODO: Get from auth system
                        viewModel.createBooking(tour.id, token)
                    },
                    onComplete = onBookingComplete
                )
            }
        }
    }
}

@Composable
fun StepIndicator(label: String, isActive: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isActive) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = Color.Gray
                ) {
                    Box(modifier = Modifier.size(32.dp))
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailsStep(
    selectedDate: String,
    notes: String,
    onDateChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onNext: () -> Unit,
    canProceed: Boolean
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Booking Details",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = selectedDate,
            onValueChange = onDateChange,
            label = { Text("Select Date") },
            placeholder = { Text("YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            label = { Text("Special Requests (Optional)") },
            placeholder = { Text("Any special requirements...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            enabled = canProceed,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue to Payment")
        }
    }
}

@Composable
fun PaymentStep(
    tour: Tour,
    onPrevious: () -> Unit,
    onPaymentComplete: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Payment Information",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Demo payment notice
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF3CD)
            )
        ) {
            Row(modifier = Modifier.padding(16.dp)) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = Color(0xFF856404)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "This is a demo application. No real payment will be processed.",
                    color = Color(0xFF856404),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Price summary
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tour Price")
                    Text("$${tour.price}")
                }
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Total",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "$${tour.price}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f)
            ) {
                Text("Back")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = onPaymentComplete,
                modifier = Modifier.weight(1f)
            ) {
                Text("Complete Payment")
            }
        }
    }
}

@Composable
fun ConfirmationStep(
    tour: Tour,
    selectedDate: String,
    notes: String,
    booking: com.tourguidepro.shared.models.Booking?,
    isLoading: Boolean,
    error: String?,
    onConfirm: () -> Unit,
    onComplete: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Review & Confirm",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (booking != null) {
            // Success state
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFD4EDDA)
                )
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF155724)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Booking Confirmed!",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF155724)
                        )
                        Text(
                            text = "Your booking has been successfully created.",
                            color = Color(0xFF155724)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Tours")
            }
        } else {
            // Review state
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tour: ${tour.title}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Location: ${tour.location}")
                    Text(text = "Date: $selectedDate")
                    if (notes.isNotBlank()) {
                        Text(text = "Notes: $notes")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Total: $${tour.price}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            if (error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF8D7DA)
                    )
                ) {
                    Text(
                        text = error,
                        color = Color(0xFF721C24),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Creating Booking...")
                } else {
                    Text("Confirm Booking")
                }
            }
        }
    }
}
