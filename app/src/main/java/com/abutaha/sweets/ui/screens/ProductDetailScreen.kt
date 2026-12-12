package com.abutaha.sweets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.R
import com.abutaha.sweets.data.CartRepository
import com.abutaha.sweets.data.SampleData
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.AddOn
import com.abutaha.sweets.model.Product
import com.abutaha.sweets.model.WeightOption
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.components.QuantitySelector
import com.abutaha.sweets.ui.theme.*

@Composable
fun ProductDetailScreen(
    productId: String,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit
) {
    val context = LocalContext.current
    val product = remember(productId) {
        SampleData.products.firstOrNull { it.id == productId } ?: SampleData.products.first()
    }

    val isArabic = UserSession.IS_ARABIC
    val favorites by UserSession.favorites.collectAsState()
    val isFav = favorites.contains(product.id)

    var selectedWeight by remember { mutableStateOf(product.availableWeights.first()) }
    var selectedAddOns by remember {
        mutableStateOf(
            // Matching Mockup-3: first add-on (Extra pistachio) is checked by default
            setOf(product.availableAddOns.firstOrNull()?.id ?: "")
        )
    }
    var quantity by remember { mutableIntStateOf(1) }

    // Dynamic Price Calculation
    val basePriceForWeight = product.basePrice * selectedWeight.multiplier
    val addOnsPrice = product.availableAddOns
        .filter { selectedAddOns.contains(it.id) }
        .sumOf { it.price }
    val totalPrice = (basePriceForWeight + addOnsPrice) * quantity

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            AppTopBar(
                showBackButton = true,
                showCart = true,
                onBackClick = onBackClick,
                onCartClick = onCartClick
            )
        },
        bottomBar = {
            // Sticky Add to Cart Bar matching Mockup-3
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundScreen)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                color = BackgroundScreen
            ) {
                AbuTahaButton(
                    text = if (isArabic) "أضف إلى السلة (${totalPrice.toInt()} ج.م)" else "Add to Cart (${totalPrice.toInt()} EGP)",
                    icon = Icons.Default.ShoppingCart,
                    onClick = {
                        val chosenAddOns = product.availableAddOns.filter { selectedAddOns.contains(it.id) }
                        CartRepository.addItem(
                            product = product,
                            weight = selectedWeight,
                            addOns = chosenAddOns,
                            quantity = quantity
                        )
                        Toast.makeText(
                            context,
                            if (isArabic) "تمت إضافة ${product.nameAr} إلى السلة بنجاح!" else "Added to cart!",
                            Toast.LENGTH_SHORT
                        ).show()
                        onCartClick()
                    }
                )
            }
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
        ) {
            // Hero Product Image Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(BrownDark)
            ) {
                val detailImageRes = if (product.id == "prod_kunafa_nablusi") R.drawable.img_detail_kunafa else product.imageRes

                Image(
                    painter = painterResource(id = detailImageRes),
                    contentDescription = product.nameAr,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Floating Action buttons on top corners (Favorite & Share)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { UserSession.toggleFavorite(product.id) },
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0x99FFFFFF), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFav) Color(0xFFE53935) else BrownDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            Toast.makeText(context, "مشاركة المنتج...", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0x99FFFFFF), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = BrownDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Rounded Bottom Card matching Mockup-3
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-20).dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundScreen)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Title
                    Text(
                        text = if (isArabic) product.nameAr else product.nameEn,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Description
                    Text(
                        text = if (isArabic) product.descriptionAr else product.descriptionEn,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Price & Rating Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rating: 4.9 (1,248 تقييم)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${product.rating}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "(${product.reviewsCount} ${if (isArabic) "تقييم" else "reviews"})",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }

                        // Price
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${totalPrice.toInt()}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrownDark
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "ج.م" else "EGP",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Select Weight Header with scale icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Scale,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isArabic) "اختر الوزن" else "Select Weight",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Weight selection chips matching Mockup-3
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(product.availableWeights) { weight ->
                            val isSelected = selectedWeight.id == weight.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        1.dp,
                                        if (isSelected) GoldPrimary else BorderLight,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(if (isSelected) GoldPrimary else CardBackground)
                                    .clickable { selectedWeight = weight }
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) weight.labelAr else weight.labelEn,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) TextWhite else TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Optional Add-ons Header with (+) icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isArabic) "إضافات اختيارية" else "Optional Add-ons",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Add-ons list with preview image
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pistachio bowl thumbnail
                        Image(
                            painter = painterResource(id = R.drawable.img_pistachio_bowl),
                            contentDescription = null,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            product.availableAddOns.forEach { addOn ->
                                val isChecked = selectedAddOns.contains(addOn.id)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedAddOns = if (isChecked) {
                                                selectedAddOns - addOn.id
                                            } else {
                                                selectedAddOns + addOn.id
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .border(1.5.dp, GoldPrimary, RoundedCornerShape(4.dp))
                                                .background(if (isChecked) GoldPrimary else Color.Transparent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isChecked) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = TextWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = if (isArabic) addOn.nameAr else addOn.nameEn,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    }

                                    Text(
                                        text = "+${addOn.price.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GoldDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Quantity Row matching Mockup-3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "الكمية" else "Quantity",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        QuantitySelector(
                            quantity = quantity,
                            onQuantityChange = { quantity = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

