package com.example.fyp1225

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class StaffLogin : AppCompatActivity() {

    private lateinit var editTextEmail: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        // Fixed staff credentials
        private const val STAFF_EMAIL = "staff@richiamo.com"
        private const val STAFF_PASSWORD = "staff123"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_login)

        initViews()
        sharedPreferences = getSharedPreferences("StaffPref", MODE_PRIVATE)

        // Clear any existing login session
        sharedPreferences.edit().clear().apply()

        btnLogin.setOnClickListener {
            attemptLogin()
        }
    }

    private fun initViews() {
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun attemptLogin() {
        val email = editTextEmail.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        // Basic validation
        if (TextUtils.isEmpty(email)) {
            editTextEmail.error = "Email is required"
            editTextEmail.requestFocus()
            return
        }

        if (TextUtils.isEmpty(password)) {
            editTextPassword.error = "Password is required"
            editTextPassword.requestFocus()
            return
        }

        // Show loading
        progressBar.visibility = View.VISIBLE
        btnLogin.isEnabled = false

        // Simulate network delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            // Check against fixed credentials
            if (email == STAFF_EMAIL && password == STAFF_PASSWORD) {
                performSuccessfulLogin(email)
            } else {
                progressBar.visibility = View.GONE
                btnLogin.isEnabled = true
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_LONG).show()
            }
        }, 500)
    }

    private fun performSuccessfulLogin(email: String) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", true)
        editor.putString("userRole", "staff")
        editor.putString("staffEmail", email)
        editor.apply()

        progressBar.visibility = View.GONE
        btnLogin.isEnabled = true

        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
        navigateToDashboard()
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, StaffDashboard::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // COMMENT OUT OR REMOVE THIS ENTIRE METHOD
    /*
    override fun onBackPressed() {
        android.util.Log.d("StaffLogin", "onBackPressed called")
        super.onBackPressed()
        android.util.Log.d("StaffLogin", "After super.onBackPressed")
        val intent = Intent(this, RoleSelection::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
    */
}