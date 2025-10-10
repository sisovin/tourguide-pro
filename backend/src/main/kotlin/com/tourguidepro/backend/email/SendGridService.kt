package com.tourguidepro.backend.email

import com.sendgrid.Method
import com.sendgrid.Request
import com.sendgrid.SendGrid
import com.sendgrid.helpers.mail.Mail
import com.sendgrid.helpers.mail.objects.Content
import com.sendgrid.helpers.mail.objects.Email

class SendGridService(private val apiKey: String) {
    private val sendGrid = SendGrid(apiKey)

    fun sendEmail(to: String, subject: String, htmlContent: String, from: String = "noreply@tourguidepro.com") {
        val fromEmail = Email(from)
        val toEmail = Email(to)
        val content = Content("text/html", htmlContent)
        val mail = Mail(fromEmail, subject, toEmail, content)

        val request = Request()
        request.method = Method.POST
        request.endpoint = "mail/send"
        request.body = mail.build()

        val response = sendGrid.api(request)
        if (response.statusCode in 200..299) {
            println("Email sent successfully to $to")
        } else {
            println("Failed to send email: ${response.statusCode}")
        }
    }

    fun sendBookingConfirmation(to: String, tourName: String, bookingDate: String) {
        val subject = "Booking Confirmation - TourGuide Pro"
        val htmlContent = """
            <html>
            <body>
                <h2>Booking Confirmed!</h2>
                <p>Thank you for booking with TourGuide Pro.</p>
                <p><strong>Tour:</strong> $tourName</p>
                <p><strong>Date:</strong> $bookingDate</p>
                <p>We look forward to seeing you!</p>
            </body>
            </html>
        """.trimIndent()

        sendEmail(to, subject, htmlContent)
    }

    fun sendWelcomeEmail(to: String, userName: String) {
        val subject = "Welcome to TourGuide Pro!"
        val htmlContent = """
            <html>
            <body>
                <h2>Welcome, $userName!</h2>
                <p>Thank you for joining TourGuide Pro.</p>
                <p>Start exploring amazing tours and experiences.</p>
            </body>
            </html>
        """.trimIndent()

        sendEmail(to, subject, htmlContent)
    }
}
