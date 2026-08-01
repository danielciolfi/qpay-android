package com.qpay.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qpay.cart.Cart
import com.qpay.payment.PaymentClient
import com.qpay.payment.PaymentResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckoutViewModel(
    private val paymentClient: PaymentClient,
    private val cart: Cart,
) : ViewModel() {

    private val _state = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun submit(paymentToken: String) {
        viewModelScope.launch {
            _state.value = CheckoutState.Submitting

            val result = paymentClient.charge(
                amountMinor = cart.totalMinor,
                currency = cart.currency,
                paymentToken = paymentToken,
            )

            _state.value = when (result) {
                is PaymentResult.Success -> CheckoutState.Complete(result.transactionId)
                is PaymentResult.Declined -> CheckoutState.Error("Card declined.")
                is PaymentResult.NetworkError -> CheckoutState.Error("Something went wrong.")
            }
        }
    }
}
