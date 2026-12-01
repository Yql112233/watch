package com.geely.watch.network

/**
 * Strings observed in the supplied APK during static inspection.
 * These are candidates only, not verified request contracts. No caller should
 * send credentials to them until the official client contract is established.
 */
object GeelyApiCandidates {
    const val PASSWORD_LOGIN = "/api/v2/userCenter/login/usePassword"
    const val SMS_LOGIN = "/api/v2/userCenter/login/useCode"
    const val ONE_CLICK_LOGIN = "/api/v2/userCenter/oneClickLogin"
    const val ACCOUNT_SESSION = "/auth-center/account/session"
    const val SECURE_ACCOUNT_SESSION = "/auth/account/session/secure"
    const val LID_TOKEN = "/auth/lid/token"

    const val DEFAULT_TSP_HOST_CANDIDATE = "https://gric-g-api.geely.com"
    // Host observed in the supplied PCAP; association with these auth paths is unverified.
    const val DEFAULT_AUTH_HOST_CANDIDATE = "https://api-gw-toc.geely.com"

    val LOGIN_PATHS = listOf(
        PASSWORD_LOGIN, SMS_LOGIN, ONE_CLICK_LOGIN,
        ACCOUNT_SESSION, SECURE_ACCOUNT_SESSION, LID_TOKEN
    )
}
