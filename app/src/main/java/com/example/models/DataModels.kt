package com.example.models

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "Rewards Member",
    val email: String = "",
    val avatarUri: String? = null,
    val pointsBalance: Long = 500L,
    val vipTier: String = "Free Explorer",
    val totalWithdrawnUsd: Double = 0.0,
    val partnerClicksCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountUsd: Double = 0.0,
    val pointsDeducted: Long = 0L,
    val method: String = "",
    val category: String = "Cash",
    val destination: String = "",
    val status: String = "Pending Review",
    val referenceCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PartnerActivityRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platformName: String = "",
    val platformUrl: String = "",
    val category: String = "Surveys",
    val accountEmail: String = "",
    val pointsAwarded: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConciergeChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderRole: String = "assistant",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class PartnerEarningPlatform(
    val id: String,
    val name: String,
    val domain: String,
    val url: String,
    val category: String,
    val description: String,
    val rewardEstimate: String,
    val accentColor: Color,
    val icon: ImageVector
)

data class GiftCardOption(
    val id: String,
    val methodName: String,
    val subtitle: String,
    val minPoints: Long,
    val usdValue: Double,
    val accentColor: Color,
    val icon: ImageVector
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
