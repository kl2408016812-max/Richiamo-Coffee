package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CustomersSignup : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var progressBar: ProgressBar

    // Input fields
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirm: EditText

    // Security Question
    private lateinit var securityQuestionSpinner: Spinner
    private lateinit var securityAnswerEditText: EditText
    private var selectedQuestion: String = ""

    // Buttons
    private lateinit var btnSignup: Button
    private lateinit var tvLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_signup)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Initialize views
        initViews()

        // Setup security question spinner
        setupSecurityQuestionSpinner()

        // Set click listeners
        setClickListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        etConfirm = findViewById(R.id.etConfirm)
        btnSignup = findViewById(R.id.btnSignup)
        progressBar = findViewById(R.id.progressBar)
        tvLogin = findViewById(R.id.tvLogin)
        securityQuestionSpinner = findViewById(R.id.securityQuestionSpinner)
        securityAnswerEditText = findViewById(R.id.securityAnswerEditText)
    }

    private fun setupSecurityQuestionSpinner() {
        val questions = arrayOf(
            "What is your mother's maiden name?",
            "What was your first pet's name?",
            "What is your favorite book?",
            "What city were you born in?",
            "What is your favorite food?",
            "What was your first school?",
            "What is your dream job?"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, questions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        securityQuestionSpinner.adapter = adapter

        securityQuestionSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                selectedQuestion = questions[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedQuestion = questions[0]
            }
        }
    }

    private fun setClickListeners() {
        btnSignup.setOnClickListener {
            registerUser()
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, CustomersLogin::class.java))
            finish()
        }
    }

    private fun registerUser() {
        val userName = etName.text.toString().trim()
        val userEmail = etEmail.text.toString().trim()
        val userPhone = etPhone.text.toString().trim()
        val userPass = etPassword.text.toString().trim()
        val userConfirm = etConfirm.text.toString().trim()
        val securityAnswer = securityAnswerEditText.text.toString().trim()

        // Validate Name
        if (TextUtils.isEmpty(userName)) {
            etName.error = "Name is required"
            etName.requestFocus()
            return
        }

        if (userName.length < 3) {
            etName.error = "Name must be at least 3 characters"
            etName.requestFocus()
            return
        }

        // Validate Email
        if (TextUtils.isEmpty(userEmail)) {
            etEmail.error = "Email required"
            etEmail.requestFocus()
            return
        }

        if (!isValidEmail(userEmail)) {
            etEmail.error = "Invalid email format"
            etEmail.requestFocus()
            return
        }

        // Validate Phone
        if (TextUtils.isEmpty(userPhone)) {
            etPhone.error = "Phone number required"
            etPhone.requestFocus()
            return
        }

        if (userPhone.length < 10) {
            etPhone.error = "Valid phone number required"
            etPhone.requestFocus()
            return
        }

        // Validate Password
        if (TextUtils.isEmpty(userPass)) {
            etPassword.error = "Password required"
            etPassword.requestFocus()
            return
        }

        if (userPass.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            return
        }

        if (TextUtils.isEmpty(userConfirm)) {
            etConfirm.error = "Please confirm password"
            etConfirm.requestFocus()
            return
        }

        if (userPass != userConfirm) {
            etConfirm.error = "Passwords do not match"
            etConfirm.requestFocus()
            return
        }

        // Validate Security Answer
        if (TextUtils.isEmpty(securityAnswer)) {
            securityAnswerEditText.error = "Please answer security question"
            securityAnswerEditText.requestFocus()
            return
        }

        if (securityAnswer.length < 2) {
            securityAnswerEditText.error = "Answer must be at least 2 characters"
            securityAnswerEditText.requestFocus()
            return
        }

        // Show progress
        showProgress(true)

        // Create user with Firebase Auth
        auth.createUserWithEmailAndPassword(userEmail, userPass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // 🔥 SAVE NAME AND PHONE TO SHAREDPREFERENCES
                    val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                    sharedPref.edit().apply {
                        putString("customer_name", userName)
                        putString("customer_phone", userPhone)
                        apply()
                    }

                    // User created successfully, now save to Firestore
                    val userId = auth.currentUser?.uid ?: ""
                    saveUserToFirestore(
                        userId = userId,
                        name = userName,
                        email = userEmail,
                        phone = userPhone,
                        securityQuestion = selectedQuestion,
                        securityAnswer = securityAnswer.lowercase()
                    )
                } else {
                    showProgress(false)
                    handleRegistrationError(task.exception?.message)
                }
            }
    }

    private fun saveUserToFirestore(
        userId: String,
        name: String,
        email: String,
        phone: String,
        securityQuestion: String,
        securityAnswer: String
    ) {
        // Create user data
        val userData = hashMapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "phone" to phone,
            "role" to "customer",
            "securityQuestion" to securityQuestion,
            "securityAnswer" to securityAnswer,
            "isActive" to true,
            "createdAt" to System.currentTimeMillis()
        )

        // Save to Firestore
        firestore.collection("users")
            .document(userId)
            .set(userData)
            .addOnSuccessListener {
                showProgress(false)
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                navigateToLogin()
            }
            .addOnFailureListener { e ->
                showProgress(false)
                Toast.makeText(this, "Error saving data: ${e.message}", Toast.LENGTH_LONG).show()

                // Optional: Delete Firebase Auth user if Firestore save fails
                auth.currentUser?.delete()
            }
    }

    private fun showProgress(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
            btnSignup.isEnabled = false
            tvLogin.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            btnSignup.isEnabled = true
            tvLogin.isEnabled = true
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, CustomersLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun handleRegistrationError(errorMessage: String?) {
        val message = when {
            errorMessage?.contains("email address is already in use") == true -> {
                "Email already registered. Please login."
            }
            errorMessage?.contains("network error") == true -> {
                "Network error. Please check your connection."
            }
            errorMessage?.contains("weak password") == true -> {
                "Password too weak. Use at least 6 characters with letters and numbers."
            }
            errorMessage?.contains("invalid email") == true -> {
                "Invalid email format."
            }
            else -> {
                "Registration failed: ${errorMessage ?: "Unknown error"}"
            }
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, CustomersLogin::class.java))
        finish()
    }
}