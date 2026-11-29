package com.geely.watch.auth

/**
 * Boundary for an approved Geely authentication integration.
 *
 * Implementations must use documented/authorized endpoints, must not log credentials,
 * and must not persist account passwords or SMS codes.
 */
interface AuthRepository {
    fun requestSmsCode(account: String): AuthResult
    fun loginWithPassword(account: String, password: CharArray): AuthResult
    fun loginWithSmsCode(account: String, smsCode: CharArray): AuthResult
}

sealed class AuthResult {
    object NotConfigured : AuthResult()
    object SmsCodeSent : AuthResult()
    class Authenticated(val tokens: AuthTokens) : AuthResult()
    class Rejected(val message: String) : AuthResult()
}

/** Avoids leaking token values through an automatically generated data-class toString(). */
class AuthTokens(
    val accessToken: String,
    val refreshToken: String? = null
) {
    override fun toString(): String = "AuthTokens([REDACTED])"
}

/**
 * Safe default until an approved authentication implementation is supplied.
 * It deliberately performs no network requests.
 */
class UnavailableAuthRepository : AuthRepository {
    override fun requestSmsCode(account: String): AuthResult =
        AuthResult.NotConfigured

    override fun loginWithPassword(account: String, password: CharArray): AuthResult =
        AuthResult.NotConfigured

    override fun loginWithSmsCode(account: String, smsCode: CharArray): AuthResult =
        AuthResult.NotConfigured
}
