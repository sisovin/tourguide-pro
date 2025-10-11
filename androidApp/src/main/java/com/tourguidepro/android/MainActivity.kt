package com.tourguidepro.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.tourguidepro.android.tours.TourListScreen
import com.tourguidepro.android.tours.TourDetailScreen
import com.tourguidepro.android.booking.BookingScreen
import com.tourguidepro.shared.models.Tour

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TourGuideProApp()
                }
            }
        }
    }
}

sealed class Screen {
    object TourList : Screen()
    data class TourDetail(val tour: Tour) : Screen()
    data class Booking(val tour: Tour) : Screen()
}

@Composable
fun TourGuideProApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.TourList) }

    when (val screen = currentScreen) {
        is Screen.TourList -> {
            TourListScreen(
                onTourClick = { tour ->
                    currentScreen = Screen.TourDetail(tour)
                }
            )
        }
        is Screen.TourDetail -> {
            TourDetailScreen(
                tour = screen.tour,
                onBackClick = {
                    currentScreen = Screen.TourList
                },
                onBookClick = { tour ->
                    currentScreen = Screen.Booking(tour)
                }
            )
        }
        is Screen.Booking -> {
            BookingScreen(
                tour = screen.tour,
                onBackClick = {
                    currentScreen = Screen.TourDetail(screen.tour)
                },
                onBookingComplete = {
                    // Reset to tour list after successful booking
                    currentScreen = Screen.TourList
                }
            )
        }
    }
}
