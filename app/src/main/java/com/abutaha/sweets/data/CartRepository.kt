package com.abutaha.sweets.data

import com.abutaha.sweets.model.AddOn
import com.abutaha.sweets.model.CartItem
import com.abutaha.sweets.model.Product
import com.abutaha.sweets.model.WeightOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

object CartRepository {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    private val _deliveryFee = MutableStateFlow(40.0)
    val deliveryFee: StateFlow<Double> = _deliveryFee.asStateFlow()

    init {
        // Pre-populate cart matching the design mockup (Cart UI-4):
        // 1. Kunafa Nablusieh (1kg) - 320 EGP
        // 2. Mixed Baklava (0.5kg) x 2 - 220 EGP each
        // 3. Basbousa with Cream (1kg) - 270 EGP
        val kunafa = SampleData.products.firstOrNull { it.id == "prod_kunafa_nablusi" }
        val baklava = SampleData.products.firstOrNull { it.id == "prod_baklava_mixed" }
        val basbousa = SampleData.products.firstOrNull { it.id == "prod_basbousa_cream" }

        val initialList = mutableListOf<CartItem>()
        if (kunafa != null) {
            initialList.add(
                CartItem(
                    id = "cart_1",
                    product = kunafa,
                    selectedWeight = WeightOption("1kg", "1 كجم", "1 Kg", 1.0),
                    quantity = 1
                )
            )
        }
        if (baklava != null) {
            initialList.add(
                CartItem(
                    id = "cart_2",
                    product = baklava,
                    selectedWeight = WeightOption("0.5kg", "0.5 كجم", "0.5 Kg", 0.5),
                    quantity = 2
                )
            )
        }
        if (basbousa != null) {
            initialList.add(
                CartItem(
                    id = "cart_3",
                    product = basbousa,
                    selectedWeight = WeightOption("1kg", "1 كجم", "1 Kg", 1.0),
                    quantity = 1
                )
            )
        }
        _cartItems.value = initialList
    }

    fun addItem(
        product: Product,
        weight: WeightOption,
        addOns: List<AddOn> = emptyList(),
        quantity: Int = 1
    ) {
        _cartItems.update { current ->
            val existingIndex = current.indexOfFirst {
                it.product.id == product.id && it.selectedWeight.id == weight.id &&
                        it.selectedAddOns.map { a -> a.id }.sorted() == addOns.map { a -> a.id }.sorted()
            }
            if (existingIndex >= 0) {
                current.mapIndexed { idx, item ->
                    if (idx == existingIndex) item.copy(quantity = item.quantity + quantity)
                    else item
                }
            } else {
                current + CartItem(
                    id = UUID.randomUUID().toString(),
                    product = product,
                    selectedWeight = weight,
                    selectedAddOns = addOns,
                    quantity = quantity
                )
            }
        }
    }

    fun updateQuantity(itemId: String, newQty: Int) {
        if (newQty <= 0) {
            removeItem(itemId)
        } else {
            _cartItems.update { list ->
                list.map { if (it.id == itemId) it.copy(quantity = newQty) else it }
            }
        }
    }

    fun removeItem(itemId: String) {
        _cartItems.update { list -> list.filterNot { it.id == itemId } }
    }

    fun applyCoupon(code: String): Boolean {
        return if (code.trim().equals("ABUTAHA", ignoreCase = true) || code.trim().equals("TAHA", ignoreCase = true)) {
            _appliedCoupon.value = code.trim().uppercase()
            true
        } else {
            false
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun setDeliveryPickup(isPickup: Boolean) {
        _deliveryFee.value = if (isPickup) 0.0 else 40.0
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _appliedCoupon.value = null
    }

    fun getSubtotal(): Double = _cartItems.value.sumOf { it.totalPrice }

    fun getDiscount(): Double {
        return if (_appliedCoupon.value != null) 50.0 else 0.0
    }

    fun getTotal(): Double {
        val sub = getSubtotal()
        if (sub == 0.0) return 0.0
        return (sub + _deliveryFee.value - getDiscount()).coerceAtLeast(0.0)
    }
}

