package com.example.projectclima.repository

import com.example.projectclima.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    suspend fun saveUserProfile(userProfile: UserProfile): Result<Boolean> {
        return try {
            val userData = userProfile.toMap()
            firestore.collection("users")
                .document(userProfile.userId)
                .set(userData)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(userId: String): Result<UserProfile> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (document.exists()) {
                val userProfile = document.toObject(UserProfile::class.java)
                userProfile?.documentId = document.id
                Result.success(userProfile!!)
            } else {
                // Create default profile if doesn't exist
                val defaultProfile = UserProfile(
                    userId = userId,
                    email = "", // Will be set by caller
                    displayName = "User",
                    preferredLanguage = "en",
                    temperatureUnit = "celsius",
                    locations = listOf("Durban,ZA"),
                    notificationEnabled = true
                )
                saveUserProfile(defaultProfile)
                Result.success(defaultProfile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserSettings(
        userId: String,
        language: String? = null,
        temperatureUnit: String? = null,
        notificationEnabled: Boolean? = null
    ): Result<Boolean> {
        return try {
            val updates = mutableMapOf<String, Any>()
            updates["updatedAt"] = System.currentTimeMillis()

            language?.let { updates["preferredLanguage"] = it }
            temperatureUnit?.let { updates["temperatureUnit"] = it }
            notificationEnabled?.let { updates["notificationEnabled"] = it }

            firestore.collection("users")
                .document(userId)
                .update(updates)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addUserLocation(userId: String, location: String): Result<Boolean> {
        return try {
            val userResult = getUserProfile(userId)
            if (userResult.isSuccess) {
                val userProfile = userResult.getOrThrow()
                val updatedLocations = userProfile.locations.toMutableList().apply {
                    if (!contains(location)) {
                        add(location)
                    }
                }

                firestore.collection("users")
                    .document(userId)
                    .update(
                        "locations", updatedLocations,
                        "updatedAt", System.currentTimeMillis()
                    )
                    .await()
                Result.success(true)
            } else {
                Result.failure(userResult.exceptionOrNull() ?: Exception("Failed to get user profile"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeUserLocation(userId: String, location: String): Result<Boolean> {
        return try {
            val userResult = getUserProfile(userId)
            if (userResult.isSuccess) {
                val userProfile = userResult.getOrThrow()
                val updatedLocations = userProfile.locations.toMutableList().apply {
                    remove(location)
                }

                firestore.collection("users")
                    .document(userId)
                    .update(
                        "locations", updatedLocations,
                        "updatedAt", System.currentTimeMillis()
                    )
                    .await()
                Result.success(true)
            } else {
                Result.failure(userResult.exceptionOrNull() ?: Exception("Failed to get user profile"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}