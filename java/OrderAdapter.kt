package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.Order

class OrderAdapter(
    private val orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {  // ✅ Extend RecyclerView.Adapter

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    // ✅ WAJIB: onCreateViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_order, parent, false)
        return OrderViewHolder(view)
    }

    // ✅ WAJIB: onBindViewHolder
    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        holder.tvOrderId.text = order.orderId?.takeLast(8) ?:
                order.easyOrderId?.takeLast(8) ?:
                "Unknown"
        holder.tvCustomerName.text = order.customerName ?: "Guest"

        val dateTime = when {
            !order.pickupDateTime.isNullOrEmpty() -> order.pickupDateTime
            !order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty() ->
                "${order.orderDate} ${order.orderTime}"
            else -> "Date not available"
        }
        holder.tvOrderDate.text = dateTime

        holder.tvTotalAmount.text = String.format("RM %.2f", order.totalAmount)
        holder.tvStatus.text = order.status.uppercase()

        // Handle click
        holder.itemView.setOnClickListener {
            onItemClick(order)
        }
    }

    // ✅ WAJIB: getItemCount
    override fun getItemCount(): Int = orders.size
}