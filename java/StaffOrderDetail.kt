package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapter.OrderItemsAdapter
import com.example.fyp1225.model.Order

class StaffOrderDetail : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var scrollView: ScrollView
    private lateinit var tvOrderId: TextView
    private lateinit var tvOrderStatus: TextView
    private lateinit var tvCustomerName: TextView
    private lateinit var tvCustomerPhone: TextView
    private lateinit var tvOrderDate: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var etStaffNotes: EditText
    private lateinit var btnUpdateStatus: Button
    private lateinit var btnBack: Button
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var cardStaffNotes: CardView
    private lateinit var layoutLoading: LinearLayout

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
    private val TAG = "StaffOrderDetail"
    private var orderId: String = ""
    private var currentOrder: Order? = null
    private var selectedStatus: String = "pending"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_order_detail)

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
        tvCustomerName = findViewById(R.id.tvCustomerName)
        tvCustomerPhone = findViewById(R.id.tvCustomerPhone)
        tvOrderDate = findViewById(R.id.tvOrderDate)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        etStaffNotes = findViewById(R.id.tvStaffNotes)
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus)
        btnBack = findViewById(R.id.btnBack)
        rvOrderItems = findViewById(R.id.rvOrderItems)
        cardStaffNotes = findViewById(R.id.cardStaffNotes)
        layoutLoading = findViewById(R.id.layoutLoading)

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
        btnUpdateStatus.setOnClickListener {
            showStatusDialog()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showStatusDialog() {
        val statusArray = arrayOf("pending", "confirmed", "preparing", "ready", "completed", "cancelled")

        AlertDialog.Builder(this)
            .setTitle("Update Order Status")
            .setItems(statusArray) { _, which ->
                selectedStatus = statusArray[which]
                updateOrderStatus()
            }
            .setNegativeButton("Cancel", null)
            .show()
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
                    Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
    }

    private fun displayOrderDetails(order: Order) {
        // Order ID
        tvOrderId.text = "Order #${order.easyOrderId.takeLast(8)}"

        // Order Status
        val statusText = when (order.status?.lowercase() ?: "") {
            "pending" -> "⏳ Pending"
            "confirmed", "accepted" -> "✅ Confirmed"
            "preparing" -> "☕ Preparing"
            "ready" -> "🎉 Ready for Pickup"
            "completed" -> "✨ Completed"
            "cancelled" -> "❌ Cancelled"
            else -> order.status ?: "Unknown"
        }
        tvOrderStatus.text = statusText
        setStatusColor(order.status ?: "pending")

        tvCustomerName.text = order.customerName ?: "Guest"
        tvCustomerPhone.text = order.customerPhone ?: "Not provided"

        val orderDateTime = if (!order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty()) {
            "${order.orderDate} ${order.orderTime}"
        } else {
            order.orderDate ?: "Not set"
        }
        tvOrderDate.text = orderDateTime
        tvTotalAmount.text = String.format("RM %.2f", order.totalAmount)

        // Staff notes
        if (!order.staffNotes.isNullOrEmpty()) {
            etStaffNotes.setText(order.staffNotes)
        } else {
            etStaffNotes.setText("")
        }
        cardStaffNotes.visibility = View.VISIBLE

        // Order items
        if (order.items.isNotEmpty()) {
            val adapter = OrderItemsAdapter(order.items)
            rvOrderItems.layoutManager = LinearLayoutManager(this)
            rvOrderItems.adapter = adapter
        }

        // Update timeline based on status
        updateTimeline(order.status ?: "pending")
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

    private fun updateOrderStatus() {
        if (currentOrder == null) {
            Toast.makeText(this, "Order not loaded", Toast.LENGTH_SHORT).show()
            return
        }

        val staffNotes = etStaffNotes.text.toString().trim()

        val updates = hashMapOf<String, Any>(
            "status" to selectedStatus,
            "staffNotes" to staffNotes
        )

        if (selectedStatus == "completed") {
            updates["completedTimestamp"] = System.currentTimeMillis()
        }

        showLoading(true)
        btnUpdateStatus.isEnabled = false

        db.collection("orders")
            .document(orderId)
            .update(updates)
            .addOnSuccessListener {
                showLoading(false)
                btnUpdateStatus.isEnabled = true
                Toast.makeText(this, "Status updated to: $selectedStatus", Toast.LENGTH_LONG).show()
                // No need to reload - snapshot listener auto-updates
            }
            .addOnFailureListener { e ->
                showLoading(false)
                btnUpdateStatus.isEnabled = true
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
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