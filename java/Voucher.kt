package com.example.fyp1225.model

data class Voucher(
    var id: String = "",
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val discountType: String = "percentage", // percentage or fixed
    val discountValue: Double = 0.0,
    val pointsRedeemed: Int = 0,
    val expiryDate: String = "",
    val isActive: Boolean = true,
    val redeemedAt: Long = System.currentTimeMillis()
)