package com.geely.watch.network

/**
 * Mainland Geely service hosts observed in the user's PCAPdroid metadata.
 *
 * These constants record observations only. They do NOT establish API paths,
 * authentication roles, request schemas, signing rules, or permission to call
 * the hosts. Production repositories must not send credentials or commands
 * to these hosts until an authorized request contract is verified.
 */
object ObservedGeelyServices {
    /** Observed as SNI during official-app HTTPS sessions. */
    const val ACCOUNT_GATEWAY_HOST = "api-gw-toc.geely.com"

    /** Observed during the interactive image/graphic challenge window. */
    const val CAPTCHA_HOST = "captcha4.geely.com"

    /** Observed after the challenge window; exact business role is unknown. */
    const val VEHICLE_API_HOST = "gric-api.geely.com"

    /** Observed alongside the vehicle API; exact business role is unknown. */
    const val VEHICLE_AUXILIARY_HOST = "gric-hf-api.geely.com"
}
