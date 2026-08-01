package com.qpay.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qpay.analytics.AnalyticsTracker
import com.qpay.cart.Cart
import com.qpay.config.FeatureFlags
import com.qpay.payment.PaymentClient
import com.qpay.payment.PaymentResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val MAX_PAYMENT_ATTEMPTS = 3
private const val RETRY_DELAY_MS = 1_000L

class CheckoutViewModel(
    private val paymentClient: PaymentClient,
    private val analytics: AnalyticsTracker,
    private val flags: FeatureFlags,
    private val cart: Cart,
) : ViewModel() {

    private val _state = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun submit(paymentToken: String) {
        viewModelScope.launch {
            analytics.track(
                name = "begin_checkout",
                params = mapOf(
                    "value" to cart.totalMinor,
                    "currency" to cart.currency,
                    "item_count" to cart.items.size,
                    "instant" to flags.instantCheckoutEnabled,
                ),
            )

            _state.value = CheckoutState.Submitting

            val result = chargeWithRetry(paymentToken)

            _state.value = when (result) {
                is PaymentResult.Success -> {
                    analytics.track(
                        name = "purchase",
                        params = mapOf("transaction_id" to result.transactionId),
                    )
                    CheckoutState.Complete(result.transactionId)
                }

                is PaymentResult.Declined ->
                    CheckoutState.Error("Payment could not be completed.")

                is PaymentResult.NetworkError ->
                    CheckoutState.Error("Payment could not be completed.")
            }
        }
    }

    /**
     * Retries the charge when the gateway is unreachable. A declined card is a
     * final answer and is never retried.
     */
    private suspend fun chargeWithRetry(paymentToken: String): PaymentResult {
        var lastResult: PaymentResult = PaymentResult.NetworkError(
            IllegalStateException("no attempt made"),
        )

        repeat(MAX_PAYMENT_ATTEMPTS) { attempt ->
            val result = paymentClient.charge(
                amountMinor = cart.totalMinor,
                currency = cart.currency,
                paymentToken = paymentToken,
            )

            if (result !is PaymentResult.NetworkError) {
                return result
            }

            lastResult = result

            if (attempt < MAX_PAYMENT_ATTEMPTS - 1) {
                delay(RETRY_DELAY_MS)
            }
        }

        return lastResult
    }
}
