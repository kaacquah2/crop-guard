package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.dao.UserDao
import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.entity.UserEntity
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import com.cropguard.ai.data.security.EncryptedPrefsManager
import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Firebase-backed implementation of [AuthRepository].
 */
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val firebaseMessaging: FirebaseMessaging,
    private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    private val userDao: UserDao,
    private val scanDao: ScanDao,
    private val encryptedPrefsManager: EncryptedPrefsManager,
    private val userPreferencesDataSource: UserPreferencesDataSource
) : AuthRepository {

    override suspend fun login(email: String, password: String): Pair<User, AuthTokens> {
        userPreferencesDataSource.clearGuestScanCount()
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: error("Firebase login succeeded without user.")
        val user = User(
            id = firebaseUser.uid,
            name = firebaseUser.displayName ?: email.substringBefore("@"),
            email = firebaseUser.email ?: email,
            phone = firebaseUser.phoneNumber
        )
        val tokens = loadAuthTokens(firebaseUser.uid)

        persistUserProfile(user, phone = user.phone)
        persistFcmToken(firebaseUser.uid)
        encryptedPrefsManager.saveTokens(tokens.accessToken, tokens.refreshToken)
        sessionPreferencesDataSource.updateLastActiveAt(System.currentTimeMillis())
        sessionPreferencesDataSource.setCurrentUserId(firebaseUser.uid)
        userDao.upsertUser(
            UserEntity(
                id = firebaseUser.uid,
                name = user.name,
                email = user.email,
                phone = user.phone,
                totalScans = 0,
                healthyScans = 0,
                diseasedScans = 0,
                warningScans = 0,
                farmName = null,
                farmLocation = null,
                cropTypesGrown = null,
                avatarUri = null
            )
        )
        return user to tokens
    }

    override suspend fun register(
        name: String,
        email: String,
        phone: String?,
        password: String
    ): Pair<User, AuthTokens> {
        userPreferencesDataSource.clearGuestScanCount()
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: error("Firebase registration succeeded without user.")
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        firebaseUser.updateProfile(profileUpdates).await()
        firebaseUser.sendEmailVerification().await()

        val user = User(
            id = firebaseUser.uid,
            name = name,
            email = firebaseUser.email ?: email,
            phone = phone
        )
        val tokens = loadAuthTokens(firebaseUser.uid)

        persistUserProfile(user, phone = phone)
        persistFcmToken(firebaseUser.uid)
        encryptedPrefsManager.saveTokens(tokens.accessToken, tokens.refreshToken)
        sessionPreferencesDataSource.updateLastActiveAt(System.currentTimeMillis())
        sessionPreferencesDataSource.setCurrentUserId(firebaseUser.uid)
        userDao.upsertUser(
            UserEntity(
                id = firebaseUser.uid,
                name = user.name,
                email = user.email,
                phone = user.phone,
                totalScans = 0,
                healthyScans = 0,
                diseasedScans = 0,
                warningScans = 0,
                farmName = null,
                farmLocation = null,
                cropTypesGrown = null,
                avatarUri = null
            )
        )
        return user to tokens
    }

    override suspend fun signInWithGoogle(idToken: String): Pair<User, AuthTokens> {
        userPreferencesDataSource.clearGuestScanCount()
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val firebaseUser = result.user ?: error("Google sign-in failed.")
        val user = User(
            id = firebaseUser.uid,
            name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@").orEmpty(),
            email = firebaseUser.email.orEmpty(),
            phone = firebaseUser.phoneNumber
        )
        val tokens = loadAuthTokens(firebaseUser.uid)
        persistUserProfile(user, phone = user.phone)
        persistFcmToken(firebaseUser.uid)
        encryptedPrefsManager.saveTokens(tokens.accessToken, tokens.refreshToken)
        sessionPreferencesDataSource.updateLastActiveAt(System.currentTimeMillis())
        sessionPreferencesDataSource.setCurrentUserId(firebaseUser.uid)
        userDao.upsertUser(
            UserEntity(
                id = firebaseUser.uid,
                name = user.name,
                email = user.email,
                phone = user.phone,
                totalScans = 0,
                healthyScans = 0,
                diseasedScans = 0,
                warningScans = 0,
                farmName = null,
                farmLocation = null,
                cropTypesGrown = null,
                avatarUri = null
            )
        )
        return user to tokens
    }

    override suspend fun signInAnonymously(): Pair<User, AuthTokens> {
        val result = firebaseAuth.signInAnonymously().await()
        val firebaseUser = result.user ?: error("Anonymous sign-in failed.")
        val user = User(
            id = firebaseUser.uid,
            name = "Guest",
            email = "",
            phone = null
        )
        val tokens = loadAuthTokens(firebaseUser.uid)
        encryptedPrefsManager.saveTokens(tokens.accessToken, tokens.refreshToken)
        
        // Ensure a stable fallback ID exists for anonymous history persistence
        val existingFallbackId = sessionPreferencesDataSource.fallbackUserId.first()
        if (existingFallbackId.isNullOrBlank()) {
            sessionPreferencesDataSource.setFallbackUserId(firebaseUser.uid)
        }
        
        sessionPreferencesDataSource.updateLastActiveAt(System.currentTimeMillis())
        sessionPreferencesDataSource.setCurrentUserId(firebaseUser.uid)
        userDao.upsertUser(
            UserEntity(
                id = firebaseUser.uid,
                name = user.name,
                email = "guest@local",
                phone = null,
                totalScans = 0,
                healthyScans = 0,
                diseasedScans = 0,
                warningScans = 0,
                farmName = null,
                farmLocation = null,
                cropTypesGrown = null,
                avatarUri = null
            )
        )
        return user to tokens
    }

    override suspend fun linkAnonymousAccount(email: String, password: String): User {
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
        val firebaseUser = firebaseAuth.currentUser ?: error("No anonymous user found to link.")
        
        val result = firebaseUser.linkWithCredential(credential).await()
        val linkedUser = result.user ?: error("Linking failed.")
        
        val user = User(
            id = linkedUser.uid,
            name = linkedUser.displayName ?: email.substringBefore("@"),
            email = linkedUser.email ?: email,
            phone = linkedUser.phoneNumber
        )
        
        // Update local user entity
        userDao.upsertUser(
            UserEntity(
                id = linkedUser.uid,
                name = user.name,
                email = user.email,
                phone = user.phone,
                totalScans = 0, // In real app, we might want to sync these
                healthyScans = 0,
                diseasedScans = 0,
                warningScans = 0,
                farmName = null,
                farmLocation = null,
                cropTypesGrown = null,
                avatarUri = null
            )
        )
        
        persistUserProfile(user, phone = user.phone)
        return user
    }

    override suspend fun logout() {
        val userId = firebaseAuth.currentUser?.uid
        firebaseAuth.signOut()
        encryptedPrefsManager.clearTokens()
        sessionPreferencesDataSource.clearLastActiveAt()
        sessionPreferencesDataSource.clearCurrentUserId()
        userPreferencesDataSource.clearGuestScanCount()
        if (!userId.isNullOrBlank()) {
            scanDao.deleteByUserId(userId)
        }
    }

    override fun isSessionValid(timeoutMillis: Long): Flow<Boolean> {
        return sessionPreferencesDataSource.lastActiveAtMillis.map { lastActive ->
            if (lastActive == 0L) {
                false
            } else {
                val now = System.currentTimeMillis()
                now - lastActive <= timeoutMillis
            }
        }
    }

    override suspend fun markUserActive() {
        sessionPreferencesDataSource.updateLastActiveAt(System.currentTimeMillis())
    }

    override suspend fun requestPasswordReset(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    override suspend fun verifyResetCode(code: String) {
        firebaseAuth.verifyPasswordResetCode(code).await()
    }

    override suspend fun resetPassword(email: String, otp: String, newPassword: String) {
        firebaseAuth.confirmPasswordReset(otp, newPassword).await()
    }

    private suspend fun loadAuthTokens(@Suppress("UNUSED_PARAMETER") userId: String): AuthTokens {
        val token = firebaseAuth.currentUser?.getIdToken(true)?.await()?.token.orEmpty()
        return AuthTokens(
            accessToken = token,
            refreshToken = ""
        )
    }

    override suspend fun syncRemoteUserProfile(user: User) {
        persistUserProfile(user, phone = user.phone)
    }

    private suspend fun persistUserProfile(user: User, phone: String?) {
        val payload = mutableMapOf<String, Any>(
            "id" to user.id,
            "name" to user.name,
            "email" to user.email,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!phone.isNullOrBlank()) {
            payload["phone"] = phone
        }
        user.farmName?.takeIf { it.isNotBlank() }?.let { payload["farmName"] = it }
        user.farmLocation?.takeIf { it.isNotBlank() }?.let { payload["farmLocation"] = it }
        user.cropTypesGrown?.takeIf { it.isNotBlank() }?.let { payload["cropTypesGrown"] = it }
        user.avatarUri?.takeIf { it.isNotBlank() }?.let { payload["avatarUri"] = it }
        firestore.collection("users")
            .document(user.id)
            .set(payload, SetOptions.merge())
            .await()
    }

    private suspend fun persistFcmToken(userId: String) {
        val token = firebaseMessaging.token.await()
        firestore.collection("users")
            .document(userId)
            .set(
                mapOf(
                    "fcmTokens" to FieldValue.arrayUnion(token),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()
    }

    override suspend fun deleteAccount() {
        val user = firebaseAuth.currentUser ?: return
        val userId = user.uid

        try {
            // 1. Delete Firestore user document
            firestore.collection("users")
                .document(userId)
                .delete()
                .await()
            
            // 2. Delete the user from Firebase Auth
            user.delete().await()
            
            // 3. Perform logout to clear local data
            logout()
        } catch (e: Exception) {
            // If re-authentication is required, user.delete() will throw.
            throw e
        }
    }
}
