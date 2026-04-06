package com.example.fyp1225

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RoleSelection : AppCompatActivity() {

    private lateinit var btnCustomers: Button
    private lateinit var btnStaff: Button
    private lateinit var btnCustomerProfile: TextView
    private lateinit var btnStaffProfile: TextView
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.role_selection)

        sharedPreferences = getSharedPreferences("CustomerPref", MODE_PRIVATE)

        // 🔥 Check if customer is already logged in
        val isCustomerLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
        val firebaseUser = FirebaseAuth.getInstance().currentUser

        if (isCustomerLoggedIn && firebaseUser != null) {
            // Already logged in, go directly to dashboard
            startActivity(Intent(this, CustomersDashboard::class.java))
            finish()
            return
        }

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        btnCustomers = findViewById(R.id.btnCustomers)
        btnStaff = findViewById(R.id.btnStaff)
        btnCustomerProfile = findViewById(R.id.btnUserprofile)
        btnStaffProfile = findViewById(R.id.btnStaffProfile)
    }

    private fun setupClickListeners() {
        btnCustomers.setOnClickListener {
            navigateToCustomersLogin()
        }

        btnStaff.setOnClickListener {
            navigateToStaffLogin()
        }

        btnCustomerProfile.setOnClickListener {
            navigateToCustomersLogin()
        }

        btnStaffProfile.setOnClickListener {
            navigateToStaffLogin()
        }
    }

    private fun navigateToCustomersLogin() {
        val intent = Intent(this, CustomersLogin::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToStaffLogin() {
        val intent = Intent(this, StaffLogin::class.java)
        startActivity(intent)
        finish()
    }
}