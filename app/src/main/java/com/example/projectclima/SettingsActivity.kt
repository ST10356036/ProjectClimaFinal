package com.example.projectclima

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.projectclima.databinding.ActivitySettingsBinding
import com.example.projectclima.viewmodel.ViewModelFactory
import com.example.projectclima.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var userViewModel: UserViewModel
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { uploadProfileImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeViewModel()
        setupUI()
        setupClickListeners()
        setupObservers()
        loadUserData()
    }

    private fun initializeViewModel() {
        userViewModel = ViewModelProvider(
            this,
            ViewModelFactory.getInstance(this)
        )[UserViewModel::class.java]
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupClickListeners() {
        binding.btnChangeProfileImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.btnSaveSettings.setOnClickListener {
            saveSettings()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }

        // Language selection
        binding.radioGroupLanguage.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioEnglish.id -> updateLanguage("en")
                binding.radioAfrikaans.id -> updateLanguage("af")
                binding.radioZulu.id -> updateLanguage("zu")
            }
        }

        // Unit selection
        binding.radioGroupUnits.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioCelsius.id -> updateTemperatureUnit("celsius")
                binding.radioFahrenheit.id -> updateTemperatureUnit("fahrenheit")
            }
        }
    }

    private fun setupObservers() {
        userViewModel.userProfile.observe(this) { userProfile ->
            userProfile?.let { profile ->
                updateUIWithProfile(profile)
            }
        }

        userViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBarSettings.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }

        userViewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            userViewModel.loadUserProfile(user.uid)

            // Load basic user info
            binding.tvUserEmail.text = user.email
            binding.tvUserName.text = user.displayName ?: "User"

            // Load profile image
            user.photoUrl?.let { uri ->
                Glide.with(this)
                    .load(uri)
                    .into(binding.ivProfileImage)
            }
        } ?: run {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateUIWithProfile(profile: com.example.projectclima.data.UserProfile) {
        // Set language radio button
        when (profile.preferredLanguage) {
            "en" -> binding.radioEnglish.isChecked = true
            "af" -> binding.radioAfrikaans.isChecked = true
            "zu" -> binding.radioZulu.isChecked = true
        }

        // Set temperature unit radio button
        when (profile.temperatureUnit) {
            "celsius" -> binding.radioCelsius.isChecked = true
            "fahrenheit" -> binding.radioFahrenheit.isChecked = true
        }

        // Set notification switch
        binding.switchNotifications.isChecked = profile.notificationEnabled

        // Update user info
        if (profile.displayName.isNotEmpty()) {
            binding.tvUserName.text = profile.displayName
        }

        // Load profile image from URL if available
        if (profile.profileImageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(profile.profileImageUrl)
                .into(binding.ivProfileImage)
        }
    }

    private fun uploadProfileImage(imageUri: Uri) {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            binding.progressBarSettings.visibility = android.view.View.VISIBLE

            val storageRef = storage.reference
            val imageRef = storageRef.child("profile_images/${user.uid}/${UUID.randomUUID()}")

            imageRef.putFile(imageUri)
                .addOnSuccessListener { taskSnapshot ->
                    imageRef.downloadUrl.addOnSuccessListener { uri ->
                        // Update user profile with new image URL
                        val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setPhotoUri(uri)
                            .build()

                        user.updateProfile(profileUpdates)
                            .addOnCompleteListener { task ->
                                binding.progressBarSettings.visibility = android.view.View.GONE
                                if (task.isSuccessful) {
                                    Glide.with(this).load(uri).into(binding.ivProfileImage)
                                    Toast.makeText(this, "Profile image updated", Toast.LENGTH_SHORT).show()

                                    // Update user profile in Firestore
                                    userViewModel.userProfile.value?.let { profile ->
                                        val updatedProfile = profile.copy(profileImageUrl = uri.toString())
                                        userViewModel.saveUserProfile(updatedProfile)
                                    }
                                } else {
                                    Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                                }
                            }
                    }
                }
                .addOnFailureListener { exception ->
                    binding.progressBarSettings.visibility = android.view.View.GONE
                    Toast.makeText(this, "Failed to upload image: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun saveSettings() {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            val language = when {
                binding.radioEnglish.isChecked -> "en"
                binding.radioAfrikaans.isChecked -> "af"
                binding.radioZulu.isChecked -> "zu"
                else -> "en"
            }

            val temperatureUnit = when {
                binding.radioCelsius.isChecked -> "celsius"
                binding.radioFahrenheit.isChecked -> "fahrenheit"
                else -> "celsius"
            }

            val notificationsEnabled = binding.switchNotifications.isChecked

            userViewModel.updateUserSettings(
                userId = user.uid,
                language = language,
                temperatureUnit = temperatureUnit,
                notificationEnabled = notificationsEnabled
            )

            Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateLanguage(languageCode: String) {
        // Language change will be saved when user clicks "Save Settings"
        Toast.makeText(this, "Language changed to $languageCode", Toast.LENGTH_SHORT).show()
    }

    private fun updateTemperatureUnit(unit: String) {
        // Unit change will be saved when user clicks "Save Settings"
        Toast.makeText(this, "Temperature unit changed to $unit", Toast.LENGTH_SHORT).show()
    }

    private fun logout() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}