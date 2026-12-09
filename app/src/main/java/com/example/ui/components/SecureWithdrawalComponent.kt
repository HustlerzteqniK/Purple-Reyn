package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.models.UserProfile
import com.example.models.WithdrawalRecord
import com.example.ui.theme.*
import com.example.viewmodel.CompanionViewModel

enum class WithdrawalPaymentMethod(
    val title: String,
    val icon: ImageVector,
    val brandColor: Color,
    val destinationLabel: String,
    val destinationPlaceholder: String,
    val networkTag: String
) {
    PAYPAL(
        title = "PayPal",
        icon = Icons.Default.MonetizationOn,
        brandColor = Color(0xFF0070BA),
        destinationLabel = "PayPal Email Address",
        destinationPlaceholder = "e.g. user@paypal.com",
        networkTag = "Instant Fiat Settlement"
    ),
    BITCOIN(
        title = "Bitcoin (BTC)",
        icon = Icons.Default.CurrencyBitcoin,
        brandColor = BitcoinOrange,
        destinationLabel = "BTC Wallet Address",
        destinationPlaceholder = "e.g. bc1q... or 3...",
        networkTag = "On-Chain SegWit / Taproot"
    )
}

@Composable
fun SecureWithdrawalComponent(
    viewModel: CompanionViewModel,
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    var selectedMethod by remember { mutableStateOf(WithdrawalPaymentMethod.PAYPAL) }
    var amountInput by remember { mutableStateOf("10.00") }
    var destinationInput by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val withdrawalHistory by viewModel.withdrawalHistory.collectAsState()

    // Numeric parsing and validation
    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val pointsNeeded = (parsedAmount * 1000).toInt()
    val minThreshold = 10.00
    val isThresholdMet = parsedAmount >= minThreshold
    val hasEnoughPoints = parsedAmount > 0 && pointsNeeded <= userProfile.pointsBalance
    val isDestinationValid = when (selectedMethod) {
        WithdrawalPaymentMethod.PAYPAL -> destinationInput.contains("@") && destinationInput.contains(".")
        WithdrawalPaymentMethod.BITCOIN -> destinationInput.length >= 14 && (destinationInput.startsWith("1") || destinationInput.startsWith("3") || destinationInput.startsWith("bc1") || destinationInput.startsWith("0x"))
    }
    val canSubmit = isThresholdMet && hasEnoughPoints && isDestinationValid

    // Bitcoin satoshi estimate
    val estimatedSatoshi = (parsedAmount / 65000.0 * 100000000).toLong()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Secure Card Container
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
            // Header: Security Badge & Title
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
                            contentDescription = "Secure Security Shield",
                            tint = EmeraldCash,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Secure Funds Withdrawal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "256-Bit SSL Encrypted • Anti-Fraud Protected",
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

            // Step 1: Payment Method Selector (PayPal vs BTC)
            Text(
                text = "1. SELECT PAYMENT METHOD",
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
                WithdrawalPaymentMethod.values().forEach { method ->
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
                                // Pre-fill sample destination if blank to assist user
                                if (destinationInput.isBlank()) {
                                    destinationInput = if (method == WithdrawalPaymentMethod.PAYPAL) {
                                        "user@purplereyn.io"
                                    } else {
                                        viewModel.btcWalletAddress
                                    }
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

            // Step 2: Withdrawal Amount Input & Quick Chips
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
                    // allow only digits and single decimal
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

            // Quick Amount Selector Chips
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
                            .clickable { amountInput = String.format("%.2f", preset) },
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

                // Max Balance Chip
                val maxUsd = userProfile.pointsBalance / 1000.0
                Surface(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            amountInput = String.format("%.2f", maxUsd.coerceAtLeast(10.00))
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
                            text = "MAX ($${String.format("%.1f", maxUsd)})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldMetallic
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Step 3: Destination Address / Email Input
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
                    if (selectedMethod == WithdrawalPaymentMethod.BITCOIN) {
                        TextButton(
                            onClick = { destinationInput = viewModel.btcWalletAddress },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Auto-Fill", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        if (isDestinationValid) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Valid Destination",
                                tint = EmeraldCash,
                                modifier = Modifier.size(18.dp)
                            )
                        }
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

            if (selectedMethod == WithdrawalPaymentMethod.BITCOIN && parsedAmount >= minThreshold) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⚡ Est. Satoshi Payout: ≈ ${String.format("%,d", estimatedSatoshi)} Satoshi (@ $65,000/BTC)",
                    fontSize = 11.sp,
                    color = BitcoinOrange,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Validation & Threshold Alert Banners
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
                                text = "Current input is $${String.format("%.2f", parsedAmount)}. Add $${String.format("%.2f", (minThreshold - parsedAmount).coerceAtLeast(0.0))} more to submit.",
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
                                text = "You have ${String.format("%,d", userProfile.pointsBalance)} PTS (≈ $${String.format("%.2f", userProfile.pointsBalance / 1000.0)} USD). Need ${String.format("%,d", pointsNeeded)} PTS.",
                                fontSize = 11.sp,
                                color = Color(0xFFF87171)
                            )
                        }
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
                                text = "Eligible for 0% fee instant dispatch to ${selectedMethod.title}.",
                                fontSize = 11.sp,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action: Submit Button
            RealisticMetallicButton(
                text = if (canSubmit) "Authorize & Submit Withdrawal ($${String.format("%.2f", parsedAmount)})" else "Meet $10.00 Threshold to Submit",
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

        // Recent Secure Withdrawal Activity List
        if (withdrawalHistory.isNotEmpty()) {
            RealisticGlassCard {
                RealisticSectionHeader(
                    title = "Withdrawal Records & Tx Receipts",
                    icon = Icons.Default.History,
                    accentColor = VividCyan
                )

                Spacer(modifier = Modifier.height(10.dp))

                withdrawalHistory.take(5).forEach { record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (record.method.contains("BTC", ignoreCase = true)) BitcoinOrange.copy(alpha = 0.2f)
                                        else PayPalBlue.copy(alpha = 0.2f)
                                    )
                                    .border(
                                        1.dp,
                                        if (record.method.contains("BTC", ignoreCase = true)) BitcoinOrange.copy(alpha = 0.4f)
                                        else PayPalBlue.copy(alpha = 0.4f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (record.method.contains("BTC", ignoreCase = true)) Icons.Default.CurrencyBitcoin else Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = if (record.method.contains("BTC", ignoreCase = true)) BitcoinOrange else PayPalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "$${String.format("%.2f", record.amountUsd)} USD (${record.method})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextWhite
                                )
                                Text(
                                    text = "${record.timestamp} • ${record.destination.take(18)}...",
                                    fontSize = 10.5.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            RealisticStatusBadge(
                                text = record.status.uppercase(),
                                color = when (record.status) {
                                    "Completed", "On-Chain Confirmed" -> EmeraldCash
                                    else -> GoldMetallic
                                }
                            )
                            Text(
                                text = "-${String.format("%,d", record.pointsDeducted)} PTS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldMetallic
                            )
                        }
                    }
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                }
            }
        }
    }

    // Two-Step Security Confirmation Dialog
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
                        text = "Authorize Withdrawal",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Please review your withdrawal details before 256-bit encryption dispatch:",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ConfirmationRow("Payment Gateway", selectedMethod.title, TextWhite)
                            ConfirmationRow("Gross Amount", "$${String.format("%.2f", parsedAmount)} USD", TextWhite)
                            ConfirmationRow("Points Deducted", "${String.format("%,d", pointsNeeded)} PTS", GoldMetallic)
                            ConfirmationRow("Processing Fee", "$0.00 (VIP Free)", EmeraldCash)
                            ConfirmationRow("Net Payout", "$${String.format("%.2f", parsedAmount)} USD", EmeraldCash)
                            ConfirmationRow("Destination", destinationInput, VividCyan)
                        }
                    }

                    Text(
                        text = "🔒 Transactions are protected by AML verification and automated payout queues.",
                        fontSize = 10.5.sp,
                        color = TextMuted
                    )
                }
            },
            containerColor = ObsidianCard,
            confirmButton = {
                RealisticMetallicButton(
                    text = "Confirm & Dispatch",
                    brush = EmeraldGlowBrush,
                    contentColor = Color.White,
                    onClick = {
                        showConfirmDialog = false
                        viewModel.submitSecureWithdrawal(
                            amountUsd = parsedAmount,
                            method = selectedMethod.title,
                            destinationAddress = destinationInput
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
