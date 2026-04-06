package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView  // ADD THIS
import android.widget.TextView
import android.widget.Toast
import com.google.gson.reflect.TypeToken
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapter.CustomersMenuAdapter
import com.example.fyp1225.model.MenuItem
import com.example.fyp1225.model.CartItem
import com.google.gson.Gson

class CustomersMenu : AppCompatActivity() {

    private lateinit var rvMenu: RecyclerView
    private lateinit var tvSelectedCategory: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnViewOrder: Button
    private lateinit var ivBack: ImageView  // ADD THIS

    // Category buttons
    private lateinit var btnAllItems: Button
    private lateinit var btnHot: Button
    private lateinit var btnCold: Button
    private lateinit var btnIceBlended: Button
    private lateinit var btnSmoothies: Button
    private lateinit var btnSetNasi: Button
    private lateinit var btnNasiLemak: Button
    private lateinit var btnNoodleSeries: Button
    private lateinit var btnSidesSnacks: Button

    private val fullMenuList = mutableListOf<MenuItem>()
    private val filteredMenuList = mutableListOf<MenuItem>()
    private lateinit var adapter: CustomersMenuAdapter
    private val db = FirebaseFirestore.getInstance()

    private var currentCategory = "All Items"
    private var totalPrice = 0.0
    private val TAG = "CustomersMenu"
    private val cartPrefs by lazy { getSharedPreferences("CartPrefs", MODE_PRIVATE) }
    private val gson = Gson()
    private val cartItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_menu)

        try {
            initViews()
            setupBackButton()  // Setup back button
            setupRecyclerView()
            loadMenuItems()
            loadSavedCart()
            setupClickListeners()

            // Set default ke All Items
            tvSelectedCategory.text = "All Items"
            updateButtonColors("All Items")

        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initViews() {
        rvMenu = findViewById(R.id.rvMenuItems)
        tvSelectedCategory = findViewById(R.id.tvSelectedCategory)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnViewOrder = findViewById(R.id.btnViewOrder)
        ivBack = findViewById(R.id.ivBack)  // ADD THIS

        // Initialize ALL category buttons from XML
        btnAllItems = findViewById(R.id.btnAllItems)
        btnHot = findViewById(R.id.btnHotBeverage)
        btnCold = findViewById(R.id.btnColdBeverages)
        btnIceBlended = findViewById(R.id.btnIceBlended)
        btnSmoothies = findViewById(R.id.btnSmoothies)
        btnSetNasi = findViewById(R.id.btnSetNasi)
        btnNasiLemak = findViewById(R.id.btnNasiLemak)
        btnNoodleSeries = findViewById(R.id.btnNoodleSeries)
        btnSidesSnacks = findViewById(R.id.btnSidesSnacks)
    }

    private fun setupBackButton() {
        ivBack.setOnClickListener {
            try {
                Log.d(TAG, "Back button clicked - navigating to CustomersDashboard")
                val intent = Intent(this, CustomersDashboard::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            } catch (e: Exception) {
                Log.e(TAG, "Error navigating back: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Handle hardware back button too
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, CustomersDashboard::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun setupRecyclerView() {
        adapter = CustomersMenuAdapter(
            menuList = filteredMenuList,
            cartItems = cartItems,
            onCartUpdated = {
                calculateTotal()
            }
        )
        rvMenu.layoutManager = LinearLayoutManager(this)
        rvMenu.adapter = adapter
    }

    private fun calculateTotal() {
        totalPrice = cartItems.sumOf { it.price * it.quantity }
        tvTotalPrice.text = String.format("RM %.2f", totalPrice)
    }

    private fun loadMenuItems() {
        db.collection("menu")
            .whereEqualTo("available", true)
            .get()
            .addOnSuccessListener { documents ->
                fullMenuList.clear()
                for (doc in documents) {
                    val item = MenuItem(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        category = doc.getString("category") ?: "",
                        description = doc.getString("description") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        available = doc.getBoolean("available") ?: true
                    )
                    fullMenuList.add(item)
                }
                showAllItems()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed: ${e.message}")
                Toast.makeText(this, "Failed to load menu", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupClickListeners() {
        // All Items button
        btnAllItems.setOnClickListener { showAllItems() }

        // Beverage categories
        btnHot.setOnClickListener { filterByCategory("Hot Beverages") }
        btnCold.setOnClickListener { filterByCategory("Cold Beverages") }
        btnIceBlended.setOnClickListener { filterByCategory("Ice Blended") }
        btnSmoothies.setOnClickListener { filterByCategory("Smoothies") }

        // Food categories
        btnSetNasi.setOnClickListener { filterByCategory("Set Nasi") }
        btnNasiLemak.setOnClickListener { filterByCategory("Nasi Lemak") }
        btnNoodleSeries.setOnClickListener { filterByCategory("Noodle Series") }
        btnSidesSnacks.setOnClickListener { filterByCategory("Sides & Snacks") }


        // Order Summary button
        btnViewOrder.setOnClickListener {
            Log.d("CustomersMenu", "View Order button clicked")
            goToOrderSummary()
        }
    }

    private fun showAllItems() {
        currentCategory = "All Items"
        tvSelectedCategory.text = "All Items"
        updateButtonColors("All Items")

        filteredMenuList.clear()
        filteredMenuList.addAll(fullMenuList)
        adapter.notifyDataSetChanged()

        Log.d(TAG, "Showing all ${filteredMenuList.size} items")
    }

    private fun filterByCategory(category: String) {
        currentCategory = category
        tvSelectedCategory.text = category
        updateButtonColors(category)

        filteredMenuList.clear()
        filteredMenuList.addAll(fullMenuList.filter { it.category == category })
        adapter.notifyDataSetChanged()

        Log.d(TAG, "Showing ${filteredMenuList.size} items for $category")
    }

    private fun updateButtonColors(selected: String) {
        // Reset semua buttons
        val buttons = listOf(
            btnAllItems, btnHot, btnCold, btnIceBlended, btnSmoothies,
            btnSetNasi, btnNasiLemak, btnNoodleSeries, btnSidesSnacks
        )

        buttons.forEach {
            it.setBackgroundColor(android.graphics.Color.parseColor("#808080"))
            it.setTextColor(android.graphics.Color.BLACK)
        }

        // Set button yang dipilih
        when (selected) {
            "All Items" -> {
                btnAllItems.setBackgroundColor(android.graphics.Color.BLACK)
                btnAllItems.setTextColor(android.graphics.Color.WHITE)
            }

            "Hot Beverages" -> {
                btnHot.setBackgroundColor(android.graphics.Color.BLACK)
                btnHot.setTextColor(android.graphics.Color.WHITE)
            }

            "Cold Beverages" -> {
                btnCold.setBackgroundColor(android.graphics.Color.BLACK)
                btnCold.setTextColor(android.graphics.Color.WHITE)
            }

            "Ice Blended" -> {
                btnIceBlended.setBackgroundColor(android.graphics.Color.BLACK)
                btnIceBlended.setTextColor(android.graphics.Color.WHITE)
            }

            "Smoothies" -> {
                btnSmoothies.setBackgroundColor(android.graphics.Color.BLACK)
                btnSmoothies.setTextColor(android.graphics.Color.WHITE)
            }

            "Set Nasi" -> {
                btnSetNasi.setBackgroundColor(android.graphics.Color.BLACK)
                btnSetNasi.setTextColor(android.graphics.Color.WHITE)
            }

            "Nasi Lemak" -> {
                btnNasiLemak.setBackgroundColor(android.graphics.Color.BLACK)
                btnNasiLemak.setTextColor(android.graphics.Color.WHITE)
            }

            "Noodle Series" -> {
                btnNoodleSeries.setBackgroundColor(android.graphics.Color.BLACK)
                btnNoodleSeries.setTextColor(android.graphics.Color.WHITE)
            }

            "Sides & Snacks" -> {
                btnSidesSnacks.setBackgroundColor(android.graphics.Color.BLACK)
                btnSidesSnacks.setTextColor(android.graphics.Color.WHITE)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Load cart again when returning from OrderSummary
        loadSavedCart()
    }

    // ========== LOAD CART FROM SHAREDPREFERENCES ==========
    private fun loadSavedCart() {
        val cartJson = cartPrefs.getString("saved_cart", "")
        Log.d("CustomersMenu", "Loading saved cart: ${cartJson?.take(100)}")

        if (!cartJson.isNullOrEmpty()) {
            try {
                val type = object : TypeToken<List<CartItem>>() {}.type
                val items: List<CartItem> = gson.fromJson(cartJson, type)
                cartItems.clear()
                cartItems.addAll(items)

                val totalPrice = cartItems.sumOf { it.price * it.quantity }
                Log.d("CustomersMenu", "📦 Loaded ${cartItems.size} items, Total: RM $totalPrice")

                // Update cart badge if you have one
                updateCartBadge(cartItems.size)

                // Optional: Show toast that cart has items
                if (cartItems.isNotEmpty()) {
                    Toast.makeText(this, "You have ${cartItems.size} item(s) in cart", Toast.LENGTH_SHORT).show()
                }

                // Clear the saved cart after loading (optional)
                // Uncomment if you want to clear after loading
                // clearSavedCart()

            } catch (e: Exception) {
                Log.e("CustomersMenu", "Error loading cart: ${e.message}")
            }
        } else {
            Log.d("CustomersMenu", "No saved cart found")
        }
    }

    private fun clearSavedCart() {
        cartPrefs.edit().remove("saved_cart").apply()
        cartPrefs.edit().remove("saved_total").apply()
        Log.d("CustomersMenu", "🗑️ Saved cart cleared")
    }

    private fun updateCartBadge(count: Int) {
        // Update your cart icon badge here
        // Example:
        // val cartBadge = findViewById<TextView>(R.id.cartBadge)
        // if (count > 0) {
        //     cartBadge.text = count.toString()
        //     cartBadge.visibility = View.VISIBLE
        // } else {
        //     cartBadge.visibility = View.GONE
        // }
    }
    // ========== END ==========

    // When going to OrderSummary, pass current cart items
    private fun goToOrderSummary() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            return
        }

        val cartJson = gson.toJson(cartItems)
        val totalPrice = cartItems.sumOf { it.price * it.quantity }

        val intent = Intent(this, OrderSummary::class.java)
        intent.putExtra("cart_items_json", cartJson)
        intent.putExtra("total_price", totalPrice)
        startActivity(intent)
    }
}