package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class Clients(
    val id: String,
    val name: String,
    val email: String,
    val password: String?
)
