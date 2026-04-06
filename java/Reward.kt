package com.example.fyp1225

data class Reward(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val redeemedDate: String = "",
    val expiryDate: String = "",
    val type: String = "CASH_REWARD", // CASH_REWARD or PARTNERSHIP
    var status: String = "available",
    val partnerName: String = "",
    val terms: String = "",
    val pointsNeeded: Int = 0,
    var isClaimed: Boolean = false
)

enum class RewardType {
    CASH_REWARD,
    PARTNERSHIP
}