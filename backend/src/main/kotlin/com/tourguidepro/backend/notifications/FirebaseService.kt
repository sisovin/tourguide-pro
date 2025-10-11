package com.tourguidepro.backend.notifications

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification
import java.io.FileInputStream

class FirebaseService(serviceAccountKeyPath: String) {

    private val isInitialized: Boolean

    init {
        isInitialized = if (serviceAccountKeyPath.isNotBlank()) {
            try {
                val file = java.io.File(serviceAccountKeyPath)
                if (file.exists()) {
                    if (FirebaseApp.getApps().isEmpty()) {
                        val options = FirebaseOptions.builder()
                            .setCredentials(com.google.auth.oauth2.GoogleCredentials.fromStream(FileInputStream(serviceAccountKeyPath)))
                            .build()
                        FirebaseApp.initializeApp(options)
                    }
                    true
                } else {
                    println("Warning: Firebase service account key file not found: $serviceAccountKeyPath")
                    false
                }
            } catch (e: Exception) {
                println("Warning: Failed to initialize Firebase: ${e.message}")
                false
            }
        } else {
            println("Warning: Firebase service account key path not provided")
            false
        }
    }

    fun sendNotification(token: String, title: String, body: String, data: Map<String, String> = emptyMap()) {
        if (!isInitialized) {
            println("Firebase is not initialized. Notification not sent.")
            return
        }

        val message = Message.builder()
            .setToken(token)
            .setNotification(Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build())
            .putAllData(data)
            .build()

        val response = FirebaseMessaging.getInstance().send(message)
        println("Successfully sent message: $response")
    }

    fun sendNotificationToTopic(topic: String, title: String, body: String, data: Map<String, String> = emptyMap()) {
        if (!isInitialized) {
            println("Firebase is not initialized. Notification not sent.")
            return
        }

        val message = Message.builder()
            .setTopic(topic)
            .setNotification(Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build())
            .putAllData(data)
            .build()

        val response = FirebaseMessaging.getInstance().send(message)
        println("Successfully sent message to topic: $response")
    }
}
