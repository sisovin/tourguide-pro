package com.tourguidepro.backend.notifications

import com.sendgrid.Method
import com.sendgrid.Request
import com.sendgrid.Response
import com.sendgrid.SendGrid
import com.sendgrid.helpers.mail.Mail
import com.sendgrid.helpers.mail.objects.Content
import com.sendgrid.helpers.mail.objects.Email
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

/**
 * Email notification service using SendGrid
 */
class EmailNotificationService(
    private val sendGridApiKey: String,
    private val fromEmail: String = "noreply@tourguidepro.com",
    private val fromName: String = "TourGuide Pro"
) {
    private val logger = LoggerFactory.getLogger(EmailNotificationService::class.java)
    private val sendGrid = SendGrid(sendGridApiKey)

    /**
     * Send booking confirmation email
     */
    suspend fun sendBookingConfirmation(
        toEmail: String,
        toName: String,
        bookingDetails: BookingDetails
    ): Boolean {
        val subject = "Booking Confirmation - TourGuide Pro"
        val htmlContent = createBookingConfirmationHtml(bookingDetails, toName)

        return sendEmail(toEmail, subject, htmlContent)
    }

    /**
     * Send booking reminder email
     */
    suspend fun sendBookingReminder(
        toEmail: String,
        toName: String,
        bookingDetails: BookingDetails
    ): Boolean {
        val subject = "Tour Reminder - TourGuide Pro"
        val htmlContent = createBookingReminderHtml(bookingDetails, toName)

        return sendEmail(toEmail, subject, htmlContent)
    }

    /**
     * Send tour guide notification for new booking
     */
    suspend fun sendGuideBookingNotification(
        guideEmail: String,
        guideName: String,
        bookingDetails: BookingDetails
    ): Boolean {
        val subject = "New Booking - TourGuide Pro"
        val htmlContent = createGuideBookingNotificationHtml(bookingDetails, guideName)

        return sendEmail(guideEmail, subject, htmlContent)
    }

    /**
     * Send tour approval/rejection notification to guide
     */
    suspend fun sendTourStatusNotification(
        guideEmail: String,
        guideName: String,
        tourTitle: String,
        approved: Boolean,
        reason: String? = null
    ): Boolean {
        val subject = if (approved) "Tour Approved - TourGuide Pro" else "Tour Requires Changes - TourGuide Pro"
        val htmlContent = createTourStatusNotificationHtml(tourTitle, approved, reason, guideName)

        return sendEmail(guideEmail, subject, htmlContent)
    }

    /**
     * Send welcome email to new users
     */
    suspend fun sendWelcomeEmail(
        toEmail: String,
        toName: String,
        userType: String
    ): Boolean {
        val subject = "Welcome to TourGuide Pro!"
        val htmlContent = createWelcomeEmailHtml(toName, userType)

        return sendEmail(toEmail, subject, htmlContent)
    }

    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(
        toEmail: String,
        toName: String,
        resetToken: String
    ): Boolean {
        val subject = "Password Reset - TourGuide Pro"
        val htmlContent = createPasswordResetHtml(toName, resetToken)

        return sendEmail(toEmail, subject, htmlContent)
    }

    private suspend fun sendEmail(
        toEmail: String,
        subject: String,
        htmlContent: String
    ): Boolean {
        return try {
            val from = Email(fromEmail, fromName)
            val to = Email(toEmail)
            val content = Content("text/html", htmlContent)
            val mail = Mail(from, subject, to, content)

            val request = Request()
            request.method = Method.POST
            request.endpoint = "mail/send"
            request.body = mail.build()

            val response: Response = sendGrid.api(request)

            val success = response.statusCode in 200..299
            if (success) {
                logger.info("Email sent successfully to $toEmail")
            } else {
                logger.error("Failed to send email to $toEmail: ${response.statusCode} - ${response.body}")
            }

            success
        } catch (e: Exception) {
            logger.error("Error sending email to $toEmail", e)
            false
        }
    }

    private fun createBookingConfirmationHtml(bookingDetails: BookingDetails, userName: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Booking Confirmation</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: #2563eb;">Booking Confirmed!</h1>
                    <p>Hi $userName,</p>
                    <p>Your booking has been confirmed. Here are the details:</p>

                    <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <h3>${bookingDetails.tourTitle}</h3>
                        <p><strong>Date:</strong> ${bookingDetails.date}</p>
                        <p><strong>Time:</strong> ${bookingDetails.time}</p>
                        <p><strong>Location:</strong> ${bookingDetails.location}</p>
                        <p><strong>Guide:</strong> ${bookingDetails.guideName}</p>
                        <p><strong>Participants:</strong> ${bookingDetails.participants}</p>
                        <p><strong>Total Amount:</strong> $${bookingDetails.totalAmount}</p>
                    </div>

                    <p>Please arrive 15 minutes early. Don't forget to bring:</p>
                    <ul>
                        <li>Valid ID</li>
                        <li>Comfortable walking shoes</li>
                        <li>Weather-appropriate clothing</li>
                    </ul>

                    <p>If you need to make changes or cancel, please contact us at least 24 hours in advance.</p>

                    <p>Happy touring!</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun createBookingReminderHtml(bookingDetails: BookingDetails, userName: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Tour Reminder</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: #2563eb;">Tour Reminder</h1>
                    <p>Hi $userName,</p>
                    <p>This is a friendly reminder about your upcoming tour:</p>

                    <div style="background: #fef3c7; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <h3>${bookingDetails.tourTitle}</h3>
                        <p><strong>Date:</strong> ${bookingDetails.date}</p>
                        <p><strong>Time:</strong> ${bookingDetails.time}</p>
                        <p><strong>Location:</strong> ${bookingDetails.location}</p>
                        <p><strong>Guide:</strong> ${bookingDetails.guideName}</p>
                    </div>

                    <p>We can't wait to show you around!</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun createGuideBookingNotificationHtml(bookingDetails: BookingDetails, guideName: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>New Booking</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: #2563eb;">New Booking!</h1>
                    <p>Hi $guideName,</p>
                    <p>You have a new booking for your tour:</p>

                    <div style="background: #f0f9ff; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <h3>${bookingDetails.tourTitle}</h3>
                        <p><strong>Date:</strong> ${bookingDetails.date}</p>
                        <p><strong>Time:</strong> ${bookingDetails.time}</p>
                        <p><strong>Participants:</strong> ${bookingDetails.participants}</p>
                        <p><strong>Customer:</strong> ${bookingDetails.customerName}</p>
                        <p><strong>Contact:</strong> ${bookingDetails.customerEmail}</p>
                    </div>

                    <p>Please check your dashboard for full booking details and prepare for the tour.</p>

                    <p>Best regards,</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun createTourStatusNotificationHtml(
        tourTitle: String,
        approved: Boolean,
        reason: String?,
        guideName: String
    ): String {
        val status = if (approved) "approved" else "requires changes"
        val color = if (approved) "#16a34a" else "#dc2626"

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Tour Status Update</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: $color;">Tour $status</h1>
                    <p>Hi $guideName,</p>

                    <div style="background: ${if (approved) "#f0fdf4" else "#fef2f2"}; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <h3>$tourTitle</h3>
                        <p>Your tour has been <strong>${if (approved) "approved" else "sent back for changes"}</strong>.</p>
                        ${if (!approved && reason != null) "<p><strong>Reason:</strong> $reason</p>" else ""}
                    </div>

                    ${if (approved) """
                        <p>Congratulations! Your tour is now live and available for booking.</p>
                    """ else """
                        <p>Please make the requested changes and resubmit your tour for approval.</p>
                    """}

                    <p>Best regards,</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun createWelcomeEmailHtml(userName: String, userType: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Welcome to TourGuide Pro</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: #2563eb;">Welcome to TourGuide Pro!</h1>
                    <p>Hi $userName,</p>
                    <p>Welcome to TourGuide Pro! We're excited to have you join our community of ${if (userType == "GUIDE") "tour guides" else "travelers"}.</p>

                    ${if (userType == "GUIDE") """
                        <div style="background: #f0f9ff; padding: 20px; border-radius: 8px; margin: 20px 0;">
                            <h3>Getting Started as a Guide</h3>
                            <ul>
                                <li>Complete your profile</li>
                                <li>Create your first tour</li>
                                <li>Set up your payment information</li>
                                <li>Start earning from your tours</li>
                            </ul>
                        </div>
                    """ else """
                        <div style="background: #f0f9ff; padding: 20px; border-radius: 8px; margin: 20px 0;">
                            <h3>Start Exploring</h3>
                            <ul>
                                <li>Browse available tours</li>
                                <li>Book your first adventure</li>
                                <li>Leave reviews for guides</li>
                                <li>Discover new destinations</li>
                            </ul>
                        </div>
                    """}

                    <p>If you have any questions, feel free to reach out to our support team.</p>

                    <p>Happy exploring!</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun createPasswordResetHtml(userName: String, resetToken: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Password Reset</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1 style="color: #2563eb;">Password Reset</h1>
                    <p>Hi $userName,</p>
                    <p>You requested a password reset for your TourGuide Pro account.</p>

                    <div style="background: #fef3c7; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <p><strong>Reset Token:</strong> $resetToken</p>
                        <p>This token will expire in 1 hour.</p>
                    </div>

                    <p>If you didn't request this reset, please ignore this email.</p>

                    <p>Best regards,</p>
                    <p>The TourGuide Pro Team</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}

/**
 * Booking details for email templates
 */
@Serializable
data class BookingDetails(
    val tourTitle: String,
    val date: String,
    val time: String,
    val location: String,
    val guideName: String,
    val customerName: String,
    val customerEmail: String,
    val participants: Int,
    val totalAmount: String
)
