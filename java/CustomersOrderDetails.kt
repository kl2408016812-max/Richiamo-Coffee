package com.example.fyp1225

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapter.OrderItemsAdapter
import com.example.fyp1225.model.Order
import java.text.SimpleDateFormat
import java.util.*

class CustomersOrderDetails : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var scrollView: ScrollView
    private lateinit var tvOrderId: TextView
    private lateinit var tvOrderStatus: TextView
    private lateinit var tvPickupDateTime: TextView
    private lateinit var tvCustomerName: TextView
    private lateinit var tvCustomerPhone: TextView
    private lateinit var tvOrderDate: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var tvStaffNotes: TextView
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var cardStaffNotes: CardView
    private lateinit var layoutLoading: LinearLayout

    // Payment Status Views
    private lateinit var tvPaymentStatus: TextView
    private lateinit var tvPaymentMethod: TextView
    private lateinit var layoutPaymentMethod: LinearLayout

    // Timeline views
    private lateinit var progressPending: View
    private lateinit var progressConfirmed: View
    private lateinit var progressPreparing: View
    private lateinit var progressReady: View
    private lateinit var progressCompleted: View
    private lateinit var tvPendingStatus: TextView
    private lateinit var tvConfirmedStatus: TextView
    private lateinit var tvPreparingStatus: TextView
    private lateinit var tvReadyStatus: TextView
    private lateinit var tvCompletedStatus: TextView

    private val db = FirebaseFirestore.getInstance()
    private val TAG = "OrderDetailsActivity"
    private var orderId: String = ""
    private var currentOrder: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_order_details)

        initViews()
        setupToolbar()
        setupClickListeners()

        orderId = intent.getStringExtra("ORDER_ID") ?: ""
        Log.d(TAG, "📦 Received ORDER_ID: $orderId")

        if (orderId.isNotEmpty()) {
            loadOrderDetails()
        } else {
            Toast.makeText(this, "Order ID not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        scrollView = findViewById(R.id.scrollView)
        tvOrderId = findViewById(R.id.tvOrderId)
        tvOrderStatus = findViewById(R.id.tvOrderStatus)
        tvPickupDateTime = findViewById(R.id.tvPickupDateTime)
        tvCustomerName = findViewById(R.id.tvCustomerName)
        tvCustomerPhone = findViewById(R.id.tvCustomerPhone)
        tvOrderDate = findViewById(R.id.tvOrderDate)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        tvStaffNotes = findViewById(R.id.tvStaffNotes)
        rvOrderItems = findViewById(R.id.rvOrderItems)
        btnBack = findViewById(R.id.btnBack)
        cardStaffNotes = findViewById(R.id.cardStaffNotes)
        layoutLoading = findViewById(R.id.layoutLoading)

        // Payment Status Views
        tvPaymentStatus = findViewById(R.id.tvPaymentStatus)
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod)
        layoutPaymentMethod = findViewById(R.id.layoutPaymentMethod)

        // Timeline views
        progressPending = findViewById(R.id.progressPending)
        progressConfirmed = findViewById(R.id.progressConfirmed)
        progressPreparing = findViewById(R.id.progressPreparing)
        progressReady = findViewById(R.id.progressReady)
        progressCompleted = findViewById(R.id.progressCompleted)
        tvPendingStatus = findViewById(R.id.tvPendingStatus)
        tvConfirmedStatus = findViewById(R.id.tvConfirmedStatus)
        tvPreparingStatus = findViewById(R.id.tvPreparingStatus)
        tvReadyStatus = findViewById(R.id.tvReadyStatus)
        tvCompletedStatus = findViewById(R.id.tvCompletedStatus)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Order Details"
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadOrderDetails() {
        showLoading(true)

        // Use snapshot listener for real-time updates
        db.collection("orders")
            .document(orderId)
            .addSnapshotListener { snapshot, error ->
                showLoading(false)

                if (error != null) {
                    Log.e(TAG, "Error: ${error.message}")
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val order = snapshot.toObject(Order::class.java)
                    order?.let {
                        it.easyOrderId = snapshot.id
                        currentOrder = it
                        displayOrderDetails(it)
                        Log.d(TAG, "✅ Order loaded: ${it.easyOrderId}, status: ${it.status}")
                    }
                } else {
                    Log.e(TAG, "❌ Order not found: $orderId")
                    Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
    }

    private fun displayOrderDetails(order: Order) {
        // Order ID
        val displayId = order.easyOrderId
        tvOrderId.text = "Order #${displayId.takeLast(8)}"

        // Order Status
        val statusText = when (order.status?.lowercase() ?: "") {
            "pending" -> "⏳ Pending - Waiting for confirmation"
            "confirmed", "accepted" -> "✅ Confirmed - Order accepted"
            "preparing" -> "☕ Preparing - Your order is being prepared"
            "ready" -> "🎉 Ready for Pickup!"
            "completed" -> "✨ Completed - Thank you!"
            "cancelled" -> "❌ Cancelled"
            else -> order.status ?: "Unknown"
        }
        tvOrderStatus.text = statusText
        setStatusColor(order.status ?: "pending")

        // Update timeline
        updateTimeline(order.status ?: "pending")

        // Pickup Date & Time
        val pickupDateTime = if (!order.pickupDateTime.isNullOrEmpty()) {
            order.pickupDateTime
        } else if (!order.pickupDate.isNullOrEmpty() && !order.pickupTime.isNullOrEmpty()) {
            "${order.pickupDate} ${order.pickupTime}"
        } else {
            "Not set"
        }
        tvPickupDateTime.text = pickupDateTime

        // Customer Info
        tvCustomerName.text = order.customerName ?: "Guest"
        tvCustomerPhone.text = order.customerPhone ?: "Not provided"

        // Order Date
        val orderDateTime = if (!order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty()) {
            "${order.orderDate} ${order.orderTime}"
        } else {
            "Date not available"
        }
        tvOrderDate.text = orderDateTime

        // Total Amount
        tvTotalAmount.text = String.format("RM %.2f", order.totalAmount)

        // Payment Status (HANYA PAID)
        setPaymentStatus(order)

        // Staff Notes
        if (!order.staffNotes.isNullOrEmpty()) {
            tvStaffNotes.text = order.staffNotes
            cardStaffNotes.visibility = View.VISIBLE
        } else {
            cardStaffNotes.visibility = View.GONE
        }

        // Order Items
        if (order.items.isNotEmpty()) {
            val adapter = OrderItemsAdapter(order.items)
            rvOrderItems.layoutManager = LinearLayoutManager(this)
            rvOrderItems.adapter = adapter
        }
    }

    private fun setPaymentStatus(order: Order) {
        val paymentStatus = order.paymentStatus ?: "paid"

        if (paymentStatus.lowercase() == "paid") {
            tvPaymentStatus.text = "✓ PAID"
            tvPaymentStatus.setTextColor(Color.parseColor("#4CAF50"))
            tvPaymentStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))
        } else {
            tvPaymentStatus.text = "⚠ NOT PAID"
            tvPaymentStatus.setTextColor(Color.parseColor("#F44336"))
            tvPaymentStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
        }

        val paymentMethod = order.paymentMethod
        if (!paymentMethod.isNullOrEmpty() && paymentMethod != "") {
            tvPaymentMethod.text = paymentMethod
            layoutPaymentMethod.visibility = View.VISIBLE
        } else {
            layoutPaymentMethod.visibility = View.GONE
        }
    }

    private fun updateTimeline(status: String) {
        resetTimeline()

        when (status.lowercase()) {
            "pending" -> {
                setTimelineStep(progressPending, tvPendingStatus, true)
            }
            "confirmed", "accepted" -> {
                setTimelineStep(progressPending, tvPendingStatus, true)
                setTimelineStep(progressConfirmed, tvConfirmedStatus, true)
            }
            "preparing" -> {
                setTimelineStep(progressPending, tvPendingStatus, true)
                setTimelineStep(progressConfirmed, tvConfirmedStatus, true)
                setTimelineStep(progressPreparing, tvPreparingStatus, true)
            }
            "ready" -> {
                setTimelineStep(progressPending, tvPendingStatus, true)
                setTimelineStep(progressConfirmed, tvConfirmedStatus, true)
                setTimelineStep(progressPreparing, tvPreparingStatus, true)
                setTimelineStep(progressReady, tvReadyStatus, true)
            }
            "completed" -> {
                setTimelineStep(progressPending, tvPendingStatus, true)
                setTimelineStep(progressConfirmed, tvConfirmedStatus, true)
                setTimelineStep(progressPreparing, tvPreparingStatus, true)
                setTimelineStep(progressReady, tvReadyStatus, true)
                setTimelineStep(progressCompleted, tvCompletedStatus, true)
            }
        }
    }

    private fun resetTimeline() {
        val steps = listOf(
            progressPending to tvPendingStatus,
            progressConfirmed to tvConfirmedStatus,
            progressPreparing to tvPreparingStatus,
            progressReady to tvReadyStatus,
            progressCompleted to tvCompletedStatus
        )

        steps.forEach { (progress, text) ->
            progress.setBackgroundColor(android.graphics.Color.parseColor("#E0E0E0"))
            text.setTextColor(android.graphics.Color.parseColor("#666666"))
        }
    }

    private fun setTimelineStep(progress: View, text: TextView, active: Boolean) {
        if (active) {
            progress.setBackgroundColor(android.graphics.Color.parseColor("#4A2E1F"))
            text.setTextColor(android.graphics.Color.parseColor("#4A2E1F"))
        }
    }

    private fun setStatusColor(status: String) {
        val color = when (status.lowercase()) {
            "pending" -> android.graphics.Color.parseColor("#FFA500")
            "confirmed", "accepted" -> android.graphics.Color.parseColor("#2196F3")
            "preparing" -> android.graphics.Color.parseColor("#4CAF50")
            "ready" -> android.graphics.Color.parseColor("#8BC34A")
            "completed" -> android.graphics.Color.parseColor("#9C27B0")
            "cancelled" -> android.graphics.Color.parseColor("#F44336")
            else -> android.graphics.Color.BLACK
        }
        tvOrderStatus.setTextColor(color)
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            layoutLoading.visibility = View.VISIBLE
            scrollView.visibility = View.GONE
        } else {
            layoutLoading.visibility = View.GONE
            scrollView.visibility = View.VISIBLE
        }
    }
}