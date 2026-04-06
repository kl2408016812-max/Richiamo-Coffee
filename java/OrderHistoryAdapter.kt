package com.example.fyp1225.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.Order

class OrderHistoryAdapter(
    private val orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_order_history, parent, false)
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
        private val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
        private val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        private val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(order: Order) {
            val orderId = order.easyOrderId
            tvOrderId.text = "Order #${orderId.takeLast(8)}"
            tvCustomerName.text = order.customerName ?: "Guest"

            val dateTime = when {
                !order.pickupDateTime.isNullOrEmpty() -> order.pickupDateTime
                !order.orderDate.isNullOrEmpty() && !order.orderTime.isNullOrEmpty() ->
                    "${order.orderDate} ${order.orderTime}"
                else -> "Date not available"
            }
            tvOrderDate.text = dateTime
            tvTotalAmount.text = String.format("RM %.2f", order.totalAmount)

            val status = order.status?.uppercase() ?: "UNKNOWN"
            tvStatus.text = status

            // 🔥 Status colors for both completed and cancelled
            when (order.status?.lowercase()) {
                "completed" -> tvStatus.setTextColor(itemView.context.getColor(R.color.green))
                "cancelled" -> tvStatus.setTextColor(itemView.context.getColor(R.color.red))
                "pending" -> tvStatus.setTextColor(itemView.context.getColor(R.color.orange))
                else -> tvStatus.setTextColor(itemView.context.getColor(R.color.grey))
            }
        }
    }
}