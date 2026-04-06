package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.fyp1225.adapter.OrderAdapter
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import com.example.fyp1225.model.Order

class OrderListFragment : Fragment() {

    // Declare views dengan nullable (cara selamat)
    private var _binding: View? = null
    private val binding get() = _binding!!

    private lateinit var rvOrders: RecyclerView
    private lateinit var tvNoOrders: TextView  // Declare sini

    private lateinit var orderAdapter: OrderAdapter
    private val ordersList = mutableListOf<Order>()

    private lateinit var database: FirebaseDatabase
    private lateinit var ordersRef: DatabaseReference

    private var orderType: String = "all"

    companion object {
        fun newInstance(type: String): OrderListFragment {
            val fragment = OrderListFragment()
            val args = Bundle()
            args.putString("order_type", type)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            orderType = it.getString("order_type", "all")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate layout
        _binding = inflater.inflate(R.layout.fragment_order_list, container, false)
        val view = _binding!!

        // IMPORTANT: Initialize ALL views here
        rvOrders = view.findViewById(R.id.rvOrders)
        tvNoOrders = view.findViewById(R.id.tvNoOrders)  // <-- LINE 59 FIXED

        setupRecyclerView()
        setupFirebase()
        loadOrders()

        return view
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(ordersList) { order ->
            onOrderClicked(order)
        }

        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        rvOrders.adapter = orderAdapter
    }

    private fun setupFirebase() {
        database = FirebaseDatabase.getInstance()
        ordersRef = database.getReference("orders")
    }

    private fun loadOrders() {
        ordersRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                ordersList.clear()

                for (customerSnapshot in snapshot.children) {
                    for (orderSnapshot in customerSnapshot.children) {
                        val order = orderSnapshot.getValue(Order::class.java)
                        order?.let {
                            it.customerId = customerSnapshot.key ?: ""

                            if (orderType == "all" || it.status.lowercase() == orderType) {
                                ordersList.add(it)
                            }
                        }
                    }
                }

                ordersList.sortByDescending { it.orderDate + " " + it.orderTime }

                orderAdapter.notifyDataSetChanged()
                updateEmptyState()
            }

            override fun onCancelled(error: DatabaseError) {
                // tvNoOrders is accessible here because it's initialized
                tvNoOrders.text = "Error loading orders: ${error.message}"
                tvNoOrders.visibility = View.VISIBLE
                rvOrders.visibility = View.GONE
            }
        })
    }

    private fun updateEmptyState() {
        if (ordersList.isEmpty()) {
            tvNoOrders.text = when (orderType) {
                "pending" -> "No pending orders"
                "preparing" -> "No orders being prepared"
                "ready" -> "No orders ready for pickup"
                "completed" -> "No completed orders"
                else -> "No orders found"
            }
            tvNoOrders.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvNoOrders.visibility = View.GONE
            rvOrders.visibility = View.VISIBLE
        }
    }

    private fun onOrderClicked(order: Order) {
        val intent = Intent(requireContext(), StaffOrderDetail::class.java)
        intent.putExtra("ORDER_ID", order.orderId)
        intent.putExtra("CUSTOMER_ID", order.customerId)
        startActivity(intent)
    }

    fun refreshOrders() {
        loadOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}