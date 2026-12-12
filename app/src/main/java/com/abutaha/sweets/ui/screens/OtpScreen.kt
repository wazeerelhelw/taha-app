package com.abutaha.sweets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    phone: String,
    onVerifySuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    var otpCode by remember { mutableStateOf("1234") }
    var timerSeconds by remember { mutableIntStateOf(59) }
    var isTimerActive by remember { mutableStateOf(true) }

    LaunchedEffect(isTimerActive) {
        if (isTimerActive) {
            while (timerSeconds > 0) {
                delay(1000)
                timerSeconds--
            }
            isTimerActive = false
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundScreen)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = BrownDark
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "رمز التحقق",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "تأكيد رقم الهاتف",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "تم إرسال رمز التحقق المكون من 4 أرقام إلى الرقم\n$phone",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // OTP Digits display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0..3).forEach { index ->
                        val char = otpCode.getOrNull(index)?.toString() ?: ""
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.5.dp,
                                    if (char.isNotEmpty()) GoldPrimary else BorderLight,
                                    RoundedCornerShape(14.dp)
                                )
                                .background(CardBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrownDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Hidden / direct OTP input field
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { if (it.length <= 4) otpCode = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("أدخل الرمز للتعديل (الافتراضي 1234)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(0.8f)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Resend Timer
                if (isTimerActive) {
                    Text(
                        text = "إعادة إرسال الرمز خلال 00:${timerSeconds.toString().padStart(2, '0')}",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                } else {
                    Text(
                        text = "إعادة إرسال رمز التحقق الآن",
                        fontSize = 13.sp,
                        color = GoldDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            timerSeconds = 59
                            isTimerActive = true
                        }
                    )
                }
            }

            // Confirm Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                AbuTahaButton(
                    text = "تأكيد ومتابعة",
                    onClick = {
                        UserSession.login(phone)
                        onVerifySuccess()
                    },
                    enabled = otpCode.length == 4
                )
            }
        }
    }
}

