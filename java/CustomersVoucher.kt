package com.example.fyp1225

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapters.VoucherAdapter
import com.example.fyp1225.adapters.VoucherOptionAdapter
import com.example.fyp1225.model.Voucher
import com.example.fyp1225.model.VoucherOption

class CustomersVoucher : AppCompatActivity() {

    private lateinit var rvMyVouchers: RecyclerView
    private lateinit var rvAvailableVouchers: RecyclerView
    private lateinit var tvPoints: TextView
    private lateinit var tvMyVouchersTitle: TextView
    private lateinit var tvAvailableTitle: TextView
    private lateinit var progressBar: android.widget.ProgressBar

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var myVouchersAdapter: VoucherAdapter
    private lateinit var availableVouchersAdapter: VoucherOptionAdapter
    private val myVoucherList = mutableListOf<Voucher>()

    // Available vouchers to redeem
    private val availableVouchers = listOf(
        VoucherOption("RM5 OFF", "5", 500, "RM5 off your next order"),
        VoucherOption("10% OFF", "10", 1000, "10% off total purchase"),
        VoucherOption("RM10 OFF", "10", 1500, "RM10 off your next order"),
        VoucherOption("15% OFF", "15", 2000, "15% off total purchase"),
        VoucherOption("Free Coffee", "0", 2500, "Free regular coffee")
    )

    private var currentPoints = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_vouchers)

        initViews()
        setupFirebase()
        setupRecyclerViews()
        loadPoints()
        loadMyVouchers()
    }

    private fun initViews() {
        rvMyVouchers = findViewById(R.id.rvMyVouchers)
        rvAvailableVouchers = findViewById(R.id.rvAvailableVouchers)
        tvPoints = findViewById(R.id.tvPoints)
        tvMyVouchersTitle = findViewById(R.id.tvMyVouchersTitle)
        tvAvailableTitle = findViewById(R.id.tvAvailableTitle)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    private fun setupRecyclerViews() {
        // My Vouchers (already redeemed)
        myVouchersAdapter = VoucherAdapter(myVoucherList) { voucher ->
            Toast.makeText(this, "${voucher.name} - ${voucher.code}", Toast.LENGTH_SHORT).show()
        }
        rvMyVouchers.layoutManager = LinearLayoutManager(this)
        rvMyVouchers.adapter = myVouchersAdapter

        // Available Vouchers (can redeem)
        availableVouchersAdapter = VoucherOptionAdapter(availableVouchers, currentPoints) { voucher ->
            redeemVoucher(voucher)
        }
        rvAvailableVouchers.layoutManager = LinearLayoutManager(this)
        rvAvailableVouchers.adapter = availableVouchersAdapter
    }

    private fun loadPoints() {
        val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        currentPoints = sharedPref.getInt("user_points", 0)
        tvPoints.text = "$currentPoints points"

        // Debug log
        android.util.Log.d("CustomersVoucher", "Current points loaded: $currentPoints")

        if (::availableVouchersAdapter.isInitialized) {
            availableVouchersAdapter.updatePoints(currentPoints)
            android.util.Log.d("CustomersVoucher", "Adapter points updated to: ${availableVouchersAdapter.getCurrentPoints()}")
        }
    }

    private fun loadMyVouchers() {
        val userId = auth.currentUser?.uid ?: return

        progressBar.visibility = android.view.View.VISIBLE

        firestore.collection("users")
            .document(userId)
            .collection("vouchers")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { documents ->
                progressBar.visibility = android.view.View.GONE
                myVoucherList.clear()

                if (!documents.isEmpty) {
                    for (document in documents) {
                        val data = document.data
                        val voucher = Voucher(
                            id = document.id,
                            code = data["code"] as? String ?: "",
                            name = data["name"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            discountType = data["discountType"] as? String ?: "percentage",
                            discountValue = (data["discountValue"] as? Number)?.toDouble() ?: 0.0,
                            pointsRedeemed = (data["pointsRedeemed"] as? Number)?.toInt() ?: 0,
                            expiryDate = data["expiryDate"] as? String ?: "",
                            isActive = data["isActive"] as? Boolean ?: true
                        )
                        myVoucherList.add(voucher)
                    }
                    myVouchersAdapter.notifyDataSetChanged()
                    tvMyVouchersTitle.visibility = android.view.View.VISIBLE
                    rvMyVouchers.visibility = android.view.View.VISIBLE
                } else {
                    tvMyVouchersTitle.visibility = android.view.View.GONE
                    rvMyVouchers.visibility = android.view.View.GONE
                }
            }
            .addOnFailureListener {
                progressBar.visibility = android.view.View.GONE
            }
    }

    private fun redeemVoucher(voucher: VoucherOption) {
        val userId = auth.currentUser?.uid ?: return
        if (currentPoints < voucher.points) {
            Toast.makeText(this, "Not enough points! Need ${voucher.points} points", Toast.LENGTH_SHORT).show()
            return
        }

        val newPoints = currentPoints - voucher.points

        val voucherData = hashMapOf<String, Any>(
            "code" to voucher.code,
            "name" to voucher.name,
            "description" to voucher.description,
            "discountValue" to (voucher.discountValue.toDoubleOrNull() ?: 0.0),
            "discountType" to voucher.discountType,
            "pointsRedeemed" to voucher.points,
            "redeemedAt" to System.currentTimeMillis(),
            "expiryDate" to getExpiryDate(),
            "isActive" to true
        )

        progressBar.visibility = android.view.View.VISIBLE

        firestore.collection("users")
            .document(userId)
            .collection("vouchers")
            .add(voucherData)
            .addOnSuccessListener {
                // Update points
                updateUserPoints(userId, newPoints)
                Toast.makeText(this, "${voucher.name} redeemed successfully!", Toast.LENGTH_LONG).show()

                // Refresh points
                loadPoints()
                loadMyVouchers()

                // FIX: Update existing adapter instead of creating new one
                availableVouchersAdapter.updatePoints(newPoints)  // Add this method

                progressBar.visibility = android.view.View.GONE
            }
            .addOnFailureListener { e ->
                progressBar.visibility = android.view.View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUserPoints(userId: String, newPoints: Int) {
        currentPoints = newPoints
        val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        sharedPref.edit().putInt("user_points", newPoints).apply()

        firestore.collection("users").document(userId)
            .update("points", newPoints)
    }

    private fun getExpiryDate(): String {
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.MONTH, 1)
        val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        return format.format(calendar.time)
    }
}