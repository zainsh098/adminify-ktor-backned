package com.zain.api.service

import com.sendgrid.Method
import com.sendgrid.Request
import com.sendgrid.SendGrid
import com.sendgrid.helpers.mail.Mail
import com.sendgrid.helpers.mail.objects.Email
import com.sendgrid.helpers.mail.objects.Personalization
import io.github.cdimascio.dotenv.dotenv
import kotlinx.io.IOException

object EmailService {
    private val dotenv = dotenv()
    private val apiKey: String = dotenv["SEND_GRID_API"] ?: error("SendGrid Api is invalid or not set")

    private val fromAddress: String = dotenv["EMAIL"] ?: error("Email is not set or some other issue is caused")


    fun passwordResetEmail(to: String, otp: String) {
        val from = Email(fromAddress) // your verified sender
        val toEmail = Email(to)

        val mail = Mail()
        mail.from = from
        mail.templateId = "d-08be74dacb154d6eb250d0ecdd263428" // <-- your SendGrid dynamic template ID

        // Recipient
        val personalization = Personalization()
        personalization.addTo(toEmail)
        personalization.subject = "OTP Code for Reset Password (Adminify)"

        // Dynamic template data (variables from your HTML)
        personalization.addDynamicTemplateData("otp", otp)
        personalization.addDynamicTemplateData("unsubscribe", "https://yourapp.com/unsubscribe?user=123")
        personalization.addDynamicTemplateData("unsubscribe_preferences", "https://yourapp.com/preferences?user=123")

        mail.addPersonalization(personalization)

        val sg = SendGrid(apiKey)
        val request = Request()

        try {
            request.method = Method.POST
            request.endpoint = "mail/send"
            request.body = mail.build()
            val response = sg.api(request)

            println("Status: ${response.statusCode}")
            println("Body: ${response.body}")
            println("Headers: ${response.headers}")
        } catch (ex: IOException) {
            ex.printStackTrace()
        }
    }


}