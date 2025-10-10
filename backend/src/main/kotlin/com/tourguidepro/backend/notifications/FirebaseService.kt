package com.tourguidepro.backend.notifications

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification
import java.io.FileInputStream

class FirebaseService(serviceAccountKeyPath: String) {

    init {
        if (FirebaseApp.getApps().isEmpty()) {
            val options = FirebaseOptions.builder()
                .setCredentials(com.google.auth.oauth2.GoogleCredentials.fromStream(FileInputStream(serviceAccountKeyPath)))
                .build()
            FirebaseApp.initializeApp(options)
        }
    }

    fun sendNotification(token: String, title: String, body: String, data: Map<String, String> = emptyMap()) {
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
