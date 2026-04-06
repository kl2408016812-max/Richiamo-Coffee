package com.example.fyp1225

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.model.Order

class ActiveOrderAdapter(
    private val orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<ActiveOrderAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_active_orders, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.bind(order)
        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount(): Int = orders.size

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        private val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        private val tvItems: TextView = itemView.findViewById(R.id.tvItems)
        private val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(order: Order) {
            // 🔥 USE easyOrderId as the main ID
            val easyId = order.easyOrderId
            Log.d("ActiveOrderAdapter", "Displaying easyOrderId: $easyId")

            // Display last 8 characters of easyOrderId
            val displayId = if (easyId.length > 8) easyId.takeLast(8) else easyId
            tvOrderId.text = if (displayId.isNotEmpty()) "Order #$displayId" else "Order #Unknown"

            // Date & Time
            val dateTime = if (!order.pickupDateTime.isNullOrEmpty()) {
                order.pickupDateTime
            } else if (!order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty()) {
                "${order.orderDate} ${order.orderTime}"
            } else {
                "Date not available"
            }
            tvOrderDate.text = dateTime

            // Items count
            tvItems.text = "${order.items.size} item(s)"

            // Total amount
            tvTotal.text = "RM${String.format("%.2f", order.totalAmount)}"

            // Status
            val status = order.status ?: "pending"
            tvStatus.text = status.uppercase()

            when (status.lowercase()) {
                "pending" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#FFA500"))
                "confirmed", "accepted" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#2196F3"))
                "preparing" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                "ready" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#8BC34A"))
                else -> tvStatus.setTextColor(android.graphics.Color.parseColor("#666666"))
            }
        }
    }
}