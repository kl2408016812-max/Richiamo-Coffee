package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.fyp1225.adapter.OrderSummaryAdapter
import com.example.fyp1225.model.CartItem
import java.text.SimpleDateFormat
import java.util.*

class OrderSummary : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnPlaceOrder: Button

    private val cartItems = mutableListOf<CartItem>()
    private var totalPrice = 0.0
    private lateinit var orderAdapter: OrderSummaryAdapter
    private val gson = Gson()
    private val TAG = "OrderSummary"

    private val db = FirebaseFirestore.getInstance()

    // SharedPreferences untuk simpan cart
    private val cartPrefs by lazy { getSharedPreferences("CartPrefs", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_order_summary)

        try {
            initViews()
            setupToolbar()
            getDataFromIntent()
            setupRecyclerView()
            setupClickListeners()
            updateUI()
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        rvOrderItems = findViewById(R.id.rvOrderItems)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Order Summary"

        // Back button: SAVE cart before going back
        toolbar.setNavigationOnClickListener {
            saveCartToPreferences()
            goBackToMenu()
        }
    }

    private fun getDataFromIntent() {
        val cartItemsJson = intent.getStringExtra("cart_items_json")
        totalPrice = intent.getDoubleExtra("total_price", 0.0)

        if (cartItemsJson != null && cartItemsJson.isNotEmpty()) {
            try {
                val type = object : TypeToken<List<CartItem>>() {}.type
                val items: List<CartItem> = gson.fromJson(cartItemsJson, type)
                cartItems.clear()
                cartItems.addAll(items)

                // Recalculate total from items
                totalPrice = cartItems.sumOf { it.price * it.quantity }

                Log.d(TAG, "✅ Loaded ${cartItems.size} items from intent")
                Log.d(TAG, "✅ Total: $totalPrice")
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing cart items: ${e.message}")
                Toast.makeText(this, "Error loading cart", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            Log.d(TAG, "No intent data, trying to load from preferences")
            loadCartFromPreferences()
        }
    }

    // ========== SAVE CART TO SHAREDPREFERENCES ==========
    private fun saveCartToPreferences() {
        if (cartItems.isNotEmpty()) {
            val cartJson = gson.toJson(cartItems)
            cartPrefs.edit().putString("saved_cart", cartJson).apply()
            cartPrefs.edit().putFloat("saved_total", totalPrice.toFloat()).apply()
            Log.d(TAG, "💾 Cart SAVED: ${cartItems.size} items, Total: RM $totalPrice")
        } else {
            Log.d(TAG, "Cart empty, not saving")
        }
    }

    private fun loadCartFromPreferences() {
        val cartJson = cartPrefs.getString("saved_cart", "")

        if (!cartJson.isNullOrEmpty()) {
            try {
                val type = object : TypeToken<List<CartItem>>() {}.type
                val items: List<CartItem> = gson.fromJson(cartJson, type)
                cartItems.clear()
                cartItems.addAll(items)
                totalPrice = cartPrefs.getFloat("saved_total", 0f).toDouble()

                // If total from prefs is 0, recalculate
                if (totalPrice == 0.0 && cartItems.isNotEmpty()) {
                    totalPrice = cartItems.sumOf { it.price * it.quantity }
                }

                Log.d(TAG, "📦 Cart LOADED from prefs: ${cartItems.size} items, Total: RM $totalPrice")

                // Refresh UI
                orderAdapter?.notifyDataSetChanged()
                updateUI()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading cart: ${e.message}")
            }
        } else {
            Log.d(TAG, "No saved cart found")
        }
    }

    private fun clearSavedCart() {
        cartPrefs.edit().remove("saved_cart").apply()
        cartPrefs.edit().remove("saved_total").apply()
        Log.d(TAG, "🗑️ Saved cart cleared")
    }
    // ========== END ==========

    private fun setupRecyclerView() {
        orderAdapter = OrderSummaryAdapter(cartItems) {
            calculateTotal()
        }
        rvOrderItems.layoutManager = LinearLayoutManager(this)
        rvOrderItems.adapter = orderAdapter
    }

    private fun calculateTotal() {
        totalPrice = cartItems.sumOf { it.price * it.quantity }
        tvTotalPrice.text = String.format("RM %.2f", totalPrice)
        Log.d(TAG, "Recalculated total: RM $totalPrice")
    }

    private fun setupClickListeners() {
        btnPlaceOrder.setOnClickListener {
            createOrderInFirestore()
        }
    }

    private fun updateUI() {
        tvTotalPrice.text = String.format("RM %.2f", totalPrice)
    }

    private fun goBackToMenu() {
        // Go back to CustomersMenu
        val intent = Intent(this, CustomersMenu::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun addPointsToUser(userId: String, totalAmount: Double) {
        val pointsEarned = (totalAmount * 10).toInt()
        if (pointsEarned <= 0) return

        val userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val currentPoints = userPrefs.getInt("user_points", 0)
        val newPoints = currentPoints + pointsEarned
        userPrefs.edit().putInt("user_points", newPoints).apply()

        db.collection("users").document(userId)
            .update("points", newPoints)
            .addOnSuccessListener {
                Log.d(TAG, "✅ Added $pointsEarned points")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to update points: ${e.message}")
            }
    }

    private fun createOrderInFirestore() {
        btnPlaceOrder.isEnabled = false
        btnPlaceOrder.text = "Processing..."

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
            btnPlaceOrder.isEnabled = true
            btnPlaceOrder.text = "Place Order"
            return
        }

        val currentDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val easyOrderId = generateEasyOrderId()

        val customerPrefs = getSharedPreferences("CustomerPref", MODE_PRIVATE)
        val customerName = customerPrefs.getString("customer_name", "Guest") ?: "Guest"
        val customerPhone = customerPrefs.getString("customer_phone", "") ?: ""

        Log.d(TAG, "📦 Creating Order ID: $easyOrderId, Total: RM $totalPrice")

        val orderData = hashMapOf(
            "easyOrderId" to easyOrderId,
            "orderId" to easyOrderId,
            "customerId" to userId,
            "customerName" to customerName,
            "customerPhone" to customerPhone,
            "items" to cartItems.map { item ->
                hashMapOf(
                    "menuItemId" to item.id,
                    "name" to item.name,
                    "price" to item.price,
                    "quantity" to item.quantity,
                    "imageUrl" to item.imageUrl
                )
            },
            "totalAmount" to totalPrice,
            "status" to "pending",
            "paymentStatus" to "unpaid",
            "paymentMethod" to "",
            "orderDate" to currentDateTime.split(" ")[0],
            "orderTime" to currentDateTime.split(" ")[1],
            "createdAt" to com.google.firebase.Timestamp.now()
        )

        db.collection("orders")
            .document(easyOrderId)
            .set(orderData)
            .addOnSuccessListener {
                Log.d(TAG, "✅ Order created: $easyOrderId")
                addPointsToUser(userId, totalPrice)
                customerPrefs.edit().putString("last_order_id", easyOrderId).apply()

                // Clear saved cart after successful order
                clearSavedCart()

                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show()

                val intent = Intent(this, CustomersPickup::class.java)
                intent.putExtra("ORDER_ID", easyOrderId)
                intent.putExtra("TOTAL_AMOUNT", totalPrice)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                btnPlaceOrder.isEnabled = true
                btnPlaceOrder.text = "Place Order"
            }
    }

    private fun generateEasyOrderId(): String {
        val dateFormat = SimpleDateFormat("ddMM", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val randomNum = (100..999).random()
        return "R$dateStr-$randomNum"
    }

    override fun onBackPressed() {
        saveCartToPreferences()
        goBackToMenu()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isFinishing && cartItems.isNotEmpty()) {
            saveCartToPreferences()
        }
    }
}