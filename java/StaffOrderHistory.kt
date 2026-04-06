package com.example.fyp1225

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.fyp1225.StaffOrderHistoryAdapter  // Import adapter
import com.example.fyp1225.model.Order
import java.text.SimpleDateFormat
import java.util.*

class StaffOrderHistory : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var rvOrderHistory: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvTotalOrders: TextView
    private lateinit var tvTotalRevenue: TextView
    private lateinit var btnSelectDate: Button
    private lateinit var chipSelectedDate: Chip

    private lateinit var orderAdapter: StaffOrderHistoryAdapter
    private val allOrdersList = mutableListOf<Order>()
    private val filteredList = mutableListOf<Order>()
    private val db = FirebaseFirestore.getInstance()
    private var ordersListener: ListenerRegistration? = null
    private val TAG = "StaffOrderHistory"

    private var selectedDate: String? = null
    private val firestoreDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_order_history)

        initViews()
        setupToolbar()
        setupDatePicker()
        setupRecyclerView()
        loadOrders()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        rvOrderHistory = findViewById(R.id.rvOrderHistory)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvTotalOrders = findViewById(R.id.tvTotalOrders)
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        chipSelectedDate = findViewById(R.id.chipSelectedDate)

        chipSelectedDate.visibility = View.GONE
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Order History"
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDatePicker() {
        btnSelectDate.setOnClickListener {
            showDatePickerDialog()
        }

        chipSelectedDate.setOnCloseIconClickListener {
            clearDateFilter()
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            val selectedDateObj = calendar.time

            selectedDate = firestoreDateFormat.format(selectedDateObj)
            updateDateDisplay(selectedDateObj)
            filterOrdersByDate()

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun updateDateDisplay(date: Date) {
        val fullDate = displayDateFormat.format(date)

        chipSelectedDate.text = "📅 $fullDate"
        chipSelectedDate.visibility = View.VISIBLE
    }

    private fun clearDateFilter() {
        selectedDate = null
        chipSelectedDate.visibility = View.GONE
        filterOrdersByDate()
        Toast.makeText(this, "Showing all completed orders", Toast.LENGTH_SHORT).show()
    }

    private fun setupRecyclerView() {
        // ✅ FIXED: Hanya hantar 1 parameter - BUANG onItemClick
        orderAdapter = StaffOrderHistoryAdapter(
            orders = filteredList
        )
        rvOrderHistory.layoutManager = LinearLayoutManager(this)
        rvOrderHistory.adapter = orderAdapter
    }

    private fun loadOrders() {
        ordersListener = db.collection("orders")
            .whereEqualTo("status", "completed")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error loading orders: ${error.message}")
                    Toast.makeText(this, "Error loading orders", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    allOrdersList.clear()

                    for (document in snapshot.documents) {
                        try {
                            val order = document.toObject(Order::class.java)?.copy(id = document.id)
                            if (order != null) {
                                allOrdersList.add(order)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing order: ${e.message}")
                        }
                    }

                    calculateTotals()
                    filterOrdersByDate()
                }
            }
    }

    private fun calculateTotals() {
        tvTotalOrders.text = allOrdersList.size.toString()
        val totalRevenue = allOrdersList.sumOf { it.totalAmount }
        tvTotalRevenue.text = String.format("RM %.2f", totalRevenue)
    }

    private fun filterOrdersByDate() {
        filteredList.clear()

        if (selectedDate != null) {
            filteredList.addAll(allOrdersList.filter { order ->
                order.orderDate == selectedDate
            })
        } else {
            filteredList.addAll(allOrdersList)
        }

        orderAdapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (filteredList.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            rvOrderHistory.visibility = View.GONE
        } else {
            layoutEmptyState.visibility = View.GONE
            rvOrderHistory.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ordersListener?.remove()
    }
}