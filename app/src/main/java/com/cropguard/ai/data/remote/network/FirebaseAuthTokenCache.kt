package com.cropguard.ai.data.remote.network

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Caches Firebase ID tokens for OkHttp [AuthInterceptor]. Refreshes in the background
 * to ensure the network thread is never blocked by [Tasks.await].
 */
@Singleton
class FirebaseAuthTokenCache @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cachedToken = AtomicReference<String?>(null)
    private val expirationTimeMs = AtomicLong(0L)

    init {
        firebaseAuth.addAuthStateListener { auth ->
            if (auth.currentUser == null) {
                cachedToken.set(null)
                expirationTimeMs.set(0L)
            } else {
                refreshAsync()
            }
        }
    }

    /**
     * Returns a valid Bearer token from the cache immediately. 
     * Triggers a background refresh if the token is near expiration.
     */
    fun getBearerTokenOrNull(): String? {
        val now = System.currentTimeMillis()
        val token = cachedToken.get()
        val exp = expirationTimeMs.get()

        if (!token.isNullOrBlank() && now < exp - TOKEN_SKEW_MS) {
            return token
        }

        // Token is stale or missing; trigger refresh and return current (stale) token
        // to avoid blocking the network thread. The next request will get the fresh one.
        refreshAsync()
        return token
    }

    private fun refreshAsync() {
        val user = firebaseAuth.currentUser ?: return
        scope.launch {
            runCatching {
                val result = user.getIdToken(false).await()
                cachedToken.set(result.token)
                expirationTimeMs.set(result.expirationTimestamp)
            }
        }
    }

    private companion object {
        private const val TOKEN_SKEW_MS = 300_000L // 5 minutes buffer
    }
}
