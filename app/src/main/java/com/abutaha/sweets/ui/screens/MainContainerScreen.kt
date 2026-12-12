package com.abutaha.sweets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.abutaha.sweets.model.Category
import com.abutaha.sweets.model.Order
import com.abutaha.sweets.model.Product
import com.abutaha.sweets.ui.components.AppBottomBar
import com.abutaha.sweets.ui.navigation.MainTab
import com.abutaha.sweets.ui.theme.BackgroundScreen

@Composable
fun MainContainerScreen(
    initialTab: MainTab = MainTab.HOME,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onOrderClick: (Order) -> Unit,
    onBranchesClick: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(initialTab) }
    var selectedCategoryForTab by remember { mutableStateOf(Category.ALL) }

    Scaffold(
        bottomBar = {
            AppBottomBar(
                currentTab = currentTab,
                onTabSelected = { newTab -> currentTab = newTab }
            )
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentTab) {
                MainTab.HOME -> HomeScreen(
                    onProductClick = onProductClick,
                    onCategoryClick = { cat ->
                        selectedCategoryForTab = cat
                        currentTab = MainTab.CATEGORIES
                    },
                    onOffersClick = { currentTab = MainTab.OFFERS },
                    onCartClick = onCartClick,
                    onSearchClick = { currentTab = MainTab.CATEGORIES },
                    onBranchesClick = onBranchesClick
                )

                MainTab.CATEGORIES -> CategoriesScreen(
                    initialCategory = selectedCategoryForTab,
                    onProductClick = onProductClick,
                    onCartClick = onCartClick
                )

                MainTab.OFFERS -> OffersScreen(
                    onCartClick = onCartClick
                )

                MainTab.ORDERS -> OrdersScreen(
                    onOrderClick = onOrderClick,
                    onCartClick = onCartClick,
                    onNotificationsClick = {
                        Toast.makeText(context, "لديك 3 إشعارات جديدة بخصوص طلباتك وعروض اليوم!", Toast.LENGTH_SHORT).show()
                    }
                )

                MainTab.PROFILE -> ProfileScreen(
                    onLogout = onLogout,
                    onBranchesClick = onBranchesClick
                )
            }
        }
    }
}

