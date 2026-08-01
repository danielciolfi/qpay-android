package com.qpay.checkout

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CheckoutActivity : ComponentActivity() {

    private val viewModel: CheckoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        lifecycleScope.launch {
            viewModel.state.collectLatest { state ->
                when (state) {
                    is CheckoutState.Complete -> finishWithSuccess(state.transactionId)
                    is CheckoutState.Error -> showError(state.message)
                    else -> Unit
                }
            }
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun finishWithSuccess(transactionId: String) {
        setResult(RESULT_OK)
        finish()
    }
}
