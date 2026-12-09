package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.models.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CompanionViewModel

@Composable
fun CashoutScreen(
    viewModel: CompanionViewModel,
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    var selectedMethod by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val methods = listOf(
        CashoutMethod("PayPal Instant Cash", "Direct to verified PayPal account", 5000, 5.00, Icons.Default.MonetizationOn, Color(0xFF0070BA), "PayPal"),
        CashoutMethod("Bitcoin Crypto Wallet", "Direct on-chain satoshi transfer", 10000, 10.00, Icons.Default.CurrencyBitcoin, BitcoinOrange, "BTC"),
        CashoutMethod("Amazon Digital Gift Card", "Instant voucher code delivery", 1000, 1.00, Icons.Default.CardGiftcard, Color(0xFFFF9900), "Amazon"),
        CashoutMethod("Visa Virtual Card", "Usable anywhere online worldwide", 5000, 5.00, Icons.Default.Payment, Color(0xFF3B82F6), "Visa")
    )

    if (showDialog && selectedMethod != null) {
        val method = methods.find { it.name == selectedMethod }
        if (method != null) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = {
                    Text("Confirm Payout", fontWeight = FontWeight.Bold, color = TextWhite)
                },
                text = {
                    Text(
                        "Are you sure you want to withdraw \$${String.format("%.2f", method.usdValue)} USD via ${method.name}? This will deduct ${method.minPoints} Points from your balance.",
                        color = TextMuted
                    )
                },
                containerColor = ObsidianCard,
                confirmButton = {
                    RealisticMetallicButton(
                        text = "Confirm Withdraw",
                        brush = EmeraldGlowBrush,
                        contentColor = Color.White,
                        onClick = {
                            viewModel.withdrawPoints(method.minPoints, method.name)
                            showDialog = false
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Realistic VIP Debit / Credit Card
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
                    // Subtle background carbon texture / image
                    Image(
                        painter = painterResource(id = R.drawable.img_gold_vip_card),
                        contentDescription = "VIP Titanium Card Graphic",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f
                    )

                    // Card Foreground Info
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Card Top Row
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
                                    contentDescription = "Contactless / Secure",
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
                                    text = "PURPLEREYN PREMIER",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldMetallic,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Points Balance Display
                        Column {
                            Text(
                                text = "AVAILABLE BALANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 1.2.sp
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${userProfile.pointsBalance}",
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
                                    text = "≈ $${String.format("%.2f", userProfile.pointsBalance / 1000.0)} USD",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldCash,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        // Card Bottom Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "••••  ••••  ••••  9812",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite.copy(alpha = 0.85f),
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = userProfile.username.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Secure Withdrawal Component (PayPal / BTC with $10.00 Min Threshold Validation)
        item {
            SecureWithdrawalComponent(
                viewModel = viewModel,
                userProfile = userProfile
            )
        }

        // Realistic Direct PayPal Deposit CTA
        item {
            RealisticGlassCard(
                borderBrush = Brush.horizontalGradient(
                    listOf(PayPalBlue.copy(alpha = 0.8f), VividCyan.copy(alpha = 0.5f))
                ),
                backgroundBrush = Brush.verticalGradient(
                    listOf(Color(0xFF0E223D), Color(0xFF091424))
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PayPalButtonBrush)
                            .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = PayPalBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "PayPal",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Add Funds & PayPal Banking",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Instant credit card & PayPal checkout gateway",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                RealisticMetallicButton(
                    text = "Deposit with PayPal",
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
            }
        }

        item {
            RealisticSectionHeader(title = "Withdrawal Methods", icon = Icons.Default.AccountBalanceWallet, accentColor = EmeraldCash)
        }

        items(methods) { method ->
            CashoutItemRealistic(
                method = method,
                canAfford = userProfile.pointsBalance >= method.minPoints,
                onClick = {
                    if (userProfile.pointsBalance >= method.minPoints) {
                        selectedMethod = method.name
                        showDialog = true
                    } else {
                        viewModel.showNotification("Need ${method.minPoints} pts for ${method.name}")
                    }
                }
            )
        }
    }
}

data class CashoutMethod(
    val name: String,
    val subtitle: String,
    val minPoints: Int,
    val usdValue: Double,
    val icon: ImageVector,
    val color: Color,
    val brandTag: String
)

@Composable
fun CashoutItemRealistic(
    method: CashoutMethod,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (canAfford) 6.dp else 2.dp, RoundedCornerShape(18.dp), spotColor = method.color.copy(alpha = 0.3f))
            .border(
                1.dp,
                if (canAfford) method.color.copy(alpha = 0.4f) else ObsidianBorder,
                RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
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
            // Realistic Icon Shield
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                (if (canAfford) method.color else Color.Gray).copy(alpha = 0.25f),
                                (if (canAfford) method.color else Color.Gray).copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        (if (canAfford) method.color else Color.Gray).copy(alpha = 0.45f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = method.icon,
                    contentDescription = null,
                    tint = if (canAfford) method.color else Color.Gray,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = method.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (canAfford) TextWhite else TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = method.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${method.minPoints} PTS",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = if (canAfford) GoldMetallic else TextMuted
                )
                Text(
                    text = "(\$${String.format("%.2f", method.usdValue)})",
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

