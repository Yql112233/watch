package com.geely.watch.auth

/**
 * Authentication boundary for the official Geely account flow.
 *
 * Do not implement guessed password encryption, signatures, captcha bypass,
 * device identity spoofing or token exchange. Enable a real provider only after
 * the official request/response contract and security requirements are verified.
 */
sealed interface LoginResult {
    data object NotConfigured : LoginResult
    data class Success(val accountId: String) : LoginResult
    data class Failure(val userMessage: String) : LoginResult
}

interface GeelyAuthProvider {
    suspend fun login(account: String, password: CharArray): LoginResult
    suspend fun refreshSession(): Boolean
    suspend fun logout()
}

class GeelyAuthRepository {
    fun isConfigured(): Boolean = false
}
