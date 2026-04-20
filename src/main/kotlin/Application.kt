package com.example

import com.example.Auths.JWTConfig
import com.example.Auths.configureJWTAuth
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {

//    val httpClient = HttpClient(CIO){
//        install(ContentNegotiation) {
//            json(Json{
//                ignoreUnknownKeys = true
//            })
//        }
//    }


    val jwt = environment.config.config("ktor.jwt")
    val realm = jwt.property("realm").getString()
    val issuer = jwt.property("issuer").getString()
    val audience = jwt.property("audience").getString()
    val expiry = jwt.property("expiry").getString().toLong()
    val secret = jwt.property("secret").getString()
    val config = JWTConfig(
        realm = realm,
        issuer = issuer,
        audience = audience,
        expiry = expiry,
        secret = secret
    )
    configureMonitoring()
    configureContentNegotiation()
    configureJWTAuth(config)
    configureRouting(config)
}
