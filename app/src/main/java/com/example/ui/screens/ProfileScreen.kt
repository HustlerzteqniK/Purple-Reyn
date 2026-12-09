package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.models.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CompanionViewModel

@Composable
fun ProfileScreen(
    viewModel: CompanionViewModel,
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showVoucherDialog by remember { mutableStateOf(false) }
    var voucherCode by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Realistic VIP Profile Avatar Card
        item {
            RealisticGlassCard(
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFDF70).copy(alpha = 0.7f),
                        ElectricAmethyst.copy(alpha = 0.4f),
                        ObsidianBorder
                    )
                ),
                backgroundBrush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF1E2436),
                        Color(0xFF131826),
                        Color(0xFF0C101B)
                    )
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        // Avatar Outer Golden Glowing Halo
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .shadow(12.dp, CircleShape, spotColor = GoldMetallic)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            ElectricAmethyst.copy(alpha = 0.4f),
                                            Color(0xFF1A1F30)
                                        )
                                    )
                                )
                                .border(
                                    2.5.dp,
                                    Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFFFDF70),
                                            ElectricAmethyst,
                                            VividCyan,
                                            Color(0xFFFFDF70)
                                        )
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile Avatar",
                                tint = TextWhite,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        // Realistic Camera / Badge Action Button
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(AmethystGlowBrush)
                                .border(1.5.dp, ObsidianDark, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Edit Avatar",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = userProfile.username,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = TextWhite,
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Member",
                            tint = VividCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "ACCOUNT ID: ${userProfile.userId.uppercase()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    RealisticStatusBadge(
                        text = "${userProfile.vipTier.uppercase()} MEMBER",
                        color = GoldMetallic
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    RealisticMetallicButton(
                        text = "Customize Profile Avatar",
                        icon = Icons.Default.CameraAlt,
                        brush = TitaniumCardBrush,
                        contentColor = TextWhite,
                        onClick = { viewModel.setUserProfileImage("avatar_updated_sample") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_set_profile_image")
                    )
                }
            }
        }

        // Realistic Membership & Stats Details Card
        item {
            RealisticGlassCard {
                RealisticSectionHeader(
                    title = "Membership & Analytics",
                    icon = Icons.Default.Stars,
                    accentColor = GoldMetallic
                )

                Spacer(modifier = Modifier.height(10.dp))

                ProfileDetailRowRealistic("Tier Standing", userProfile.vipTier, GoldMetallic)
                ProfileDetailRowRealistic("Points Balance", "${userProfile.pointsBalance} PTS", TextWhite)
                ProfileDetailRowRealistic("Estimated Value", "≈ $${String.format("%.2f", userProfile.pointsBalance / 1000.0)} USD", EmeraldCash)
                ProfileDetailRowRealistic("Active Vouchers", "${userProfile.activeVouchers} Available", VividCyan)
                ProfileDetailRowRealistic("Custom AI Created", "${userProfile.customAiCharactersCreated} Companions", ElectricAmethyst)
            }
        }

        // Realistic Banking, PayPal & Hollywood Topup Card
        item {
            RealisticGlassCard(
                borderBrush = Brush.verticalGradient(
                    listOf(PayPalBlue.copy(alpha = 0.6f), Color(0xFF6D28D9).copy(alpha = 0.4f))
                )
            ) {
                RealisticSectionHeader(
                    title = "Banking & Voucher Topup",
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = VividCyan
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Deposit securely using verified global payment gateways or redeem retail vouchers for instant balance topup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                RealisticMetallicButton(
                    text = "Add Banking Details & Deposit (PayPal)",
                    icon = Icons.Default.AccountBalanceWallet,
                    brush = PayPalButtonBrush,
                    contentColor = Color.White,
                    onClick = {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://www.paypal.com/")
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                RealisticMetallicButton(
                    text = "Redeem Hollywood Topup Voucher",
                    icon = Icons.Default.CardGiftcard,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF6D28D9),
                            Color(0xFF8B5CF6),
                            Color(0xFFEC4899)
                        )
                    ),
                    contentColor = Color.White,
                    onClick = { showVoucherDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showVoucherDialog) {
        AlertDialog(
            onDismissRequest = { showVoucherDialog = false },
            title = {
                Text(
                    "Redeem Hollywood Voucher",
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            },
            text = {
                Column {
                    Text(
                        "Enter your Hollywood topup voucher serial / pin to credit your account immediately:",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = voucherCode,
                        onValueChange = { voucherCode = it },
                        singleLine = true,
                        placeholder = { Text("e.g. HW-TOPUP-XXXX-XXXX", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated,
                            focusedBorderColor = ElectricAmethyst,
                            unfocusedBorderColor = ObsidianBorder
                        )
                    )
                }
            },
            containerColor = ObsidianCard,
            confirmButton = {
                RealisticMetallicButton(
                    text = "Redeem Now",
                    brush = PremiumGoldBrush,
                    contentColor = Color(0xFF1A1104),
                    onClick = {
                        showVoucherDialog = false
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://mob.hollywoodbets.net/topup")
                        )
                        context.startActivity(intent)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showVoucherDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun ProfileDetailRowRealistic(label: String, value: String, valueColor: Color = TextWhite) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextMuted,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

