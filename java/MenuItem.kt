package com.example.fyp1225.model

data class MenuItem(
    var id: String = "",
    var name: String = "",
    var price: Double = 0.0,
    var category: String = "",
    var description: String = "",
    var imageUrl: String = "",
    var available: Boolean = true
)