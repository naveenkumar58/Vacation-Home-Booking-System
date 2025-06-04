package com.example.airbnbclone.ui

import SessionManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.airbnbclone.api.ApiClient
import com.example.airbnbclone.databinding.ActivityLoginBinding
import androidx.core.content.ContextCompat
import com.example.airbnbclone.R

// Activity for handling user login functionality
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the color of the status bar to match the app theme
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        // Inflate the login screen layout using ViewBinding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize session manager for managing user session data
        sessionManager = SessionManager(this)

        // Handle login button click
        binding.loginButton.setOnClickListener {
            val username = binding.usernameInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            // Basic input validation
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Call API to perform login
            ApiClient.login(username, password) { success ->
                runOnUiThread {
                    if (success) {
                        // If login succeeds, go to main activity
                        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()  // Prevent back navigation to login
                    } else {
                        // If login fails, show error
                        Toast.makeText(this, "Login failed. Check credentials.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Navigate to Signup screen
        binding.signupRedirect.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // Navigate to About screen
        binding.aboutLink.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }
    }
}
