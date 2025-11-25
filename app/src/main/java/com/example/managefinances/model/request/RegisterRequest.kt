package com.example.managefinances.model.request

data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String
)