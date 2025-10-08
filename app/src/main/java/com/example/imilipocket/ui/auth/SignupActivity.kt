package com.example.imilipocket.ui.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import androidx.appcompat.app.AppCompatActivity
import com.example.imilipocket.R
import com.example.imilipocket.databinding.ActivitySignupBinding
import com.example.imilipocket.ui.dashboard.DashboardActivity
import com.google.android.material.snackbar.Snackbar

class SignupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySignupBinding
    private var isPasswordVisible = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Toggle password visibility
        binding.ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }
        
        // Sign Up button
        binding.btnSignUp.setOnClickListener {
            handleSignup()
        }
        
        // Sign In link
        binding.tvSignIn.setOnClickListener {
            finish() // Go back to login
        }
    }
    
    private fun handleSignup() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val passcode = binding.etPasscode.text.toString().trim()
        
        // Validation
        if (username.isEmpty()) {
            showSnackbar(getString(R.string.error_empty_username))
            return
        }
        
        if (password.isEmpty()) {
            showSnackbar(getString(R.string.error_empty_password))
            return
        }
        
        if (password.length < 6) {
            showSnackbar(getString(R.string.password_min_length))
            return
        }
        
        if (passcode.isEmpty()) {
            showSnackbar(getString(R.string.error_empty_passcode))
            return
        }
        
        if (passcode.length != 4) {
            showSnackbar(getString(R.string.passcode_min_length))
            return
        }
        
        // Save credentials
        val sharedPrefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putString("registered_username", username)
            putString("registered_password", password)
            putString("registered_passcode", passcode)
            putBoolean("is_logged_in", true)
            
            // Save remember me if checked
            if (binding.switchRememberMe.isChecked) {
                putBoolean("remember_me", true)
                putString("username", username)
            }
            
            apply()
        }
        
        showSnackbar(getString(R.string.signup_success))
        
        // Navigate to dashboard
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}
