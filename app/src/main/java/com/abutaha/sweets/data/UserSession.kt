package com.abutaha.sweets.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object UserSession {

    const val IS_ARABIC = true

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow("أحمد محمود")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userPhone = MutableStateFlow("+20 100 741 9344")
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    private val _userAddress = MutableStateFlow("الجيزة - ميدان الجيزة، شارع جامعة الدول العربية، عمارة 15")
    val userAddress: StateFlow<String> = _userAddress.asStateFlow()

    private val _favorites = MutableStateFlow(setOf("prod_kunafa_nablusi", "prod_baklava_mixed"))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    fun toggleFavorite(productId: String) {
        _favorites.update { current ->
            if (current.contains(productId)) current - productId
            else current + productId
        }
    }

    fun login(phone: String) {
        _userPhone.value = phone
        _isLoggedIn.value = true
    }

    fun logout() {
        _isLoggedIn.value = false
    }
}

