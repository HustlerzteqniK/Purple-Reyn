package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.UiState
import com.example.models.UserAccount
import com.example.models.WithdrawalRecord
import com.example.ui.theme.BitcoinOrange
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldGlowBrush
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PayPalBlue
import com.example.ui.theme.PayPalButtonBrush
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VividCyan
import com.example.viewmodel.RewardsViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class WithdrawalPaymentMethod(
    val title: String,
    val category: String,
    val icon: ImageVector,
    val brandColor: Color,
    val destinationLabel: String,
    val destinationPlaceholder: String,
    val networkTag: String
) {
    PAYPAL(
        title = "PayPal",
        category = "Cash",
        icon = Icons.Default.MonetizationOn,
        brandColor = Color(0xFF0070BA),
        destinationLabel = "PayPal Email Address",
        destinationPlaceholder = "e.g. yourname@example.com",
        networkTag = "Cash Payout ($10 Min)"
    ),
    BITCOIN(
        title = "Bitcoin (BTC)",
        category = "Crypto",
        icon = Icons.Default.CurrencyBitcoin,
        brandColor = BitcoinOrange,
        destinationLabel = "BTC Wallet Address",
        destinationPlaceholder = "e.g. bc1q... or 1... or 3...",
        networkTag = "On-Chain ($10 Min)"
    )
}

