package com.qpay.config

/**
 * Remote-configurable feature flags. The values here are the defaults used
 * before the first successful config fetch.
 */
data class FeatureFlags(
    val instantCheckoutEnabled: Boolean = false,
)
