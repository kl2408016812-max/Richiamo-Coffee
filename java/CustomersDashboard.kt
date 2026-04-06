package com.example.fyp1225

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapters.PreviousOrderAdapter
import com.example.fyp1225.model.Order

class CustomersDashboard : AppCompatActivity() {

    // UI Components
    private lateinit var tvGreeting: TextView
    private lateinit var btnOrderPickup: Button
    private lateinit var btnOrderPickupStatus: Button
    private lateinit var btnProfile: LinearLayout
    private lateinit var btnVouchers: LinearLayout
    private lateinit var rvPreviousOrders: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var layoutNoOrders: LinearLayout

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var firestore: FirebaseFirestore
    private lateinit var databaseRef: DatabaseReference

    // Variables
    private var userId: String = ""
    private var userName: String = "Coffee Lover"

    private lateinit var previousOrdersAdapter: PreviousOrderAdapter
    private val previousOrdersList = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_dashboard)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        firestore = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            navigateToLogin()
            return
        }

        userId = auth.currentUser?.uid ?: ""

        initViews()
        setupRecyclerView()
        loadUserData()
        loadPreviousOrders()
        setupClickListeners()
    }

    private fun initViews() {
        tvGreeting = findViewById(R.id.tvGreeting)
        btnOrderPickup = findViewById(R.id.btnOrderPickup)
        btnOrderPickupStatus = findViewById(R.id.btnOrderPickupStatus)
        btnProfile = findViewById(R.id.btnProfile)
        btnVouchers = findViewById(R.id.btnVouchers)
        rvPreviousOrders = findViewById(R.id.rvPreviousOrders)
        progressBar = findViewById(R.id.progressBar)
        layoutNoOrders = findViewById(R.id.layoutNoOrders)

        tvGreeting.text = "Hello, Coffee Lover!"
    }

    private fun setupRecyclerView() {
        previousOrdersAdapter = PreviousOrderAdapter(previousOrdersList) { order ->
            showOrderDetail(order)
        }
        rvPreviousOrders.layoutManager = LinearLayoutManager(this)
        rvPreviousOrders.adapter = previousOrdersAdapter
    }

    private fun setupClickListeners() {
        btnOrderPickup.setOnClickListener {
            navigateToOrderPickup()
        }

        btnOrderPickupStatus.setOnClickListener {
            try {
                Log.d("Dashboard", "Pick Up Status button clicked")
                val intent = Intent(this, CustomersOrderStatus::class.java)
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            } catch (e: Exception) {
                Log.e("Dashboard", "Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnProfile.setOnClickListener {
            navigateToProfile()
        }

        btnVouchers.setOnClickListener {
            navigateToVouchers()
        }
    }

    private fun loadUserData() {
        databaseRef = database.getReference("Customers").child(userId)

        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val name = snapshot.child("name").value.toString()
                    userName = name.ifEmpty { "Coffee Lover" }
                    updateGreeting(userName)

                    val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                    sharedPref.edit().putString("customer_name", name).apply()
                } else {
                    loadUserDataFromFirestore()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                userName = "Coffee Lover"
                updateGreeting(userName)
            }
        })
    }

    private fun loadUserDataFromFirestore() {
        firestore.collection("customers").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name") ?: "Coffee Lover"
                    userName = name
                    updateGreeting(name)

                    val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                    sharedPref.edit().putString("customer_name", name).apply()
                }
            }
    }

    private fun updateGreeting(name: String) {
        tvGreeting.text = "Hello, $name!"
    }
    private fun loadPreviousOrders() {
        showLoading(true)
        Log.d("Dashboard", "🔄 Loading previous orders for user: $userId")

        // Get all completed orders first
        firestore.collection("orders")
            .whereEqualTo("customerId", userId)
            .whereEqualTo("status", "completed")
            .get()
            .addOnSuccessListener { documents ->
                showLoading(false)
                previousOrdersList.clear()

                Log.d("Dashboard", "📦 Found ${documents.size()} completed orders")

                if (!documents.isEmpty) {
                    // Convert to list and sort manually
                    val allOrders = mutableListOf<Order>()
                    for (document in documents) {
                        val order = document.toObject(Order::class.java)
                        order?.let {
                            it.easyOrderId = document.id
                            allOrders.add(it)
                        }
                    }

                    // Sort by orderDate and orderTime (newest first)
                    allOrders.sortByDescending {
                        val date = it.orderDate ?: ""
                        val time = it.orderTime ?: ""
                        "$date $time"
                    }

                    // Take only latest 3
                    val latestOrders = allOrders.take(3)
                    previousOrdersList.addAll(latestOrders)

                    previousOrdersAdapter.notifyDataSetChanged()
                    showNoOrders(previousOrdersList.isEmpty())

                    Log.d("Dashboard", "✅ Showing ${previousOrdersList.size} previous orders")
                } else {
                    Log.d("Dashboard", "📭 No completed orders found")
                    showNoOrders(true)
                }
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Log.e("Dashboard", "❌ Error: ${e.message}")
                showNoOrders(true)
            }
    }
    private fun showLoading(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
            rvPreviousOrders.visibility = View.GONE
            layoutNoOrders.visibility = View.GONE
            Log.d("Dashboard", "🔄 Loading: ProgressBar visible")
        } else {
            progressBar.visibility = View.GONE
            Log.d("Dashboard", "✅ Loading complete: ProgressBar hidden")
        }
    }

    private fun showNoOrders(show: Boolean) {
        if (show) {
            layoutNoOrders.visibility = View.VISIBLE
            rvPreviousOrders.visibility = View.GONE
            Log.d("Dashboard", "📭 Empty state: layoutNoOrders VISIBLE")
        } else {
            layoutNoOrders.visibility = View.GONE
            rvPreviousOrders.visibility = View.VISIBLE
            Log.d("Dashboard", "✅ Orders found: rvPreviousOrders VISIBLE")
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
        tvStatus.text = "Status: ${order.status?.uppercase() ?: "COMPLETED"}"

        AlertDialog.Builder(this)
            .setTitle("Order Details")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, CustomersLogin::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToOrderPickup() {
        val intent = Intent(this, CustomersMenu::class.java)
        startActivity(intent)
    }

    private fun navigateToProfile() {
        startActivity(Intent(this, CustomersProfile::class.java))
    }

    private fun navigateToVouchers() {
        startActivity(Intent(this, CustomersVoucher::class.java))
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
        loadPreviousOrders()
    }
}