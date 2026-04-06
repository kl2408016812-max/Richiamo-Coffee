package com.example.fyp1225

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import com.example.fyp1225.model.Order

class StaffOrderHistoryAdapter(
    private val orders: List<Order>
) : RecyclerView.Adapter<StaffOrderHistoryAdapter.OrderViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardOrder: CardView = itemView.findViewById(R.id.cardOrder)
        val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
        val tvItemNames: TextView = itemView.findViewById(R.id.tvItemNames)  // ✅ Tukar dari tvItemCount
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.staff_item_order_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        // Order ID
        val displayId = order.easyOrderId?.takeLast(8) ?: order.orderId?.takeLast(8) ?: "Unknown"
        holder.tvOrderId.text = "Order #$displayId"

        // ✅ Customer Name - NOW SHOWS REAL NAME, NOT "GUEST"
        holder.tvCustomerName.text = order.customerName ?: "Guest"  // Masih ada fallback

        // Item Names
        val itemsList = order.items?.joinToString(limit = 3) { item ->
            val itemName = item.name ?: item.itemName ?: "Item"
            "${item.quantity}x $itemName"
        } ?: "No items"

        holder.tvItemNames.text = itemsList + if ((order.items?.size ?: 0) > 3) "..." else ""

        // Format date
        val dateTime = formatOrderDateTime(order)
        holder.tvOrderDate.text = dateTime

        // Total amount
        holder.tvTotalAmount.text = String.format("RM %.2f", order.totalAmount)

        // Status
        holder.tvStatus.text = order.status.uppercase()
        setStatusColor(holder.tvStatus, order.status)
    }
    private fun formatOrderDateTime(order: Order): String {
        return when {
            !order.pickupDateTime.isNullOrEmpty() -> order.pickupDateTime
            !order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty() ->
                "${order.orderDate} ${order.orderTime}"
            else -> "Date not available"
        }
    }

    private fun setStatusColor(textView: TextView, status: String) {
        val color = when (status.lowercase()) {
            "completed" -> android.graphics.Color.parseColor("#4CAF50")
            "pending" -> android.graphics.Color.parseColor("#FF9800")
            "cancelled" -> android.graphics.Color.parseColor("#F44336")
            "preparing" -> android.graphics.Color.parseColor("#2196F3")
            "confirmed", "accepted" -> android.graphics.Color.parseColor("#2196F3")
            "ready" -> android.graphics.Color.parseColor("#8BC34A")
            else -> android.graphics.Color.parseColor("#757575")
        }
        textView.setTextColor(color)
    }

    override fun getItemCount() = orders.size
}