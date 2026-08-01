package com.qpay.checkout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.checkout_error_title)
            .setMessage(message)
            .setPositiveButton(R.string.action_ok, null)
            .show()
    }

    private fun finishWithSuccess(transactionId: String) {
        setResult(RESULT_OK)
        finish()
    }
}
