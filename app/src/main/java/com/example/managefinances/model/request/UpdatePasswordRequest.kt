package com.example.managefinances.model.request

data class UpdatePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)