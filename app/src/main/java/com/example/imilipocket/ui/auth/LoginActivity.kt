package com.example.imilipocket.ui.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import androidx.appcompat.app.AppCompatActivity
import com.example.imilipocket.R
import com.example.imilipocket.databinding.ActivityLoginBinding
import com.example.imilipocket.ui.dashboard.DashboardActivity
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private var isPasswordVisible = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Load saved credentials if remember me was checked
        val sharedPrefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val rememberMe = sharedPrefs.getBoolean("remember_me", false)
        
        if (rememberMe) {
            val savedUsername = sharedPrefs.getString("username", "")
            binding.etUsername.setText(savedUsername)
            binding.switchRememberMe.isChecked = true
        }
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
        
        // Sign In button
        binding.btnSignIn.setOnClickListener {
            handleLogin()
        }
        
        // Sign Up link
        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
    
    private fun handleLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        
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
        
        // Check credentials
        val sharedPrefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val savedUsername = sharedPrefs.getString("registered_username", "")
        val savedPassword = sharedPrefs.getString("registered_password", "")
        
        if (username == savedUsername && password == savedPassword) {
            // Save remember me preference
            if (binding.switchRememberMe.isChecked) {
                sharedPrefs.edit().apply {
                    putBoolean("remember_me", true)
                    putString("username", username)
                    apply()
                }
            } else {
                sharedPrefs.edit().apply {
                    putBoolean("remember_me", false)
                    remove("username")
                    apply()
                }
            }
            
            // Mark user as logged in
            sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
            
            showSnackbar(getString(R.string.login_success))
            
            // Navigate to dashboard
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            showSnackbar(getString(R.string.error_invalid_credentials))
        }
    }
    
    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}
