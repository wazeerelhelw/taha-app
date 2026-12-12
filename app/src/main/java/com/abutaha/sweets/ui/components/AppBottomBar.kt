package com.abutaha.sweets.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.ui.navigation.MainTab
import com.abutaha.sweets.ui.theme.BrownDark
import com.abutaha.sweets.ui.theme.GoldPrimary
import com.abutaha.sweets.ui.theme.TextWhite

data class BottomNavItem(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AppBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = UserSession.IS_ARABIC

    val navItems = listOf(
        BottomNavItem(MainTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(MainTab.CATEGORIES, Icons.Filled.GridView, Icons.Outlined.GridView),
        BottomNavItem(MainTab.OFFERS, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
        BottomNavItem(MainTab.ORDERS, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        BottomNavItem(MainTab.PROFILE, Icons.Filled.Person, Icons.Outlined.Person)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BrownDark)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEach { item ->
            val isSelected = currentTab == item.tab
            val title = if (isArabic) item.tab.titleAr else item.tab.titleEn

            if (isSelected) {
                // Active pill tab matching mockup
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(GoldPrimary)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = item.selectedIcon,
                        contentDescription = title,
                        tint = BrownDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        color = BrownDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(item.tab) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.unselectedIcon,
                        contentDescription = title,
                        tint = Color(0xFFD4C3B3),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = title,
                        color = Color(0xFFD4C3B3),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
    }
}

