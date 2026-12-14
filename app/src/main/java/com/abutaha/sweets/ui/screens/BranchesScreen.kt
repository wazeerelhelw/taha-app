package com.abutaha.sweets.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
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
import com.abutaha.sweets.data.SampleData
import com.abutaha.sweets.data.StorefrontApi
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.Branch
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.*
import java.io.IOException
import org.json.JSONException

@Composable
fun BranchesScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = UserSession.IS_ARABIC
    var selectedCity by remember { mutableStateOf("الجيزة") }
    var branches by remember {
        mutableStateOf(if (StorefrontApi.isConfigured) emptyList() else SampleData.branches)
    }
    var loading by remember { mutableStateOf(StorefrontApi.isConfigured) }
    var loadFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        if (StorefrontApi.isConfigured) {
            loading = true
            loadFailed = false
            try {
                branches = StorefrontApi.branches()
            } catch (_: IOException) {
                loadFailed = true
            } catch (_: JSONException) {
                loadFailed = true
            } finally {
                loading = false
            }
        }
    }

    val filteredBranches = branches.filter {
        if (selectedCity == "الكل") true else it.cityAr == selectedCity
    }

    fun openBranchAction(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "لا يوجد تطبيق متاح لتنفيذ هذا الإجراء", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isArabic) "فروعنا" else "Our Branches",
                showBackButton = true,
                showCart = false,
                onBackClick = onBackClick
            )
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // City Filter Tabs matching Collection-8
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBackground)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("الجيزة", "القاهرة", "الكل").forEach { city ->
                        val isSelected = selectedCity == city
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) GoldPrimary else Color.Transparent)
                                .clickable { selectedCity = city }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = city,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) TextWhite else TextSecondary
                            )
                        }
                    }
                }
            }

            when {
                loading -> item { CircularProgressIndicator(Modifier.padding(12.dp)) }
                loadFailed -> item {
                    Text("تعذر تحميل الفروع")
                    TextButton(onClick = { attempt++ }) { Text("إعادة المحاولة") }
                }
                filteredBranches.isEmpty() -> item { Text("لا توجد فروع في هذه المنطقة") }
            }

            items(filteredBranches, key = { it.id }) { branch ->
                val phone = branch.phone.trim()
                val canCall = phone.matches(Regex("\\+?[0-9][0-9 ()-]{2,24}"))
                val coordinates = if (branch.latitude != null && branch.longitude != null) {
                    "${branch.latitude},${branch.longitude}"
                } else {
                    null
                }
                BranchCard(
                    branch = branch,
                    isArabic = isArabic,
                    onCallClick = if (canCall) {
                        { openBranchAction(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))) }
                    } else null,
                    onDirectionsClick = if (coordinates != null) {
                        {
                            val destination = Uri.encode("$coordinates(${branch.nameAr})")
                            openBranchAction(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$coordinates?q=$destination")))
                        }
                    } else null
                )
            }
        }
    }
}

@Composable
fun BranchCard(
    branch: Branch,
    isArabic: Boolean,
    onCallClick: (() -> Unit)?,
    onDirectionsClick: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Storefront Image
                if (branch.imageRes != null) Image(
                    painter = painterResource(id = branch.imageRes),
                    contentDescription = branch.nameAr,
                    modifier = Modifier
                        .size(75.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                if (branch.imageRes != null) Spacer(modifier = Modifier.width(12.dp))

                // Branch Details
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isArabic) branch.nameAr else branch.nameEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isArabic) branch.addressAr else branch.addressEn,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isArabic) branch.workingHoursAr else branch.workingHoursEn,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Divider(color = BorderLight, modifier = Modifier.padding(vertical = 10.dp))

            // Action Buttons (Call & Directions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Call Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, GoldPrimary, RoundedCornerShape(18.dp))
                        .clickable(enabled = onCallClick != null) { onCallClick?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "اتصال",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldDark
                        )
                    }
                }

                // Directions Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (onDirectionsClick != null) GoldPrimary else TextMuted)
                        .clickable(enabled = onDirectionsClick != null) { onDirectionsClick?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = null,
                            tint = TextWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "الاتجاهات",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                }
            }
        }
    }
}

