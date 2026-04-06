package com.example.fyp1225

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.example.fyp1225.model.Voucher
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class CustomersPickup : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var tvOrderId: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etNotes: EditText
    private lateinit var btnConfirmPickup: Button

    // Payment Views
    private lateinit var paymentCard: CardView
    private lateinit var radioGroupPayment: RadioGroup
    private lateinit var radioTNG: RadioButton
    private lateinit var radioDebitCard: RadioButton
    private lateinit var tvPaymentStatus: TextView
    private lateinit var btnPayNow: Button
    private lateinit var paymentStatusLayout: LinearLayout
    private lateinit var tvPaymentStatusIcon: TextView

    // Voucher Views
    private lateinit var btnApplyVoucher: Button
    private lateinit var tvVoucherApplied: TextView
    private lateinit var tvDiscountAmount: TextView
    private lateinit var tvOriginalPrice: TextView
    private lateinit var tvFinalPrice: TextView
    private lateinit var voucherDivider: View
    private lateinit var voucherAppliedLayout: LinearLayout  // ADD THIS
    private lateinit var btnRemoveVoucher: Button            // ADD THIS

    private var orderId: String = ""
    private var originalPrice: Double = 0.0
    private var finalPrice: Double = 0.0
    private var discountAmount: Double = 0.0
    private var appliedVoucher: Voucher? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Payment variables
    private var isPaymentVerified: Boolean = false
    private var selectedPaymentMethod: String = ""

    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedTime: Calendar = Calendar.getInstance()

    companion object {
        private const val OPEN_HOUR = 8
        private const val CLOSE_HOUR = 21
        private val TIME_SLOTS = listOf(
            "08:00", "09:00", "10:00", "11:00", "12:00",
            "13:00", "14:00", "15:00", "16:00", "17:00",
            "18:00", "19:00", "20:00", "21:00"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_pickup)

        orderId = intent.getStringExtra("ORDER_ID") ?: "Unknown"
        originalPrice = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0)
        finalPrice = originalPrice

        initViews()
        setupToolbar()
        displayOrderInfo()
        setupDateTimePickers()
        setupVoucherListeners()
        setupPaymentListeners()
        setupClickListeners()
        setDefaultDateTime()
        checkExistingPaymentStatus()
        loadVouchersFromFirebase()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        tvOrderId = findViewById(R.id.tvOrderId)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etNotes = findViewById(R.id.etNotes)
        btnConfirmPickup = findViewById(R.id.btnConfirmPickup)

        paymentCard = findViewById(R.id.paymentCard)
        radioGroupPayment = findViewById(R.id.radioGroupPayment)
        radioTNG = findViewById(R.id.radioTNG)
        radioDebitCard = findViewById(R.id.radioDebitCard)
        tvPaymentStatus = findViewById(R.id.tvPaymentStatus)
        btnPayNow = findViewById(R.id.btnPayNow)
        paymentStatusLayout = findViewById(R.id.paymentStatusLayout)
        tvPaymentStatusIcon = findViewById(R.id.tvPaymentStatusIcon)

        btnApplyVoucher = findViewById(R.id.btnApplyVoucher)
        tvVoucherApplied = findViewById(R.id.tvVoucherApplied)
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount)
        tvOriginalPrice = findViewById(R.id.tvOriginalPrice)
        tvFinalPrice = findViewById(R.id.tvFinalPrice)
        voucherDivider = findViewById(R.id.voucherDivider)

        // ADD THESE TWO LINES
        voucherAppliedLayout = findViewById(R.id.voucherAppliedLayout)
        btnRemoveVoucher = findViewById(R.id.btnRemoveVoucher)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Confirm Pickup & Payment"
        toolbar.setNavigationOnClickListener { showCancelDialog() }
    }

    private fun displayOrderInfo() {
        tvOrderId.text = "Order ID: $orderId"
        updatePriceDisplay()
    }

    private fun updatePriceDisplay() {
        tvTotalAmount.text = String.format("Total: RM %.2f", finalPrice)
        tvOriginalPrice.text = String.format("RM %.2f", originalPrice)
        tvFinalPrice.text = String.format("RM %.2f", finalPrice)

        if (discountAmount > 0) {
            tvDiscountAmount.text = String.format("- RM %.2f", discountAmount)
            tvDiscountAmount.visibility = View.VISIBLE
        } else {
            tvDiscountAmount.visibility = View.GONE
        }
    }

    // ========== VOUCHER FEATURE ==========
    private fun loadVouchersFromFirebase() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            btnApplyVoucher.isEnabled = false
            btnApplyVoucher.text = "🎫 Login to use vouchers"
            return
        }

        db.collection("users")
            .document(userId)
            .collection("vouchers")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { documents ->
                Log.d("Voucher", "Found ${documents.size()} vouchers")

                if (documents.isEmpty) {
                    btnApplyVoucher.isEnabled = false
                    btnApplyVoucher.text = "🎫 No vouchers available"
                    return@addOnSuccessListener
                }

                val activeVouchers = mutableListOf<Voucher>()
                for (doc in documents) {
                    val expiryDateStr = doc.getString("expiryDate") ?: ""
                    if (!isExpired(expiryDateStr)) {
                        val voucher = Voucher(
                            id = doc.id,
                            code = doc.getString("code") ?: "",
                            name = doc.getString("name") ?: "",
                            description = doc.getString("description") ?: "",
                            discountType = doc.getString("discountType") ?: "fixed",
                            discountValue = doc.getDouble("discountValue") ?: 0.0,
                            pointsRedeemed = doc.getLong("pointsRedeemed")?.toInt() ?: 0,
                            expiryDate = expiryDateStr,
                            isActive = true,
                            redeemedAt = doc.getLong("redeemedAt") ?: 0
                        )
                        activeVouchers.add(voucher)
                    }
                }

                if (activeVouchers.isNotEmpty()) {
                    btnApplyVoucher.isEnabled = true
                    btnApplyVoucher.text = "🎫 Apply Voucher (${activeVouchers.size} available)"
                    savedVouchers = activeVouchers
                } else {
                    btnApplyVoucher.isEnabled = false
                    btnApplyVoucher.text = "🎫 No vouchers available"
                }
            }
            .addOnFailureListener { e ->
                Log.e("Voucher", "Error: ${e.message}")
                btnApplyVoucher.isEnabled = false
                btnApplyVoucher.text = "🎫 Error loading vouchers"
            }
    }

    private var savedVouchers = mutableListOf<Voucher>()

    private fun isExpired(expiryDateStr: String): Boolean {
        return try {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val expiryDate = dateFormat.parse(expiryDateStr)
            val currentDate = Date()
            expiryDate != null && expiryDate.before(currentDate)
        } catch (e: Exception) {
            true
        }
    }

    private fun setupVoucherListeners() {
        // Apply voucher button
        btnApplyVoucher.setOnClickListener {
            if (savedVouchers.isEmpty()) {
                Toast.makeText(this, "No vouchers available", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val voucherNames = savedVouchers.map { voucher ->
                val discountText = when (voucher.discountType) {
                    "fixed" -> "RM ${voucher.discountValue}"
                    "percentage" -> "${voucher.discountValue}% off"
                    else -> "Discount"
                }
                "${voucher.name} - $discountText (Exp: ${voucher.expiryDate})"
            }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Select Voucher")
                .setItems(voucherNames) { _, which ->
                    // If already have a voucher, remove it first
                    if (appliedVoucher != null) {
                        removeCurrentVoucher()
                    }
                    applyVoucher(savedVouchers[which])
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Remove voucher button
        btnRemoveVoucher.setOnClickListener {
            if (appliedVoucher != null) {
                removeCurrentVoucher()
            } else {
                Toast.makeText(this, "No voucher applied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun removeCurrentVoucher() {
        if (appliedVoucher == null) return

        // Reset prices
        discountAmount = 0.0
        finalPrice = originalPrice
        appliedVoucher = null

        // Update UI
        tvVoucherApplied.text = ""
        voucherAppliedLayout.visibility = View.GONE
        voucherDivider.visibility = View.GONE
        updatePriceDisplay()

        // Re-enable apply button if there are other vouchers
        if (savedVouchers.isNotEmpty()) {
            btnApplyVoucher.isEnabled = true
            btnApplyVoucher.text = "🎫 Apply Voucher (${savedVouchers.size} available)"
        }

        Toast.makeText(this, "Voucher removed", Toast.LENGTH_SHORT).show()

        // Update payment status display if needed
        if (isPaymentVerified) {
            updatePaymentStatusUI()
        }
    }

    private fun applyVoucher(voucher: Voucher) {
        val discount = when (voucher.discountType) {
            "fixed" -> voucher.discountValue
            "percentage" -> originalPrice * (voucher.discountValue / 100)
            else -> 0.0
        }

        discountAmount = minOf(discount, originalPrice)
        finalPrice = originalPrice - discountAmount
        appliedVoucher = voucher

        tvVoucherApplied.text = "✓ Voucher Applied: ${voucher.name} (${voucher.code})"
        voucherAppliedLayout.visibility = View.VISIBLE
        voucherDivider.visibility = View.VISIBLE
        updatePriceDisplay()

        // Disable apply button since only one voucher allowed
        btnApplyVoucher.isEnabled = false
        btnApplyVoucher.text = "✓ Voucher Applied"

        Toast.makeText(this, "Voucher applied! You saved RM ${String.format("%.2f", discountAmount)}", Toast.LENGTH_LONG).show()

        if (isPaymentVerified) {
            updatePaymentStatusUI()
        }
    }

    private fun markVoucherAsUsed(voucherId: String) {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .collection("vouchers")
            .document(voucherId)
            .update(mapOf(
                "isActive" to false,
                "redeemedAt" to System.currentTimeMillis()
            ))
            .addOnSuccessListener {
                Log.d(TAG, "✅ Voucher marked as used")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to mark voucher: ${e.message}")
            }
    }

    private fun restoreVoucher(voucherId: String) {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .collection("vouchers")
            .document(voucherId)
            .update(mapOf(
                "isActive" to true,
                "redeemedAt" to 0
            ))
            .addOnSuccessListener {
                Log.d(TAG, "✅ Voucher restored")
            }
    }
    // ========== END VOUCHER FEATURE ==========

    private fun setDefaultDateTime() {
        val today = Calendar.getInstance()
        selectedDate = today
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etDate.setText(dateFormat.format(today.time))
        setDefaultTimeSlot()
    }

    private fun setDefaultTimeSlot() {
        var selectedSlot: String? = null
        for (slot in TIME_SLOTS) {
            val hour = slot.split(":")[0].toInt()
            val minute = slot.split(":")[1].toInt()
            val slotTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            val minTime = Calendar.getInstance().apply { add(Calendar.MINUTE, 20) }
            if (slotTime.after(minTime) || slotTime.timeInMillis == minTime.timeInMillis) {
                selectedSlot = slot
                break
            }
        }

        if (selectedSlot != null) {
            val hour = selectedSlot.split(":")[0].toInt()
            val minute = selectedSlot.split(":")[1].toInt()
            selectedTime.set(Calendar.HOUR_OF_DAY, hour)
            selectedTime.set(Calendar.MINUTE, minute)
        } else {
            selectedTime = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, OPEN_HOUR)
                set(Calendar.MINUTE, 0)
            }
        }
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        etTime.setText(timeFormat.format(selectedTime.time))
    }

    private fun setupDateTimePickers() {
        etDate.setOnClickListener {
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                etDate.setText(dateFormat.format(selectedDate.time))
                if (isSelectedDateToday()) {
                    setDefaultTimeSlot()
                } else {
                    selectedTime.set(Calendar.HOUR_OF_DAY, OPEN_HOUR)
                    selectedTime.set(Calendar.MINUTE, 0)
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    etTime.setText(timeFormat.format(selectedTime.time))
                }
            }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.minDate = System.currentTimeMillis()
                datePicker.maxDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
            }.show()
        }

        etTime.setOnClickListener {
            val currentHour = selectedTime.get(Calendar.HOUR_OF_DAY)
            val timePickerDialog = TimePickerDialog(this, { _, hourOfDay, minute ->
                if (hourOfDay in OPEN_HOUR..CLOSE_HOUR) {
                    val timeStr = String.format("%02d:%02d", hourOfDay, 0)
                    if (timeStr in TIME_SLOTS) {
                        selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        selectedTime.set(Calendar.MINUTE, 0)
                        if (isSelectedDateToday()) {
                            val minTime = Calendar.getInstance().apply { add(Calendar.MINUTE, 20) }
                            if (selectedTime.before(minTime)) {
                                Toast.makeText(this, "Pickup must be at least 20 minutes from now", Toast.LENGTH_SHORT).show()
                                setDefaultTimeSlot()
                                return@TimePickerDialog
                            }
                        }
                        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        etTime.setText(timeFormat.format(selectedTime.time))
                    } else {
                        Toast.makeText(this, "Please select on the hour", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Pickup hours: ${OPEN_HOUR}:00 - ${CLOSE_HOUR}:00", Toast.LENGTH_SHORT).show()
                }
            }, currentHour, 0, true)
            timePickerDialog.show()
        }
    }

    private fun isSelectedDateToday(): Boolean {
        val today = Calendar.getInstance()
        return selectedDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                selectedDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    // ========== PAYMENT FEATURE ==========
    private fun setupPaymentListeners() {
        radioGroupPayment.setOnCheckedChangeListener { _, checkedId ->
            selectedPaymentMethod = when (checkedId) {
                R.id.radioTNG -> "Touch 'n Go"
                R.id.radioDebitCard -> "Debit Card"
                else -> ""
            }
            isPaymentVerified = false
            updatePaymentStatusUI()
        }

        btnPayNow.setOnClickListener {
            if (selectedPaymentMethod.isEmpty()) {
                Toast.makeText(this, "Please select a payment method!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Payment: $selectedPaymentMethod\nAmount: RM ${String.format("%.2f", finalPrice)}", Toast.LENGTH_LONG).show()
                isPaymentVerified = true
                updatePaymentStatusUI()
                btnConfirmPickup.isEnabled = true
            }
        }
    }

    private fun updatePaymentStatusUI() {
        if (isPaymentVerified && selectedPaymentMethod.isNotEmpty()) {
            tvPaymentStatusIcon.text = "✓"
            tvPaymentStatus.text = "Payment Verified! Method: $selectedPaymentMethod | Amount: RM ${String.format("%.2f", finalPrice)}"
            tvPaymentStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark))
            paymentStatusLayout.visibility = View.VISIBLE
            paymentStatusLayout.setBackgroundColor(resources.getColor(android.R.color.holo_green_light))
            btnConfirmPickup.isEnabled = true
        } else if (selectedPaymentMethod.isNotEmpty() && !isPaymentVerified) {
            tvPaymentStatusIcon.text = "⏳"
            tvPaymentStatus.text = "Payment method selected. Click 'Pay Now' to complete."
            tvPaymentStatus.setTextColor(resources.getColor(android.R.color.holo_orange_dark))
            paymentStatusLayout.visibility = View.VISIBLE
            paymentStatusLayout.setBackgroundColor(resources.getColor(android.R.color.white))
            btnConfirmPickup.isEnabled = false
        } else {
            tvPaymentStatusIcon.text = "⚠"
            tvPaymentStatus.text = "Please select a payment method"
            tvPaymentStatus.setTextColor(resources.getColor(android.R.color.holo_orange_dark))
            paymentStatusLayout.visibility = View.VISIBLE
            btnConfirmPickup.isEnabled = false
        }
    }

    private fun checkExistingPaymentStatus() {
        db.collection("orders").document(orderId).get()
            .addOnSuccessListener { document ->
                if (document.exists() && document.getString("paymentStatus") == "paid") {
                    isPaymentVerified = true
                    btnConfirmPickup.isEnabled = true
                    radioGroupPayment.isEnabled = false
                    btnPayNow.isEnabled = false
                    btnApplyVoucher.isEnabled = false
                    btnRemoveVoucher.isEnabled = false
                }
            }
    }
    // ========== END PAYMENT FEATURE ==========

    private fun setupClickListeners() {
        btnConfirmPickup.setOnClickListener { validateAndConfirm() }
    }

    private fun validateAndConfirm() {
        when {
            !isPaymentVerified -> Toast.makeText(this, "Complete payment first!", Toast.LENGTH_SHORT).show()
            etDate.text.isNullOrEmpty() -> Toast.makeText(this, "Select pickup date", Toast.LENGTH_SHORT).show()
            etTime.text.isNullOrEmpty() -> Toast.makeText(this, "Select pickup time", Toast.LENGTH_SHORT).show()
            !isValidTimeSlot() -> Toast.makeText(this, "Select valid time slot", Toast.LENGTH_SHORT).show()
            else -> showPaymentConfirmationDialog()
        }
    }

    private fun isValidTimeSlot(): Boolean {
        val hour = selectedTime.get(Calendar.HOUR_OF_DAY)
        val minute = selectedTime.get(Calendar.MINUTE)
        if (hour !in OPEN_HOUR..CLOSE_HOUR) return false
        if (minute != 0) return false
        if (isSelectedDateToday()) {
            val minTime = Calendar.getInstance().apply { add(Calendar.MINUTE, 20) }
            if (selectedTime.before(minTime)) return false
        }
        return true
    }

    private fun showPaymentConfirmationDialog() {
        val message = buildString {
            append("Order Details:\n")
            append("• Order ID: $orderId\n")
            append("• Amount: RM ${String.format("%.2f", finalPrice)}\n")
            if (discountAmount > 0) {
                append("• Voucher Discount: -RM ${String.format("%.2f", discountAmount)}\n")
            }
            append("• Payment: $selectedPaymentMethod\n")
            append("• Pickup: ${etDate.text} at ${etTime.text}")
        }
        AlertDialog.Builder(this)
            .setTitle("Confirm Order")
            .setMessage(message)
            .setPositiveButton("Confirm") { _, _ -> updateOrderWithPayment() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateOrderWithPayment() {
        btnConfirmPickup.isEnabled = false
        btnConfirmPickup.text = "Processing..."

        val updates = hashMapOf<String, Any>(
            "pickupDate" to etDate.text.toString(),
            "pickupTime" to etTime.text.toString(),
            "pickupDateTime" to "${etDate.text} ${etTime.text}",
            "customerNotes" to etNotes.text.toString(),
            "paymentStatus" to "paid",
            "paymentMethod" to selectedPaymentMethod,
            "paymentAmount" to finalPrice,
            "originalAmount" to originalPrice,
            "paymentTimestamp" to FieldValue.serverTimestamp(),
            "status" to "pending"
        )

        if (appliedVoucher != null) {
            updates["voucherApplied"] = appliedVoucher!!.name
            updates["voucherDiscount"] = discountAmount
            updates["voucherId"] = appliedVoucher!!.id
            markVoucherAsUsed(appliedVoucher!!.id)
        }

        db.collection("orders")
            .document(orderId)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Order confirmed!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, CustomersOrderStatus::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                resetButton()
            }
    }

    private fun resetButton() {
        btnConfirmPickup.isEnabled = true
        btnConfirmPickup.text = "Confirm Pick-Up"
    }

    private fun cancelOrder() {
        val updates = hashMapOf<String, Any>(
            "status" to "cancelled",
            "cancelledAt" to System.currentTimeMillis()
        )

        db.collection("orders")
            .document(orderId)
            .update(updates)
            .addOnSuccessListener {
                if (appliedVoucher != null) {
                    restoreVoucher(appliedVoucher!!.id)
                }
                Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, CustomersOrderStatus::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showCancelDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cancel Order?")
            .setPositiveButton("Yes") { _, _ -> cancelOrder() }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onBackPressed() = showCancelDialog()
}