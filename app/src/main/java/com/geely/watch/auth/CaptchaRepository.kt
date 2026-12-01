package com.geely.watch.auth

/**
 * Boundary for an interactive image/graphic challenge supplied by an
 * authorized Geely authentication integration.
 *
 * The app must display the provider's challenge as-is and submit only the
 * user's deliberate selections. Do not synthesize, solve, replay, or bypass
 * challenges. Challenge IDs and image bytes must not be logged or persisted.
 */
interface CaptchaRepository {
    suspend fun requestChallenge(): CaptchaResult
    suspend fun submitSelection(
        challengeId: String,
        selections: List<CaptchaPoint>
    ): CaptchaResult
}

/** Normalized coordinates in the displayed challenge image (0.0..1.0). */
data class CaptchaPoint(val x: Float, val y: Float) {
    init {
        require(x in 0f..1f && y in 0f..1f) { "验证码坐标超出图片范围" }
    }
}

sealed class CaptchaResult {
    object NotConfigured : CaptchaResult()
    data class ChallengeReady(
        val challengeId: String,
        val imageBytes: ByteArray
    ) : CaptchaResult()
    object Verified : CaptchaResult()
    data class Rejected(val message: String) : CaptchaResult()
    data class Failed(val message: String) : CaptchaResult()
}

/** Safe placeholder until the mainland challenge provider contract is verified. */
class UnavailableCaptchaRepository : CaptchaRepository {
    override suspend fun requestChallenge(): CaptchaResult =
        CaptchaResult.NotConfigured

    override suspend fun submitSelection(
        challengeId: String,
        selections: List<CaptchaPoint>
    ): CaptchaResult = CaptchaResult.NotConfigured
}
