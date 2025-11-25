package com.example.managefinances.model

data class Balance(
    val totalAsset: Double,
    val currentCapital: Double,
    val frozenCapital: Double,
    val totalProfitLoss: Double
)