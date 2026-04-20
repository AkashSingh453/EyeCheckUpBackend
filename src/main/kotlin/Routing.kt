package com.example

import com.example.Auths.JWTConfig
import com.example.Auths.generateToken
import com.example.Helpers.OTP_Helper
import com.example.Helpers.TwilioOtpSender
import io.ktor.client.plugins.auth.Auth
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.request.receiveNullable
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

fun Application.configureRouting(config: JWTConfig) {
    routing {
        Login(config)
        authenticate ("jwt-auth"){
            get("/get") {
                call.respond(HttpStatusCode.OK , "Successfully authenticated")
            }
        }
        get("/") {
            call.respond(HttpStatusCode.OK , "reached")
        }
    }
}

fun Routing.Login(config: JWTConfig){
    val twiliohelper = TwilioOtpSender()
    val otphelper = OTP_Helper()
    post("/login") {
        println("requested login")
        val phonenumber = call.receiveNullable<PhoneNumber>() ?: PhoneNumber("+917739361430")
        println(phonenumber.phoneNumber)
        val otp = otphelper.generateSecureCode()
        try {
            val sender = twiliohelper.sendOtpSms(phonenumber.phoneNumber , otp)
            if (sender == true){
                otphelper.saveCode(phonenumber.phoneNumber, otp)
                println("otp Sent to $phonenumber")
            }else{
                println("otp not sent to $phonenumber")
            }
        }catch (e : Exception){
            println("Twilio Error: ${e.message}")
        }
    }

    post("/loginverify") {
        val verifyRequest = call.receive<VerifyRequest>()
        val phonenumber = verifyRequest.phoneNumber
        val otp = verifyRequest.verificationCode
        val res = otphelper.verifyCode(phonenumber, otp)
        if (res ){
            val token = generateToken(config , phonenumber )
            call.respond(HttpStatusCode.OK, LoginResponse(token))
        }else{
            call.respond("Couldn't login")
        }
    }
}

@Serializable
data class VerifyRequest(
    val phoneNumber: String,
    val verificationCode: String
)

@Serializable
data class PhoneNumber(
    val phoneNumber: String
)


@Serializable
data class LoginResponse(
    val token: String
)