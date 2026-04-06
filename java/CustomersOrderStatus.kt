package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.fyp1225.adapter.OrderItemsAdapter
import com.example.fyp1225.model.Order
import java.util.*

class CustomersOrderStatus : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var tvTitle: TextView
    private lateinit var rvActiveOrders: RecyclerView
    private lateinit var layoutNoOrders: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStartOrder: Button

    private lateinit var activeOrdersAdapter: ActiveOrderAdapter
    private val activeOrdersList = mutableListOf<Order>()

    private val db = FirebaseFirestore.getInstance()
    private var ordersListener: ListenerRegistration? = null
    private val TAG = "CustomersOrderStatus"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_order_status)

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupClickListeners()

        // Always show active orders list (never single order view)
        loadActiveOrders()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        tvTitle = findViewById(R.id.tvTitle)
        rvActiveOrders = findViewById(R.id.rvActiveOrders)
        layoutNoOrders = findViewById(R.id.layoutNoOrders)
        progressBar = findViewById(R.id.progressBar)
        btnStartOrder = findViewById(R.id.btnStartOrder)

        // Hide single order layout (not used in this page)
        findViewById<ScrollView>(R.id.singleOrderLayout)?.visibility = View.GONE
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, CustomersDashboard::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        tvTitle.text = "Active Orders"
    }

    private fun setupRecyclerView() {
        activeOrdersAdapter = ActiveOrderAdapter(activeOrdersList) { order ->
            // Navigate to Order Details when clicked
            val orderId = if (order.easyOrderId.isNotEmpty()) order.easyOrderId else order.orderId
            val intent = Intent(this, CustomersOrderDetails::class.java)
            intent.putExtra("ORDER_ID", orderId)
            startActivity(intent)
        }
        rvActiveOrders.layoutManager = LinearLayoutManager(this)
        rvActiveOrders.adapter = activeOrdersAdapter
    }

    private fun setupClickListeners() {
        btnStartOrder.setOnClickListener {
            val intent = Intent(this, CustomersMenu::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
    private fun loadActiveOrders() {
        showLoading(true)

        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: run {
            showLoading(false)
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            Log.e(TAG, "❌ User ID is null")
            return
        }

        Log.d(TAG, "📱 Loading active orders for user: $userId")

        ordersListener = db.collection("orders")
            .whereEqualTo("customerId", userId)
            .addSnapshotListener { snapshot, error ->
                showLoading(false)

                if (error != null) {
                    Log.e(TAG, "❌ Error: ${error.message}")
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    showEmptyState(true)
                    return@addSnapshotListener
                }

                Log.d(TAG, "📦 Snapshot size: ${snapshot?.size() ?: 0}")

                activeOrdersList.clear()

                if (snapshot != null && !snapshot.isEmpty) {
                    for (document in snapshot.documents) {
                        try {
                            val order = document.toObject(Order::class.java)
                            order?.let {
                                // 🔥 CRITICAL: Set easyOrderId from document ID
                                it.easyOrderId = document.id

                                Log.d(TAG, "📦 Order - easyOrderId: ${it.easyOrderId}, status: ${it.status}")

                                val status = it.status?.lowercase() ?: ""
                                if (status != "completed" && status != "cancelled") {
                                    activeOrdersList.add(it)
                                    Log.d(TAG, "✅ Added active order: ${it.easyOrderId}")
                                }
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "❌ Error parsing: ${e.message}")
                        }
                    }

                    Log.d(TAG, "📊 Total active orders: ${activeOrdersList.size}")
                    activeOrdersAdapter.notifyDataSetChanged()
                    showEmptyState(activeOrdersList.isEmpty())
                } else {
                    Log.d(TAG, "📭 No orders found")
                    showEmptyState(true)
                }
            }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            rvActiveOrders.visibility = View.GONE
            layoutNoOrders.visibility = View.GONE
        }
    }

    private fun showEmptyState(show: Boolean) {
        if (show) {
            layoutNoOrders.visibility = View.VISIBLE
            rvActiveOrders.visibility = View.GONE
        } else {
            layoutNoOrders.visibility = View.GONE
            rvActiveOrders.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        loadActiveOrders()
    }

    override fun onDestroy() {
        super.onDestroy()
        ordersListener?.remove()
    }
}