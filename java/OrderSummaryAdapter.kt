package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fyp1225.R
import com.example.fyp1225.model.CartItem

class OrderSummaryAdapter(
    private val cartItems: MutableList<CartItem>,
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<OrderSummaryAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnIncrease: View = itemView.findViewById(R.id.btnIncrease)
        val btnDecrease: View = itemView.findViewById(R.id.btnDecrease)
        val tvItemTotal: TextView = itemView.findViewById(R.id.tvItemTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_order_summary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = cartItems[position]

        // Load image using Glide
        try {
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.coffee)
                .into(holder.ivItemImage)
        } catch (e: Exception) {
            // Fallback if Glide fails
            holder.ivItemImage.setImageResource(R.drawable.coffee)
        }

        holder.tvItemName.text = item.name
        holder.tvItemPrice.text = String.format("RM %.2f", item.price)
        holder.tvQuantity.text = item.quantity.toString()

        val itemTotal = item.price * item.quantity
        holder.tvItemTotal.text = String.format("RM %.2f", itemTotal)

        // Increase quantity
        holder.btnIncrease.setOnClickListener {
            if (item.quantity < 99) {
                item.quantity++
                holder.tvQuantity.text = item.quantity.toString()
                holder.tvItemTotal.text = String.format("RM %.2f", item.price * item.quantity)
                onQuantityChanged()
            }
        }

        // Decrease quantity
        holder.btnDecrease.setOnClickListener {
            if (item.quantity > 1) {
                item.quantity--
                holder.tvQuantity.text = item.quantity.toString()
                holder.tvItemTotal.text = String.format("RM %.2f", item.price * item.quantity)
                onQuantityChanged()
            }
        }
    }

    override fun getItemCount() = cartItems.size
}