package com.example.fyp1225

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapters.OrderHistoryAdapter
import com.example.fyp1225.model.Order

class CustomersOrderHistory : AppCompatActivity() {

    private lateinit var ivBack: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var rvOrderHistory: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStartOrder: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var orderHistoryAdapter: OrderHistoryAdapter
    private val orderHistoryList = mutableListOf<Order>()
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_order_history)

        initViews()
        setupFirebase()
        setupRecyclerView()
        setupClickListeners()
        loadOrderHistory()
    }

    private fun initViews() {
        ivBack = findViewById(R.id.ivBack)
        tvTitle = findViewById(R.id.tvTitle)
        rvOrderHistory = findViewById(R.id.rvOrderHistory)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        progressBar = findViewById(R.id.progressBar)
        btnStartOrder = findViewById(R.id.btnStartOrder)

        tvTitle.text = "Order History"
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        userId = auth.currentUser?.uid ?: ""
        Log.d("OrderHistory", "User ID: $userId")
    }

    private fun setupRecyclerView() {
        orderHistoryAdapter = OrderHistoryAdapter(orderHistoryList) { order ->
            showOrderDetail(order)
        }
        rvOrderHistory.layoutManager = LinearLayoutManager(this)
        rvOrderHistory.adapter = orderHistoryAdapter
    }

    private fun setupClickListeners() {
        ivBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        btnStartOrder.setOnClickListener {
            val intent = Intent(this, CustomersMenu::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadOrderHistory() {
        showLoading(true)
        Log.d("OrderHistory", "Loading order history for user: $userId")

        // 🔥 FIX: Remove whereIn, get all orders and filter in code
        firestore.collection("orders")
            .whereEqualTo("customerId", userId)
            .get()
            .addOnSuccessListener { documents ->
                showLoading(false)
                orderHistoryList.clear()

                Log.d("OrderHistory", "Found ${documents.size()} total orders")

                if (!documents.isEmpty) {
                    for (document in documents) {
                        val order = document.toObject(Order::class.java)
                        order?.let {
                            it.easyOrderId = document.id
                            // Filter only completed and cancelled
                            val status = it.status?.lowercase() ?: ""
                            if (status == "completed" || status == "cancelled") {
                                orderHistoryList.add(it)
                                Log.d("OrderHistory", "Added order: ${it.easyOrderId}, status: ${it.status}")
                            }
                        }
                    }

                    // Sort by order date (newest first)
                    orderHistoryList.sortByDescending {
                        "${it.orderDate} ${it.orderTime}"
                    }

                    orderHistoryAdapter.notifyDataSetChanged()
                    showEmptyState(orderHistoryList.isEmpty())
                } else {
                    showEmptyState(true)
                }
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Log.e("OrderHistory", "Error: ${e.message}")
                Toast.makeText(this, "Error loading orders: ${e.message}", Toast.LENGTH_SHORT).show()
                showEmptyState(true)
            }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            rvOrderHistory.visibility = View.GONE
            layoutEmpty.visibility = View.GONE
        }
    }

    private fun showEmptyState(show: Boolean) {
        if (show) {
            layoutEmpty.visibility = View.VISIBLE
            rvOrderHistory.visibility = View.GONE
        } else {
            layoutEmpty.visibility = View.GONE
            rvOrderHistory.visibility = View.VISIBLE
        }
    }

    private fun showOrderDetail(order: Order) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_order_detail, null)

        val tvOrderId = dialogView.findViewById<TextView>(R.id.tvOrderId)
        val tvDate = dialogView.findViewById<TextView>(R.id.tvDate)
        val tvItems = dialogView.findViewById<TextView>(R.id.tvItems)
        val tvTotal = dialogView.findViewById<TextView>(R.id.tvTotal)
        val tvStatus = dialogView.findViewById<TextView>(R.id.tvStatus)

        val orderId = order.easyOrderId
        tvOrderId.text = "Order #${orderId.takeLast(8)}"

        val dateTime = when {
            !order.pickupDateTime.isNullOrEmpty() -> order.pickupDateTime
            !order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty() ->
                "${order.orderDate} ${order.orderTime}"
            else -> "Date not available"
        }
        tvDate.text = "Date: $dateTime"

        val itemsText = order.items.joinToString("\n") { item ->
            "${item.quantity}x ${item.name} - RM${"%.2f".format(item.price * item.quantity)}"
        }
        tvItems.text = itemsText
        tvTotal.text = "Total: RM${"%.2f".format(order.totalAmount)}"

        val status = order.status?.uppercase() ?: "UNKNOWN"
        tvStatus.text = "Status: $status"

        when (order.status?.lowercase()) {
            "completed" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            "cancelled" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
            else -> tvStatus.setTextColor(android.graphics.Color.parseColor("#666666"))
        }

        AlertDialog.Builder(this)
            .setTitle("Order Details")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}