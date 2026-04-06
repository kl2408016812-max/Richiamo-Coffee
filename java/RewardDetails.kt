package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RewardDetails : AppCompatActivity() {

    private lateinit var tvRewardTitle: TextView
    private lateinit var tvRewardDescription: TextView
    private lateinit var tvRedeemedDate: TextView
    private lateinit var tvExpiryDate: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvPartnerName: TextView
    private lateinit var tvPointsNeeded: TextView
    private lateinit var tvTermsConditions: TextView
    private lateinit var cardReward: MaterialCardView
    private lateinit var btnBack: Button
    private lateinit var btnRedeem: MaterialButton

    private var currentReward: Reward? = null
    private var isClaimed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_reward_details)

        initViews()
        loadRewardDetailsFromIntent()
        setupListeners()
    }

    private fun initViews() {
        tvRewardTitle = findViewById(R.id.tvRewardTitle)
        tvRewardDescription = findViewById(R.id.tvRewardDescription)
        tvRedeemedDate = findViewById(R.id.tvRedeemedDate)
        tvExpiryDate = findViewById(R.id.tvExpiryDate)
        tvStatus = findViewById(R.id.tvStatus)
        tvPartnerName = findViewById(R.id.tvPartnerName)
        tvPointsNeeded = findViewById(R.id.tvPointsNeeded)
        tvTermsConditions = findViewById(R.id.tvTermsConditions)
        cardReward = findViewById(R.id.cardReward)
        btnBack = findViewById(R.id.btnBack)
        btnRedeem = findViewById(R.id.btnRedeem)

        // ❌ Remove any reference to tvRedemptionCode
    }

    private fun loadRewardDetailsFromIntent() {
        val id = intent.getStringExtra("REWARD_ID") ?: ""
        val title = intent.getStringExtra("REWARD_TITLE") ?: "Reward Title"
        val description = intent.getStringExtra("REWARD_DESCRIPTION") ?: ""
        val redeemedDate = intent.getStringExtra("REDEEMED_DATE") ?: ""
        val expiryDate = intent.getStringExtra("EXPIRY_DATE") ?: "No Expiry"
        val type = intent.getStringExtra("REWARD_TYPE") ?: "CASH_REWARD"
        val status = intent.getStringExtra("REWARD_STATUS") ?: "Available"
        val partnerName = intent.getStringExtra("PARTNER_NAME") ?: ""
        val terms = intent.getStringExtra("TERMS_CONDITIONS") ?: "Terms and conditions apply"
        val pointsNeeded = intent.getIntExtra("POINTS_NEEDED", 0)
        isClaimed = intent.getBooleanExtra("IS_CLAIMED", false)

        currentReward = Reward(
            id = id,
            title = title,
            description = description,
            redeemedDate = redeemedDate,
            expiryDate = expiryDate,
            type = type,
            status = status,
            partnerName = partnerName,
            terms = terms,
            pointsNeeded = pointsNeeded,
            isClaimed = isClaimed
        )

        tvRewardTitle.text = title
        tvRewardDescription.text = description

        // ❌ Remove redemption code display - no longer needed
        // tvRedemptionCode.text = "🔑 Redemption Code: $redemptionCode"

        // Show expiry date
        tvExpiryDate.text = "⏳ Valid until: $expiryDate"
        tvExpiryDate.visibility = android.view.View.VISIBLE

        // Show redeemed date if already claimed
        if (isClaimed && redeemedDate.isNotEmpty()) {
            tvRedeemedDate.text = "📅 Redeemed on: $redeemedDate"
            tvRedeemedDate.visibility = android.view.View.VISIBLE
        } else {
            tvRedeemedDate.visibility = android.view.View.GONE
        }

        // Set status
        tvStatus.text = when {
            isClaimed -> "🎉 Status: Redeemed"
            status.lowercase() == "available" -> "✅ Status: Available"
            status.lowercase() == "expired" -> "⚠️ Status: Expired"
            else -> "📌 Status: $status"
        }

        // Show/hide partner name
        if (type == "PARTNERSHIP" && partnerName.isNotEmpty()) {
            tvPartnerName.visibility = android.view.View.VISIBLE
            tvPartnerName.text = "🏪 Partner: $partnerName"
        } else {
            tvPartnerName.visibility = android.view.View.GONE
        }

        // Show points needed
        if (pointsNeeded > 0 && !isClaimed) {
            tvPointsNeeded.visibility = android.view.View.VISIBLE
            tvPointsNeeded.text = "⭐ Points Needed: $pointsNeeded points"
        } else {
            tvPointsNeeded.visibility = android.view.View.GONE
        }

        tvTermsConditions.text = terms

        // Set card color
        when (type) {
            "PARTNERSHIP" -> {
                cardReward.setCardBackgroundColor(getColor(android.R.color.holo_blue_light))
                btnRedeem.setTextColor(getColor(android.R.color.white))
            }
            "CASH_REWARD" -> {
                cardReward.setCardBackgroundColor(getColor(android.R.color.holo_orange_light))
            }
        }

        // Disable redeem button if already claimed or expired
        if (isClaimed || status.lowercase() == "expired") {
            btnRedeem.isEnabled = false
            btnRedeem.text = when {
                isClaimed -> "Already Redeemed"
                status.lowercase() == "expired" -> "Expired"
                else -> "Redeem Now"
            }
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnRedeem.setOnClickListener {
            if (!isClaimed) {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Redeem Reward")
                    .setMessage("Are you sure you want to redeem this reward?")
                    .setPositiveButton("Yes") { _, _ ->
                        claimReward()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        }
    }

    private fun claimReward() {
        val currentDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        currentReward?.let { reward ->
            val resultIntent = Intent().apply {
                putExtra("CLAIMED_REWARD_ID", reward.id)
                putExtra("CLAIMED_REWARD_TITLE", reward.title)
                putExtra("CLAIMED_REWARD_DESCRIPTION", reward.description)
                putExtra("CLAIMED_REWARD_DATE", currentDate)
                putExtra("CLAIMED_REWARD_TYPE", reward.type)
                putExtra("CLAIMED_REWARD_PARTNER", reward.partnerName)
                // ❌ Remove redemption code from intent
            }
            setResult(RESULT_OK, resultIntent)

            // Update UI
            tvRedeemedDate.text = "📅 Redeemed on: $currentDate"
            tvRedeemedDate.visibility = android.view.View.VISIBLE
            tvStatus.text = "🎉 Status: Redeemed"
            tvPointsNeeded.visibility = android.view.View.GONE
            btnRedeem.isEnabled = false
            btnRedeem.text = "Already Redeemed"

            android.widget.Toast.makeText(
                this,
                "✅ ${reward.title} redeemed successfully!\n📅 $currentDate\n⏳ Valid until: ${reward.expiryDate}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        btnBack.postDelayed({
            finish()
        }, 1500)
    }
}