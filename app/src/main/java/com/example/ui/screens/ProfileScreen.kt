package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.firebase.signOut
import com.example.models.UserAccount
import com.example.ui.components.RealisticGlassCard
import com.example.ui.components.RealisticMetallicButton
import com.example.ui.components.RealisticSectionHeader
import com.example.ui.components.RealisticStatusBadge
import com.example.ui.theme.AmethystGlowBrush
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldGlowBrush
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TitaniumCardBrush
import com.example.ui.theme.VividCyan
import com.example.viewmodel.RewardsViewModel
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: RewardsViewModel,
    userAccount: UserAccount,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var editedUsername by remember(userAccount.username) { mutableStateOf(userAccount.username) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfile(
                username = userAccount.username,
                avatarUri = uri.toString()
            )
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = {
                Text("Update Display Name", fontWeight = FontWeight.Bold, color = TextWhite)
            },
            text = {
                OutlinedTextField(
                    value = editedUsername,
                    onValueChange = { if (it.length <= 60) editedUsername = it },
                    singleLine = true,
                    label = { Text("Display Name", color = TextMuted) },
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
            },
            containerColor = ObsidianCard,
            confirmButton = {
                RealisticMetallicButton(
                    text = "Save",
                    brush = EmeraldGlowBrush,
                    contentColor = Color.White,
                    enabled = editedUsername.trim().isNotEmpty(),
                    onClick = {
                        showEditNameDialog = false
                        viewModel.updateProfile(
                            username = editedUsername.trim(),
                            avatarUri = userAccount.avatarUri
                        )
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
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
        // Profile Avatar & Identity Card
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
                            if (!userAccount.avatarUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = userAccount.avatarUri,
                                    contentDescription = "User Profile Avatar",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile Avatar",
                                    tint = TextWhite,
                                    modifier = Modifier.size(56.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AmethystGlowBrush)
                                .border(1.5.dp, ObsidianDark, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Pick Profile Photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = userAccount.username,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = TextWhite,
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Google Verified Member",
                            tint = VividCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        IconButton(
                            onClick = {
                                editedUsername = userAccount.username
                                showEditNameDialog = true
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Name",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (userAccount.email.isNotBlank()) {
                        Text(
                            text = userAccount.email,
                            fontSize = 12.sp,
                            color = VividCyan,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Text(
                        text = "UID: ${userAccount.userId.take(12).uppercase()}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    RealisticStatusBadge(
                        text = "${userAccount.vipTier.uppercase()} MEMBER",
                        color = GoldMetallic
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    RealisticMetallicButton(
                        text = "Change Profile Photo",
                        icon = Icons.Default.CameraAlt,
                        brush = TitaniumCardBrush,
                        contentColor = TextWhite,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_set_profile_image")
                    )
                }
            }
        }

        // Cloud Synced Membership & Wallet Stats
        item {
            RealisticGlassCard {
                RealisticSectionHeader(
                    title = "Cloud Wallet Analytics",
                    icon = Icons.Default.Stars,
                    accentColor = GoldMetallic
                )

                Spacer(modifier = Modifier.height(10.dp))

                ProfileDetailRowRealistic("Tier Standing", userAccount.vipTier, GoldMetallic)
                ProfileDetailRowRealistic("Points Balance", "${userAccount.pointsBalance} PTS", TextWhite)
                ProfileDetailRowRealistic(
                    "Estimated Value",
                    "≈ $${String.format(Locale.US, "%.2f", userAccount.pointsBalance / 1000.0)} USD",
                    EmeraldCash
                )
                ProfileDetailRowRealistic(
                    "Total Withdrawn",
                    "$${String.format(Locale.US, "%.2f", userAccount.totalWithdrawnUsd)} USD",
                    VividCyan
                )
                ProfileDetailRowRealistic(
                    "Partner Sessions",
                    "${userAccount.partnerClicksCount} Launches",
                    ElectricAmethyst
                )
            }
        }

        // Account Security & Sign Out
        item {
            RealisticGlassCard {
                Text(
                    text = "Account Security",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your account, points balance, partner history, and withdrawal receipts are protected by Google Sign-In and per-user Cloud Firestore security rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFF87171)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_sign_out")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Sign Out",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out of Google Account", fontWeight = FontWeight.Bold)
                }
            }
        }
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
