package com.example.projectclima.data

/**
 * Data class representing the authentication state/result
 * Used to communicate authentication outcomes between ViewModel and UI
 *
 * @param isSuccess Boolean indicating if authentication was successful
 * @param errorMessage Optional error message if authentication failed
 */
data class AuthState(
    val isSuccess: Boolean,
    val errorMessage: String? = null
) {
    companion object {
        /**
         * Creates a successful authentication state
         */
        fun success(): AuthState = AuthState(isSuccess = true)

        /**
         * Creates a failed authentication state with error message
         */
        fun error(errorMessage: String): AuthState = AuthState(
            isSuccess = false,
            errorMessage = errorMessage
        )
    }
}