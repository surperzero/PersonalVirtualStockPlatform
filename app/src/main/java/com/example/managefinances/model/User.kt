package com.example.managefinances.model

import java.util.Date

data class User(
    val userId: Long,
    val username: String,
    val email: String,
    val initialCapital: Double,
    val currentCapital: Double,
    val createdTime: Date,
    val lastLoginTime: Date,
    val status: Int
)