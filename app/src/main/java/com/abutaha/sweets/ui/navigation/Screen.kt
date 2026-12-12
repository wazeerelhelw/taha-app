package com.abutaha.sweets.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Otp : Screen("otp/{phone}") {
        fun createRoute(phone: String) = "otp/$phone"
    }
    object Main : Screen("main?tab={tab}") {
        fun createRoute(tab: Int = 0) = "main?tab=$tab"
    }
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object OrderConfirmation : Screen("order_confirmation/{orderId}") {
        fun createRoute(orderId: String) = "order_confirmation/$orderId"
    }
    object OrderTracking : Screen("order_tracking/{orderId}") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }
    object Branches : Screen("branches")
    object Offers : Screen("offers")
}

enum class MainTab(val index: Int, val titleAr: String, val titleEn: String) {
    HOME(0, "الرئيسية", "Home"),
    CATEGORIES(1, "الأقسام", "Categories"),
    OFFERS(2, "العروض", "Offers"),
    ORDERS(3, "طلباتي", "Orders"),
    PROFILE(4, "حسابي", "Profile")
}

