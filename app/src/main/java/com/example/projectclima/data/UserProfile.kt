package com.example.projectclima.data

import com.google.firebase.firestore.Exclude

data class UserProfile(
    @get:Exclude var documentId: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val profileImageUrl: String = "",
    val preferredLanguage: String = "en",
    val temperatureUnit: String = "celsius",
    val locations: List<String> = listOf("Durban,ZA"),
    val notificationEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    constructor() : this(
        documentId = "",
        userId = "",
        email = "",
        displayName = "",
        profileImageUrl = "",
        preferredLanguage = "en",
        temperatureUnit = "celsius",
        locations = listOf("Durban,ZA"),
        notificationEnabled = true,
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis()
    )

    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "email" to email,
            "displayName" to displayName,
            "profileImageUrl" to profileImageUrl,
            "preferredLanguage" to preferredLanguage,
            "temperatureUnit" to temperatureUnit,
            "locations" to locations,
            "notificationEnabled" to notificationEnabled,
            "createdAt" to createdAt,
            "updatedAt" to System.currentTimeMillis()
        )
    }
}
