package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication-related operations.
 */
interface AuthRepository {

    /**
     * Logs in a user with the provided email and password.
     */
    suspend fun login(email: String, password: String): Pair<User, AuthTokens>

    /**
     * Registers a new user with the provided details and password.
     */
    suspend fun register(
        name: String,
        email: String,
        phone: String?,
        password: String
    ): Pair<User, AuthTokens>

    /**
     * Signs in with a Google ID token from Play Services Google Sign-In.
     */
    suspend fun signInWithGoogle(idToken: String): Pair<User, AuthTokens>

    /**
     * Anonymous Firebase Auth for limited guest scans.
     */
    suspend fun signInAnonymously(): Pair<User, AuthTokens>

    /**
     * Logs out the current user and clears persisted tokens.
     */
    suspend fun logout()

    /**
     * Observes whether the session is still considered valid.
     */
    fun isSessionValid(timeoutMillis: Long): Flow<Boolean>

    /**
     * Updates the last-active timestamp for the current session.
     */
    suspend fun markUserActive()

    /**
     * Requests a password reset code for the given email.
     */
    suspend fun requestPasswordReset(email: String)

    /**
     * Validates a password reset code before allowing password change.
     */
    suspend fun verifyResetCode(code: String)

    /**
     * Resets password using the OTP sent to the email.
     */
    suspend fun resetPassword(email: String, otp: String, newPassword: String)

    /**
     * Links the current anonymous user to an email and password account.
     */
    suspend fun linkAnonymousAccount(email: String, password: String): User

    /**
     * Merges profile fields into Firestore for the signed-in user (best-effort; callers may ignore failures).
     */
    suspend fun syncRemoteUserProfile(user: User)

    /**
     * Deletes the current user account and all associated data from the cloud and local storage.
     */
    suspend fun deleteAccount()
}
