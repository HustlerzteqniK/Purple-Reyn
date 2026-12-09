package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.models.PartnerEarningPlatform
import com.example.models.UiState
import com.example.models.UserAccount
import com.example.ui.components.RealisticGlassCard
import com.example.ui.components.RealisticMetallicButton
import com.example.ui.components.RealisticSectionHeader
import com.example.ui.components.RealisticStatusBadge
import com.example.ui.theme.AmethystGlowBrush
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VividCyan
import com.example.viewmodel.RewardsViewModel

@Composable
fun EarnScreen(
    viewModel: RewardsViewModel,
    userAccount: UserAccount,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activitiesState by viewModel.partnerActivitiesState.collectAsStateWithLifecycle()

    var partnerEmail by remember(userAccount.email) {
        mutableStateOf(userAccount.email.ifBlank { "evilletek@gmail.com" })
    }

    val openExternalBrowser: (String) -> Unit = { url ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            viewModel.showNotification("Unable to open browser for $url")
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Rewards Banner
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
                        contentDescription = "RewardsHub Partner Platforms Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianDark.copy(alpha = 0.90f),
                                        ObsidianDark.copy(alpha = 0.45f),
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
                        RealisticStatusBadge(text = "VERIFIED PARTNER NETWORK", color = EmeraldCash)

                        Column {
                            Text(
                                text = "Earn with Trusted Partners",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = TextWhite,
                                fontSize = 19.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Launch official survey, microtask & affiliate portals in your browser",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Unified Partner Account & Random Survey Discovery Card
        item {
            RealisticGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.horizontalGradient(
                    listOf(VividCyan.copy(alpha = 0.6f), ElectricAmethyst.copy(alpha = 0.4f))
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AmethystGlowBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AlternateEmail,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Unified Partner Session",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Track browser launches across partner portals (+25 PTS check-in)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = partnerEmail,
                    onValueChange = { partnerEmail = it },
                    label = { Text("Partner Account Email", color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_partner_email"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = ObsidianElevated,
                        unfocusedContainerColor = ObsidianElevated,
                        focusedBorderColor = VividCyan,
                        unfocusedBorderColor = ObsidianBorder
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                RealisticMetallicButton(
                    text = "Launch Random Web Survey Partner",
                    icon = Icons.Default.Public,
                    brush = AmethystGlowBrush,
                    contentColor = Color.White,
                    onClick = {
                        viewModel.launchRandomWebSurvey(
                            accountEmail = partnerEmail,
                            onOpenUrl = openExternalBrowser
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_random_web_survey")
                )
            }
        }

        // Verified Partner Platforms
        item {
            RealisticSectionHeader(
                title = "Partner Earning Portals",
                icon = Icons.Default.Language,
                accentColor = VividCyan
            )
        }

        items(viewModel.partnerPlatforms, key = { it.id }) { platform ->
            PartnerPlatformCard(
                platform = platform,
                onClick = {
                    viewModel.launchPartnerPlatform(
                        platform = platform,
                        accountEmail = partnerEmail,
                        onOpenUrl = openExternalBrowser
                    )
                }
            )
        }

        // Cloud Synced Partner Session Log
        item {
            RealisticGlassCard {
                RealisticSectionHeader(
                    title = "Recent Partner Sessions",
                    icon = Icons.Default.History,
                    accentColor = GoldMetallic
                )
                Spacer(modifier = Modifier.height(8.dp))
                when (val state = activitiesState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VividCyan)
                        }
                    }

                    is UiState.Error -> {
                        Text(
                            text = state.message,
                            color = Color(0xFFFCA5A5),
                            fontSize = 12.sp
                        )
                    }

                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            Text(
                                text = "No partner launches logged yet. Tap any partner above to open its official site and record a session.",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        } else {
                            state.data.take(6).forEach { activity ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${activity.platformName} (${activity.category})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextWhite
                                        )
                                        Text(
                                            text = activity.accountEmail,
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    RealisticStatusBadge(
                                        text = "+${activity.pointsAwarded} PTS",
                                        color = EmeraldCash
                                    )
                                }
                                HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerPlatformCard(
    platform: PartnerEarningPlatform,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = platform.accentColor.copy(alpha = 0.25f))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("partner_card_${platform.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                platform.accentColor.copy(alpha = 0.25f),
                                platform.accentColor.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(1.dp, platform.accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = platform.icon,
                    contentDescription = platform.name,
                    tint = platform.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = platform.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Opens external website",
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = platform.domain,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = platform.accentColor
                )
                Text(
                    text = platform.description,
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
                        .background(platform.accentColor.copy(alpha = 0.12f))
                        .border(0.5.dp, platform.accentColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = platform.rewardEstimate,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = platform.accentColor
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
