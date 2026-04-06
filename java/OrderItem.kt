package com.example.fyp1225.model

data class OrderItem(
    val name: String = "",
    val itemName: String = "",
    val quantity: Int = 1,
    val price: Double = 0.0,
    val menuItemId: String = "",
    val orderId: String = "",
    val coffeeName: String = "",
    val orderDate: String = "",
    val status: String = "",
    val imageRes: Int = 0,
    val orderType: String = "",
    val isRated: Boolean = false,
    val rating: Float = 0f
)