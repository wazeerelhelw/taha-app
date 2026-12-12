package com.abutaha.sweets.model

data class CartItem(
    val id: String,
    val product: Product,
    val selectedWeight: WeightOption,
    val selectedAddOns: List<AddOn> = emptyList(),
    val quantity: Int = 1
) {
    val unitPrice: Double
        get() {
            val weightBase = product.basePrice * selectedWeight.multiplier
            val addOnsTotal = selectedAddOns.sumOf { it.price }
            return weightBase + addOnsTotal
        }

    val totalPrice: Double
        get() = unitPrice * quantity
}

