package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.fyp1225.model.OrderItem
import com.example.fyp1225.R
import androidx.recyclerview.widget.RecyclerView

class CustomersOrderAdapter(
    private val orderItems: List<OrderItem>  // Hanya 1 parameter
) : RecyclerView.Adapter<CustomersOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvItemQuantity)
        val tvPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        // val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_order_summary, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orderItems[position]

        holder.tvItemName.text = item.itemName
        holder.tvQuantity.text = "x${item.quantity}"
        holder.tvPrice.text = String.format("RM %.2f", item.price)

        val subtotal = item.quantity * item.price
      //   holder.tvSubtotal.text = String.format("RM %.2f", subtotal)
    }

    override fun getItemCount() = orderItems.size
}