@Composable
fun SecureWithdrawalComponent(
    viewModel: RewardsViewModel,
    userAccount: UserAccount,
    modifier: Modifier = Modifier
) {
    var selectedMethod by remember { mutableStateOf(WithdrawalPaymentMethod.PAYPAL) }
    var amountInput by remember { mutableStateOf("10.00") }
    var destinationInput by remember(userAccount.email) {
        mutableStateOf(userAccount.email)
    }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val withdrawalsState by viewModel.withdrawalsState.collectAsStateWithLifecycle()

    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val pointsNeeded = (parsedAmount * 1000.0).roundToLong()
    val minThreshold = 10.00
    val isThresholdMet = parsedAmount >= minThreshold
    val hasEnoughPoints = parsedAmount > 0 && pointsNeeded <= userAccount.pointsBalance
    val trimmedDest = destinationInput.trim()
    val isDestinationValid = when (selectedMethod) {
        WithdrawalPaymentMethod.PAYPAL -> trimmedDest.contains("@") && trimmedDest.contains(".") && trimmedDest.length >= 5
        WithdrawalPaymentMethod.BITCOIN -> trimmedDest.length in 26..90 &&
            (trimmedDest.startsWith("1") || trimmedDest.startsWith("3") || trimmedDest.startsWith("bc1", ignoreCase = true))
    }
    val canSubmit = isThresholdMet && hasEnoughPoints && isDestinationValid

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RealisticGlassCard(
            borderBrush = Brush.verticalGradient(
                listOf(
                    if (isThresholdMet) EmeraldCash.copy(alpha = 0.6f) else GoldMetallic.copy(alpha = 0.5f),
                    ElectricAmethyst.copy(alpha = 0.35f),
                    ObsidianBorder
                )
            ),
            backgroundBrush = Brush.verticalGradient(
                listOf(
                    Color(0xFF131929),
                    Color(0xFF0D121F),
                    Color(0xFF080B14)
                )
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        EmeraldCash.copy(alpha = 0.25f),
                                        Color(0xFF064E3B)
                                    )
                                )
                            )
                            .border(1.dp, EmeraldCash.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Secure Withdrawal Shield",
                            tint = EmeraldCash,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Cash & Crypto Withdrawal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Cloud-verified payout request • $10.00 minimum",
                            fontSize = 10.5.sp,
                            color = TextMuted
                        )
                    }
                }

                RealisticStatusBadge(
                    text = "MIN $10.00",
                    color = if (isThresholdMet) EmeraldCash else GoldMetallic
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "1. SELECT PAYOUT METHOD",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextMuted,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WithdrawalPaymentMethod.entries.forEach { method ->
                    val isSelected = selectedMethod == method
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(
                                if (isSelected) 8.dp else 2.dp,
                                RoundedCornerShape(14.dp),
                                spotColor = method.brandColor.copy(alpha = 0.5f)
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                brush = if (isSelected) {
                                    Brush.linearGradient(
                                        listOf(method.brandColor, method.brandColor.copy(alpha = 0.6f))
                                    )
                                } else {
                                    Brush.linearGradient(listOf(ObsidianBorder, ObsidianBorder))
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedMethod = method
                                destinationInput = if (method == WithdrawalPaymentMethod.PAYPAL) {
                                    userAccount.email
                                } else {
                                    ""
                                }
                            }
                            .testTag("method_tab_${method.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                Color(0xFF1E283E)
                            } else {
                                ObsidianElevated.copy(alpha = 0.4f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) method.brandColor.copy(alpha = 0.25f)
                                        else Color(0xFF1B2232)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) method.brandColor else ObsidianBorder,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = method.icon,
                                    contentDescription = method.title,
                                    tint = if (isSelected) method.brandColor else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = method.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) TextWhite else TextMuted
                            )
                            Text(
                                text = method.networkTag,
                                fontSize = 9.sp,
                                color = if (isSelected) method.brandColor else Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. WITHDRAWAL AMOUNT (USD)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Req: ${String.format("%,d", pointsNeeded)} PTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasEnoughPoints) GoldMetallic else Color(0xFFEF4444)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amountInput,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountInput = filtered
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_withdrawal_amount"),
                leadingIcon = {
                    Text(
                        text = "$",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = GoldMetallic,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                trailingIcon = {
                    Text(
                        text = "USD",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = ObsidianElevated,
                    unfocusedContainerColor = ObsidianElevated,
                    focusedBorderColor = if (isThresholdMet && hasEnoughPoints) EmeraldCash else ElectricAmethyst,
                    unfocusedBorderColor = if (!isThresholdMet) Color(0xFFF59E0B).copy(alpha = 0.5f) else ObsidianBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10.00, 25.00, 50.00, 100.00).forEach { preset ->
                    val isChipSelected = parsedAmount == preset
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { amountInput = String.format(Locale.US, "%.2f", preset) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isChipSelected) ElectricAmethyst.copy(alpha = 0.3f) else ObsidianElevated,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isChipSelected) ElectricAmethyst else ObsidianBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$${preset.toInt()}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isChipSelected) TextWhite else TextMuted
                            )
                        }
                    }
                }

                val maxUsd = userAccount.pointsBalance / 1000.0
                Surface(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            amountInput = String.format(Locale.US, "%.2f", maxUsd.coerceAtLeast(10.00))
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = GoldMetallic.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "MAX ($${String.format(Locale.US, "%.1f", maxUsd)})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldMetallic
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "3. DESTINATION (${selectedMethod.destinationLabel.uppercase()})",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextMuted,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = destinationInput,
                onValueChange = { destinationInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_destination_address"),
                placeholder = {
                    Text(
                        text = selectedMethod.destinationPlaceholder,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                },
                trailingIcon = {
                    if (isDestinationValid) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Valid Destination",
                            tint = EmeraldCash,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (selectedMethod == WithdrawalPaymentMethod.PAYPAL) KeyboardType.Email else KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = ObsidianElevated,
                    unfocusedContainerColor = ObsidianElevated,
                    focusedBorderColor = if (isDestinationValid) EmeraldCash else ElectricAmethyst,
                    unfocusedBorderColor = ObsidianBorder
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!isThresholdMet) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2D1600),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Threshold Warning",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Minimum Threshold: $10.00 USD (10,000 PTS)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFFFE082)
                            )
                            Text(
                                text = "Current input is $${String.format(Locale.US, "%.2f", parsedAmount)}. Enter at least $10.00 to continue.",
                                fontSize = 11.sp,
                                color = Color(0xFFFFD54F).copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            } else if (!hasEnoughPoints) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF330C0C),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Insufficient Points",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Insufficient Points Balance",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFFCA5A5)
                            )
                            Text(
                                text = "You have ${String.format("%,d", userAccount.pointsBalance)} PTS (≈ $${String.format(Locale.US, "%.2f", userAccount.pointsBalance / 1000.0)} USD). Need ${String.format("%,d", pointsNeeded)} PTS.",
                                fontSize = 11.sp,
                                color = Color(0xFFF87171)
                            )
                        }
                    }
                }
            } else if (!isDestinationValid) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(1.dp, VividCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Destination Required",
                            tint = VividCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (selectedMethod == WithdrawalPaymentMethod.PAYPAL)
                                "Enter a valid PayPal email address."
                            else
                                "Enter a valid Bitcoin wallet address (starts with 1, 3, or bc1).",
                            fontSize = 11.5.sp,
                            color = TextWhite
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF062E1D),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Threshold Met",
                            tint = EmeraldCash,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "$10.00 Minimum Threshold Validated",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFA7F3D0)
                            )
                            Text(
                                text = "Ready to submit ${selectedMethod.title} request to Cloud Firestore.",
                                fontSize = 11.sp,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            RealisticMetallicButton(
                text = if (canSubmit)
                    "Submit Withdrawal ($${String.format(Locale.US, "%.2f", parsedAmount)})"
                else
                    "Meet $10.00 Threshold & Balance",
                icon = Icons.Default.Lock,
                brush = if (canSubmit) {
                    if (selectedMethod == WithdrawalPaymentMethod.PAYPAL) PayPalButtonBrush else EmeraldGlowBrush
                } else {
                    Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
                },
                contentColor = if (canSubmit) Color.White else Color(0xFF94A3B8),
                enabled = canSubmit,
                onClick = {
                    if (canSubmit) {
                        showConfirmDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_submit_withdrawal")
            )
        }

        // Cloud-synced Withdrawal History Card
        RealisticGlassCard {
            RealisticSectionHeader(
                title = "Withdrawal Ledger & Receipts",
                icon = Icons.Default.History,
                accentColor = VividCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (val state = withdrawalsState) {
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
                            text = "No withdrawal requests submitted yet. Once you reach 1,000 PTS (Gift Cards) or 10,000 PTS (PayPal/BTC), your receipts will appear here.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    } else {
                        state.data.take(8).forEach { record ->
                            WithdrawalRecordRow(record = record)
                            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Confirm",
                        tint = EmeraldCash,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm Withdrawal Request",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Review your withdrawal details before submitting:",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ConfirmationRow("Method", selectedMethod.title, TextWhite)
                            ConfirmationRow("Amount", "$${String.format(Locale.US, "%.2f", parsedAmount)} USD", EmeraldCash)
                            ConfirmationRow("Points Deducted", "${String.format("%,d", pointsNeeded)} PTS", GoldMetallic)
                            ConfirmationRow("Destination", trimmedDest, VividCyan)
                            ConfirmationRow("Initial Status", "Pending Review", GoldMetallic)
                        }
                    }
                }
            },
            containerColor = ObsidianCard,
            confirmButton = {
                RealisticMetallicButton(
                    text = "Confirm & Submit",
                    brush = EmeraldGlowBrush,
                    contentColor = Color.White,
                    onClick = {
                        showConfirmDialog = false
                        viewModel.submitWithdrawal(
                            amountUsd = parsedAmount,
                            method = selectedMethod.title,
                            category = selectedMethod.category,
                            destination = trimmedDest
                        )
                    },
                    modifier = Modifier.testTag("btn_confirm_dispatch")
                )
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun WithdrawalRecordRow(record: WithdrawalRecord) {
    val dateText = remember(record.createdAt) {
        record.createdAt?.toDate()?.let {
            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(it)
        } ?: "Just now"
    }
    val isBtc = record.method.contains("BTC", ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isBtc) BitcoinOrange.copy(alpha = 0.2f)
                        else PayPalBlue.copy(alpha = 0.2f)
                    )
                    .border(
                        1.dp,
                        if (isBtc) BitcoinOrange.copy(alpha = 0.4f)
                        else PayPalBlue.copy(alpha = 0.4f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isBtc) Icons.Default.CurrencyBitcoin else Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = if (isBtc) BitcoinOrange else PayPalBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "$${String.format(Locale.US, "%.2f", record.amountUsd)} • ${record.method}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextWhite
                )
                Text(
                    text = "$dateText • ${record.referenceCode} • ${record.destination.take(22)}",
                    fontSize = 10.5.sp,
                    color = TextMuted
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            RealisticStatusBadge(
                text = record.status.uppercase(),
                color = if (record.status == "Completed") EmeraldCash else GoldMetallic
            )
            Text(
                text = "-${String.format("%,d", record.pointsDeducted)} PTS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = GoldMetallic
            )
        }
    }
}

@Composable
private fun ConfirmationRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.5.sp, color = TextMuted)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
