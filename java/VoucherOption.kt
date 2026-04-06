package com.example.fyp1225.model

data class VoucherOption(
    val name: String,
    val discountValue: String,
    val points: Int,
    val description: String
) {
    val code: String
        get() = when (name) {
            "RM5 OFF" -> "RM5-${System.currentTimeMillis().toString().takeLast(4)}"
            "10% OFF" -> "PCT10-${System.currentTimeMillis().toString().takeLast(4)}"
            "RM10 OFF" -> "RM10-${System.currentTimeMillis().toString().takeLast(4)}"
            "15% OFF" -> "PCT15-${System.currentTimeMillis().toString().takeLast(4)}"
            "Free Coffee" -> "FREE-${System.currentTimeMillis().toString().takeLast(4)}"
            else -> "VOUCHER-${System.currentTimeMillis().toString().takeLast(4)}"
        }

    val discountType: String
        get() = if (name.contains("%")) "percentage" else "fixed"

    val discountDisplay: String
        get() = when (discountType) {
            "percentage" -> "${discountValue}% OFF"
            else -> "RM ${discountValue} OFF"
        }
}