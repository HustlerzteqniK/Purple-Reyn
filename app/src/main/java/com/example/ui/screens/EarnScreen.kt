package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Poll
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
fun EarnScreen(
    viewModel: CompanionViewModel,
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    var voucherCode by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Photorealistic Hero Rewards Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .shadow(12.dp, RoundedCornerShape(22.dp), spotColor = ElectricAmethyst.copy(alpha = 0.4f))
                    .border(1.dp, GlassBorderBrush, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_rewards_banner),
                        contentDescription = "Realistic Rewards Hub Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Gradient Scrim for text legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianDark.copy(alpha = 0.88f),
                                        ObsidianDark.copy(alpha = 0.4f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        RealisticStatusBadge(text = "LIVE EARNING ACTIVE", color = EmeraldCash)

                        Column {
                            Text(
                                text = "Earn Real Cash & Crypto",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = TextWhite,
                                fontSize = 19.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Complete surveys, tasks & unlock daily payouts",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Realistic Voucher Redemption Card
        item {
            RealisticGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.horizontalGradient(
                    listOf(ElectricAmethyst.copy(alpha = 0.6f), VividCyan.copy(alpha = 0.4f))
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AmethystGlowBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Redeem Promo Voucher",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Instant bonus points credited to your balance",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = voucherCode,
                    onValueChange = { voucherCode = it },
                    placeholder = { Text("Enter promo code...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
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

                Spacer(modifier = Modifier.height(10.dp))

                RealisticMetallicButton(
                    text = "Apply Promo Voucher",
                    icon = Icons.Default.Stars,
                    brush = PremiumGoldBrush,
                    contentColor = Color(0xFF1A1104),
                    onClick = {
                        if (voucherCode.isNotBlank()) {
                            viewModel.redeemVoucher(voucherCode)
                            voucherCode = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Surveys
        item {
            RealisticSectionHeader(title = "High Paying Surveys", icon = Icons.Default.Poll, accentColor = VividCyan)
        }
        items(listOf(
            EarnOffer("CPX Research", "Complete verified surveys tailored to your demographic.", "Up to 10,000 pts", Icons.Default.Poll, Color(0xFF38BDF8)),
            EarnOffer("BitLabs AI", "Instant payout opinions & market intelligence.", "Up to 5,000 pts", Icons.Default.Poll, Color(0xFF34D399))
        )) { offer ->
            EarnOfferItem(offer = offer, onClick = { viewModel.showNotification("Opening ${offer.title}...") })
        }

        // Adsense
        item {
            RealisticSectionHeader(title = "AdSense & Instant Ads", icon = Icons.Default.MonetizationOn, accentColor = GoldMetallic)
        }
        items(listOf(
            EarnOffer("AdSense Verified Network", "Interact with certified advertiser campaigns for instant cash.", "Random Instant Payout", Icons.Default.MonetizationOn, GoldMetallic)
        )) { offer ->
            EarnOfferItem(offer = offer, onClick = { viewModel.showNotification("Ad clicked! Earning points...") })
        }

        // Offerwalls
        item {
            RealisticSectionHeader(title = "Premier Offerwalls", icon = Icons.Default.MonetizationOn, accentColor = ElectricAmethyst)
        }
        items(listOf(
            EarnOffer("AdGem Gaming", "Play featured 3D games & complete achievements.", "High Yield Rewards", Icons.Default.MonetizationOn, Color(0xFFF59E0B)),
            EarnOffer("RevU Premier", "App installs, fintech trials & subscriptions.", "Multi-Tier Rewards", Icons.Default.MonetizationOn, Color(0xFFEF4444)),
            EarnOffer("AyetStudios", "Premium console-quality mobile games.", "Instant Fast Payout", Icons.Default.MonetizationOn, Color(0xFFA855F7))
        )) { offer ->
            EarnOfferItem(offer = offer, onClick = { viewModel.showNotification("Opening ${offer.title}...") })
        }

        // Watch Videos
        item {
            RealisticSectionHeader(title = "Watch & Earn Video Streams", icon = Icons.Default.PlayCircleFilled, accentColor = Color(0xFFEC4899))
        }
        items(listOf(
            EarnOffer("Hideout.tv High Fidelity", "Stream music, gaming clips & curated channels.", "Passive Auto-Earn", Icons.Default.PlayCircleFilled, Color(0xFFEC4899)),
            EarnOffer("Loot.tv Media Hub", "Discover trending creators with live rewards counter.", "Passive Auto-Earn", Icons.Default.PlayCircleFilled, Color(0xFF06B6D4))
        )) { offer ->
            EarnOfferItem(offer = offer, onClick = { viewModel.showNotification("Opening ${offer.title}...") })
        }
    }
}

data class EarnOffer(
    val title: String,
    val description: String,
    val rewardText: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun EarnOfferItem(offer: EarnOffer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = offer.color.copy(alpha = 0.2f))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Realistic 3D Icon Capsule
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                offer.color.copy(alpha = 0.25f),
                                offer.color.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(1.dp, offer.color.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = offer.icon,
                    contentDescription = null,
                    tint = offer.color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite
                )
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(offer.color.copy(alpha = 0.12f))
                        .border(0.5.dp, offer.color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = offer.rewardText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = offer.color
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

