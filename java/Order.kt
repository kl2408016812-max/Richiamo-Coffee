package com.example.fyp1225.model

import com.google.firebase.Timestamp

data class Order(
    val id: String = "",
    var easyOrderId: String = "",
    var orderId: String = "",
    var customerId: String = "",
    val customerName: String? = null,
    val customerPhone: String? = null,
    val items: List<OrderItem> = listOf(),
    val totalAmount: Double = 0.0,
    val status: String = "pending", // pending, preparing, ready, completed, cancelled
    val estimatedTime: String? = null,
    val staffNotes: String? = null,
    val pickupDateTime: String? = null,
    val pickupDate: String? = null,
    val pickupTime: String? = null,
    val orderDate: String? = null,
    val orderTime: String? = null,
    val createdAt: Timestamp? = null,
    val completedDate: String? = null,
    val completedTimestamp: Long? = null,

    // ========== PAYMENT FIELDS ==========
    val paymentStatus: String = "unpaid",      // unpaid, paid, failed, refunded
    val paymentMethod: String = "",            // Touch 'n Go, Debit Card, QR Pay, Cash
    val referenceNumber: String = "",          // Reference number from payment
    val paymentAmount: Double = 0.0,           // Amount paid
    val paymentTimestamp: Timestamp? = null,   // When payment was made
    val verifiedBy: String? = null,            // Staff who verified payment
    val verificationTimestamp: Timestamp? = null  // When staff verified
)