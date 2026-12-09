package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.models.GiftCardOption
import com.example.models.UserAccount
import com.example.ui.components.RealisticEMVChip
import com.example.ui.components.RealisticMetallicButton
import com.example.ui.components.RealisticSectionHeader
import com.example.ui.components.RealisticStatusBadge
import com.example.ui.components.SecureWithdrawalComponent
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldGlowBrush
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.viewmodel.RewardsViewModel
import java.util.Locale

@Composable
fun CashoutScreen(
    viewModel: RewardsViewModel,
    userAccount: UserAccount,
    modifier: Modifier = Modifier
) {
    var selectedGiftCard by remember { mutableStateOf<GiftCardOption?>(null) }
    var recipientEmail by remember(userAccount.email) { mutableStateOf(userAccount.email) }

    if (selectedGiftCard != null) {
        val option = selectedGiftCard!!
        val isEmailValid = recipientEmail.trim().contains("@") && recipientEmail.trim().contains(".")
        AlertDialog(
            onDismissRequest = { selectedGiftCard = null },
            title = {
                Text("Redeem ${option.methodName}", fontWeight = FontWeight.Bold, color = TextWhite)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Redeem ${option.minPoints} PTS for a \$${String.format(Locale.US, "%.2f", option.usdValue)} ${option.methodName}.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = recipientEmail,
                        onValueChange = { recipientEmail = it },
                        label = { Text("Delivery Email", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated,
                            focusedBorderColor = EmeraldCash,
                            unfocusedBorderColor = ObsidianBorder
                        )
                    )
                }
            },
            containerColor = ObsidianCard,
            confirmButton = {
                RealisticMetallicButton(
                    text = "Confirm Redeem",
                    brush = EmeraldGlowBrush,
                    contentColor = Color.White,
                    enabled = isEmailValid,
                    onClick = {
                        val dest = recipientEmail.trim()
                        selectedGiftCard = null
                        viewModel.submitWithdrawal(
                            amountUsd = option.usdValue,
                            method = option.methodName,
                            category = "Gift Card",
                            destination = dest
                        )
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { selectedGiftCard = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Premier Balance Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .shadow(16.dp, RoundedCornerShape(22.dp), spotColor = GoldMetallic.copy(alpha = 0.35f))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFFFE082).copy(alpha = 0.8f),
                                Color(0xFFD4AF37).copy(alpha = 0.4f),
                                Color(0xFF1E2538)
                            )
                        ),
                        RoundedCornerShape(22.dp)
                    ),
                shape = RoundedCornerShape(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF1E2538),
                                    Color(0xFF111726),
                                    Color(0xFF090D15)
                                )
                            )
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gold_vip_card),
                        contentDescription = "RewardsHub Premier Card",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RealisticEMVChip()
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Protected Wallet",
                                    tint = GoldMetallic.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF261D10))
                                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = userAccount.vipTier.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldMetallic,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "AVAILABLE EARNINGS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 1.2.sp
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${userAccount.pointsBalance}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextWhite,
                                    letterSpacing = (-0.5).sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PTS",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldMetallic,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "≈ $${String.format(Locale.US, "%.2f", userAccount.pointsBalance / 1000.0)} USD",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldCash,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL WITHDRAWN: $${String.format(Locale.US, "%.2f", userAccount.totalWithdrawnUsd)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite.copy(alpha = 0.85f),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = userAccount.username.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Secure Cash & Crypto Withdrawal (PayPal & BTC with $10.00 Minimum Validation + Cloud Ledger)
        item {
            SecureWithdrawalComponent(
                viewModel = viewModel,
                userAccount = userAccount
            )
        }

        // Digital Gift Card Redemptions
        item {
            RealisticSectionHeader(
                title = "Redeem for Digital Gift Cards",
                icon = Icons.Default.CardGiftcard,
                accentColor = GoldMetallic
            )
        }

        items(viewModel.giftCardOptions, key = { it.id }) { option ->
            GiftCardOptionItem(
                option = option,
                canAfford = userAccount.pointsBalance >= option.minPoints,
                onClick = {
                    if (userAccount.pointsBalance >= option.minPoints) {
                        selectedGiftCard = option
                    } else {
                        viewModel.showNotification("Need ${option.minPoints} PTS to redeem ${option.methodName}.")
                    }
                }
            )
        }
    }
}

@Composable
fun GiftCardOptionItem(
    option: GiftCardOption,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (canAfford) 6.dp else 2.dp, RoundedCornerShape(18.dp), spotColor = option.accentColor.copy(alpha = 0.3f))
            .border(
                1.dp,
                if (canAfford) option.accentColor.copy(alpha = 0.4f) else ObsidianBorder,
                RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("gift_card_${option.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford) ObsidianCard else ObsidianElevated.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                (if (canAfford) option.accentColor else Color.Gray).copy(alpha = 0.25f),
                                (if (canAfford) option.accentColor else Color.Gray).copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        (if (canAfford) option.accentColor else Color.Gray).copy(alpha = 0.45f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = option.methodName,
                    tint = if (canAfford) option.accentColor else Color.Gray,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.methodName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (canAfford) TextWhite else TextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${option.minPoints} PTS",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = if (canAfford) GoldMetallic else TextMuted
                )
                Text(
                    text = "(\$${String.format(Locale.US, "%.2f", option.usdValue)})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canAfford) EmeraldCash else TextMuted
                )
                if (canAfford) {
                    Spacer(modifier = Modifier.height(4.dp))
                    RealisticStatusBadge(text = "READY", color = EmeraldCash)
                }
            }
        }
    }
}
