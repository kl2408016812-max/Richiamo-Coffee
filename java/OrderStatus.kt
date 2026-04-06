package com.example.fyp1225

// Buat file baru: OrderStatus.kt
enum class OrderStatus {
    PENDING,
    ACCEPTED,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromString(status: String): OrderStatus {
            return when (status.lowercase()) {
                "pending" -> PENDING
                "accepted" -> ACCEPTED
                "preparing" -> PREPARING
                "ready" -> READY
                "completed" -> COMPLETED
                "cancelled" -> CANCELLED
                else -> PENDING
            }
        }
    }
}