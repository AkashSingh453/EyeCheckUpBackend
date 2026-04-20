package com.example.Helpers

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*

class TwilioOtpSender {
    val twilioClient = HttpClient(CIO) {
        install(Auth) {
            basic {
                credentials {
                    val accountSid = System.getenv("TWILIO_ACCOUNT_SID")
                    val authToken = System.getenv("TWILIO_AUTH_TOKEN") ?: "YOUR_AUTH_TOKEN"
                    BasicAuthCredentials(username = accountSid, password = authToken)
                }
                sendWithoutRequest { true }
            }
        }
    }
    suspend fun sendOtpSms(toPhoneNumber: String, otpCode: String): Boolean {
        val accountSid = System.getenv("TWILIO_ACCOUNT_SID")
        val twilioPhoneNumber = System.getenv("TWILIO_PHONE_NUMBER")

        return try {
            val response: HttpResponse = twilioClient.submitForm(
                url = "https://api.twilio.com/2010-04-01/Accounts/$accountSid/Messages.json",
                formParameters = parameters {
                    append("To", toPhoneNumber)
                    append("From", twilioPhoneNumber)
                    append("Body", "Your verification code is: $otpCode")
                }
            )
            println(response.status )
            // Return true if Twilio accepted the request (HTTP 201 Created)
            response.status == HttpStatusCode.Created
        } catch (e: Exception) {
            println("Twilio Error: ${e.message}")
            false
        }
    }
}