package com.example.fyp1225

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.fyp1225.adapter.StaffOrderAdapter
import com.example.fyp1225.model.Order
import java.text.SimpleDateFormat
import java.util.*

class StaffViewOrders : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var tabLayout: TabLayout
    private lateinit var rvOrders: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var btnSelectDate: Button
    private lateinit var chipSelectedDate: Chip
    private lateinit var tvSelectedDate: TextView
    // REMOVE progressBar - not in layout

    private lateinit var ordersAdapter: StaffOrderAdapter
    private val ordersList = mutableListOf<Order>()
    private val db = FirebaseFirestore.getInstance()
    private var ordersListener: ListenerRegistration? = null
    private val TAG = "StaffManageOrder"

    private var currentTabPosition = 0
    private var selectedDate: String? = null
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_view_order)

        initViews()
        setupToolbar()
        setupTabLayout()
        setupRecyclerView()
        setupClickListeners()
        loadOrders()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        tabLayout = findViewById(R.id.tabLayout)
        rvOrders = findViewById(R.id.rvOrders)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        chipSelectedDate = findViewById(R.id.chipSelectedDate)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        // Remove progressBar initialization
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupTabLayout() {
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let {
                    currentTabPosition = it.position
                    Log.d(TAG, "Tab selected: ${getStatusFromTabPosition(currentTabPosition)}")
                    loadOrders()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerView() {
        ordersAdapter = StaffOrderAdapter(ordersList) { order ->
            val intent = Intent(this, StaffOrderDetail::class.java)
            intent.putExtra("ORDER_ID", order.easyOrderId)
            startActivity(intent)
        }
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = ordersAdapter
    }

    private fun setupClickListeners() {
        btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        chipSelectedDate.setOnCloseIconClickListener {
            clearDateFilter()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val selectedDateStr = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
            selectedDate = selectedDateStr
            updateDateFilterUI(selectedDateStr)
            loadOrders()
        }, year, month, day).show()
    }

    private fun updateDateFilterUI(date: String) {
        chipSelectedDate.text = date
        chipSelectedDate.visibility = View.VISIBLE
        tvSelectedDate.visibility = View.GONE
        btnSelectDate.text = "📅 Change Date"
    }

    private fun clearDateFilter() {
        selectedDate = null
        chipSelectedDate.visibility = View.GONE
        tvSelectedDate.visibility = View.GONE
        btnSelectDate.text = "📅 Select Date"
        loadOrders()
    }

    private fun loadOrders() {
        // Remove showLoading call or implement without progressBar
        rvOrders.visibility = View.GONE
        tvEmptyState.visibility = View.GONE

        val status = getStatusFromTabPosition(currentTabPosition)
        Log.d(TAG, "=== LOADING ORDERS ===")
        Log.d(TAG, "Status: $status")
        Log.d(TAG, "Selected date: $selectedDate")

        ordersListener?.remove()

        var query = db.collection("orders")
            .whereEqualTo("status", status)
            .whereEqualTo("paymentStatus", "paid")

        if (!selectedDate.isNullOrEmpty()) {
            query = query.whereEqualTo("pickupDate", selectedDate)
        }

        ordersListener = query.addSnapshotListener { snapshot, error ->
            // Remove showLoading(false)
            rvOrders.visibility = View.VISIBLE

            if (error != null) {
                Log.e(TAG, "❌ Error loading orders: ${error.message}")
                showEmptyState(true)
                return@addSnapshotListener
            }

            ordersList.clear()

            if (snapshot != null && !snapshot.isEmpty) {
                Log.d(TAG, "✅ Found ${snapshot.size()} orders")

                for (document in snapshot.documents) {
                    try {
                        val order = document.toObject(Order::class.java)
                        order?.let {
                            it.easyOrderId = document.id
                            ordersList.add(it)
                            Log.d(TAG, "📦 Order: ${it.easyOrderId}, status: ${it.status}, payment: ${it.paymentStatus}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing order: ${e.message}")
                    }
                }

                Log.d(TAG, "📊 Total orders in list: ${ordersList.size}")
                ordersAdapter.notifyDataSetChanged()
                showEmptyState(ordersList.isEmpty())
            } else {
                Log.d(TAG, "📭 No orders found for status: $status")
                showEmptyState(true)
            }
        }
    }

    private fun getStatusFromTabPosition(position: Int): String {
        return when (position) {
            0 -> "pending"
            1 -> "confirmed"
            2 -> "preparing"
            3 -> "ready"
            4 -> "completed"
            else -> "pending"
        }
    }

    private fun showEmptyState(show: Boolean) {
        if (show) {
            tvEmptyState.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            rvOrders.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ordersListener?.remove()
    }
}