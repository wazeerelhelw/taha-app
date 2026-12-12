package com.abutaha.sweets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.R
import com.abutaha.sweets.data.CartRepository
import com.abutaha.sweets.data.SampleData
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.Category
import com.abutaha.sweets.model.Product
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.components.ProductCard
import com.abutaha.sweets.ui.components.SectionHeader
import com.abutaha.sweets.ui.theme.*

@Composable
fun HomeScreen(
    onProductClick: (Product) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onOffersClick: () -> Unit,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onBranchesClick: () -> Unit
) {
    val isArabic = UserSession.IS_ARABIC
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        Pair(Category.KUNAFA, R.drawable.img_cat_kunafa),
        Pair(Category.BAKLAVA, R.drawable.img_cat_baklava),
        Pair(Category.BASBOUSA, R.drawable.img_cat_basbousa),
        Pair(Category.TORTE, R.drawable.img_cat_torte),
        Pair(Category.OTHER, R.drawable.img_cat_other)
    )

    val bestSellers = SampleData.products.filter { it.isBestSeller }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundScreen)
    ) {
        // Top App Bar matching Mockup-2
        AppTopBar(
            showCart = true,
            showSearch = true,
            onCartClick = onCartClick,
            onSearchClick = onSearchClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 16.dp)
        ) {
            // Location Header from Collection Screen 2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrownDark)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "الموقع",
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "القاهرة - الجيزة",
                        fontSize = 12.sp,
                        color = Color(0xFFE8DCCB),
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "فروعنا",
                    fontSize = 12.sp,
                    color = GoldLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onBranchesClick() }
                )
            }

            // Search bar input field matching Mockup-2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBackground)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) "ابحث عن حلوياتك المفضلة..." else "Search for desserts...",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSearchClick() }
                    )
                }
            }

            // Hero Carousel Banner matching Mockup-2
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        val kunafa = SampleData.products.firstOrNull { it.id == "prod_kunafa_nablusi" }
                        if (kunafa != null) onProductClick(kunafa)
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrownDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    // Hero Image
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_kunafa),
                        contentDescription = "كنافة أبو طه",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Text & Order CTA overlay
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "كنافة أبو طه",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "بطعم أصيل .. وجودة لا تُضاهى",
                                fontSize = 12.sp,
                                color = GoldSurface
                            )
                        }

                        // Order CTA Button
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(GoldPrimary)
                                .clickable {
                                    val kunafa = SampleData.products.firstOrNull { it.id == "prod_kunafa_nablusi" }
                                    if (kunafa != null) {
                                        CartRepository.addItem(
                                            product = kunafa,
                                            weight = kunafa.availableWeights.first()
                                        )
                                        onCartClick()
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = TextWhite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "اطلب الآن",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }

            // Dots indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BorderLight)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BorderLight)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Categories horizontal list matching Mockup-2
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { (category, imgRes) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onCategoryClick(category) }
                    ) {
                        Card(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = imgRes),
                                    contentDescription = category.titleAr,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isArabic) category.titleAr else category.titleEn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Best Sellers Section Header
            SectionHeader(
                title = "الأكثر مبيعاً 👑",
                actionText = "عرض الكل >",
                onActionClick = { onCategoryClick(Category.ALL) }
            )

            // Best Sellers Products Horizontal Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(bestSellers) { product ->
                    ProductCard(
                        product = product,
                        onProductClick = onProductClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Special Offers Banner matching Mockup-2
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOffersClick() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BrownDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_offer_banner),
                        contentDescription = "العروض الخاصة",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "عروض خاصة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "وخصومات مميزة %",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldLight
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldPrimary)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "اكتشف العروض >",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

