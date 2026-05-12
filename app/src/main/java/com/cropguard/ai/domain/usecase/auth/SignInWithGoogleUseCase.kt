package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository

class SignInWithGoogleUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String) {
        authRepository.signInWithGoogle(idToken)
    }
}
