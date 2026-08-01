package com.qpay.checkout

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data object Submitting : CheckoutState
    data class Complete(val transactionId: String) : CheckoutState
    data class Error(val message: String) : CheckoutState
}
