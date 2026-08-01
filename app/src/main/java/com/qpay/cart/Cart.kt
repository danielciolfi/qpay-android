package com.qpay.cart

data class CartItem(
    val sku: String,
    val quantity: Int,
    val unitPriceMinor: Long,
)

data class Cart(
    val items: List<CartItem> = emptyList(),
    val currency: String = "EUR",
) {
    val totalMinor: Long
        get() = items.sumOf { it.unitPriceMinor * it.quantity }
}
