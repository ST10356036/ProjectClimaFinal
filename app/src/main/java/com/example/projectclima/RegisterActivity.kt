package com.example.projectclima

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.projectclima.databinding.ActivityRegisterBinding
import com.example.projectclima.viewmodel.ViewModelFactory
import com.example.projectclima.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (validateInputs(email, password, confirmPassword)) {
                authViewModel.register(email, password)
            }
        }

        binding.btnGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupObservers() {
        authViewModel.registerResult.observe(this) { result ->
            if (result.isSuccess) {
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                startMainActivity()
            } else {
                binding.tvAuthError.text = result.errorMessage ?: "Registration failed"
                binding.tvAuthError.visibility = View.VISIBLE
            }
        }

        authViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBarAuth.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnRegister.isEnabled = !isLoading
        }
    }

    private fun validateInputs(email: String, password: String, confirmPassword: String): Boolean {
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            binding.tvAuthError.text = "Please fill in all fields"
            binding.tvAuthError.visibility = View.VISIBLE
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tvAuthError.text = "Please enter a valid email"
            binding.tvAuthError.visibility = View.VISIBLE
            return false
        }

        if (password.length < 6) {
            binding.tvAuthError.text = "Password must be at least 6 characters"
            binding.tvAuthError.visibility = View.VISIBLE
            return false
        }

        if (password != confirmPassword) {
            binding.tvAuthError.text = "Passwords do not match"
            binding.tvAuthError.visibility = View.VISIBLE
            return false
        }

        binding.tvAuthError.visibility = View.GONE
        return true
    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}