package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fyp1225.R
import com.example.fyp1225.model.MenuItem
import com.example.fyp1225.model.CartItem

class CustomersMenuAdapter(
    private val menuList: List<MenuItem>,
    private val cartItems: MutableList<CartItem>,
    private val onCartUpdated: () -> Unit
) : RecyclerView.Adapter<CustomersMenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivImage: ImageView = itemView.findViewById(R.id.ivMenuItem)
        val tvName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvItemCategory)
        val tvPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnMinus: Button = itemView.findViewById(R.id.btnMinus)
        val btnPlus: Button = itemView.findViewById(R.id.btnPlus)
        val tvItemTotal: TextView = itemView.findViewById(R.id.tvItemTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val menuItem = menuList[position]

        // Find if this item is already in cart
        val cartItem = cartItems.find { it.id == menuItem.id }
        val quantity = cartItem?.quantity ?: 0

        // Set data
        holder.tvName.text = menuItem.name
        holder.tvCategory.text = menuItem.category
        holder.tvPrice.text = String.format("RM %.2f", menuItem.price)

        // Set quantity and visibility
        holder.tvQuantity.text = quantity.toString()

        if (quantity > 0) {
            // Show full controls when item in cart
            holder.tvQuantity.visibility = View.VISIBLE
            holder.btnMinus.visibility = View.VISIBLE

            // Show item total
            val itemTotal = menuItem.price * quantity
            holder.tvItemTotal.text = String.format("RM %.2f", itemTotal)
            holder.tvItemTotal.visibility = View.VISIBLE
        } else {
            // Hide controls when item not in cart
            holder.tvQuantity.visibility = View.GONE
            holder.btnMinus.visibility = View.GONE
            holder.tvItemTotal.visibility = View.GONE
        }

        // Load image
        if (menuItem.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(menuItem.imageUrl)
                .placeholder(R.drawable.coffee)
                .error(R.drawable.coffee)
                .into(holder.ivImage)
        } else {
            holder.ivImage.setImageResource(R.drawable.coffee)
        }

        // Plus button click
        holder.btnPlus.setOnClickListener {
            val existingCartItem = cartItems.find { it.id == menuItem.id }

            if (existingCartItem != null) {
                existingCartItem.quantity++
            } else {
                cartItems.add(
                    CartItem(
                        id = menuItem.id,
                        name = menuItem.name,
                        price = menuItem.price,
                        quantity = 1,
                        imageUrl = menuItem.imageUrl,
                        category = menuItem.category
                    )
                )
            }

            notifyItemChanged(position)
            onCartUpdated.invoke()
        }

        // Minus button click
        holder.btnMinus.setOnClickListener {
            val existingCartItem = cartItems.find { it.id == menuItem.id }

            if (existingCartItem != null) {
                if (existingCartItem.quantity > 1) {
                    existingCartItem.quantity--
                } else {
                    cartItems.remove(existingCartItem)
                }

                notifyItemChanged(position)
                onCartUpdated.invoke()
            }
        }
    }

    override fun getItemCount() = menuList.size
}