package com.example.fyp1225.model

data class Staff(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    // Additional fields from your code
    val position: String = "",
    val employeeId: String = "",
    val joinDate: String = "",
    val address: String = "",
    val shift: String = "",
    // Optional fields
    val profileImageUrl: String = "",
    val isActive: Boolean = true,
    val department: String = "",
    val role: String = ""
)