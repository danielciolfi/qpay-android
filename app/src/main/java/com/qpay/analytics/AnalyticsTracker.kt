package com.qpay.analytics

/**
 * Thin wrapper over the analytics SDK.
 *
 * Event names are shared with the iOS client. There is a spreadsheet somewhere
 * that is supposed to be the source of truth for them.
 */
interface AnalyticsTracker {
    fun track(name: String, params: Map<String, Any?> = emptyMap())
}
