package com.example.projectclima.repository

import com.example.projectclima.data.AuthState
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository(private val firebaseAuth: FirebaseAuth) {

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    suspend fun login(email: String, password: String): AuthState {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            AuthState.success()
        } catch (e: Exception) {
            AuthState.error(e.message ?: "Login failed")
        }
    }

    suspend fun register(email: String, password: String): AuthState {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            AuthState.success()
        } catch (e: Exception) {
            AuthState.error(e.message ?: "Registration failed")
        }
    }

    suspend fun signInWithGoogle(idToken: String): AuthState {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
            AuthState.success()
        } catch (e: Exception) {
            AuthState.error(e.message ?: "Google sign-in failed")
        }
    }

    suspend fun signInWithCredential(credential: AuthCredential): AuthState {
        return try {
            firebaseAuth.signInWithCredential(credential).await()
            AuthState.success()
        } catch (e: Exception) {
            AuthState.error(e.message ?: "Authentication failed")
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }

    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    fun getCurrentUserEmail(): String? {
        return firebaseAuth.currentUser?.email
    }

    fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }
}