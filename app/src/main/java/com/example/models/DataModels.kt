package com.example.models

import androidx.annotation.DrawableRes

data class AICompanion(
    val id: String,
    val name: String,
    val title: String,
    val bio: String,
    val systemPrompt: String,
    @DrawableRes val avatarRes: Int,
    val rating: Double = 4.9,
    val status: String = "Online",
    val tags: List<String> = listOf("Friendly", "Creative", "Conversational"),
    val costPerMessage: Int = 10,
    val costPerCallMinute: Int = 50,
    val customImageCost: Int = 100
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val attachedUserImg: Int? = null, // attached reference image from user
    val voiceUrl: String? = null,
    val isLocked: Boolean = false,
    val unlockCost: Int = 0
)

data class CommunityIdea(
    val id: String,
    val authorName: String,
    val authorAvatarRes: Int,
    val ideaTitle: String,
    val ideaDescription: String,
    val tags: List<String>,
    val likesCount: Int = 12,
    val timestamp: String = "Just now",
    val isLiked: Boolean = false
)

data class UserProfile(
    val userId: String = "usr_99812",
    val username: String = "CyberExplorer",
    val avatarUri: String? = null,
    val pointsBalance: Int = 500, // Includes initial 500 points bonus
    val isVipMember: Boolean = false,
    val vipTier: String = "Free Explorer",
    val totalEarningsFromShares: Int = 0,
    val bonusVideosWatched: Int = 0,
    val customAiCharactersCreated: Int = 0,
    val activeVouchers: Int = 1
)

data class AnalyticsData(
    val totalChatSessions: Int = 14,
    val totalCallMinutes: Int = 38,
    val pointsSpent: Int = 240,
    val pointsEarned: Int = 500,
    val customAvatarsCreated: Int = 2,
    val engagementScore: Int = 88,
    val isGoogleAnalyticsLinked: Boolean = true
)

data class InvestmentAccount(
    val accountId: String = "INV-BANK-1002",
    val balanceUsd: Double = 10.00,
    val interestRate: Double = 5.0, // 5%
    val totalInterestEarned: Double = 0.0,
    val status: String = "Active"
)

data class VpnConnectionInfo(
    val serverName: String,
    val ipAddress: String,
    val isFree: Boolean = true,
    val pingMs: Int,
    val protocol: String = "OpenVPN",
    val providerUrl: String = "www.freesite.net"
)

data class ForexChatMessage(
    val id: String,
    val username: String,
    val text: String,
    val isUser: Boolean,
    val pair: String? = null,
    val timestamp: String = "Just now"
)


data class CustomAigirlRequest(
    val name: String,
    val personality: String,
    val style: String,
    val themeColor: String
)

data class NewsItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val summary: String,
    val fullContent: String
)

data class DigitalArtItem(

    val id: String,
    val title: String,
    val creatorName: String,
    @DrawableRes val imageRes: Int,
    val priceBtc: Double,
    val pricePoints: Int,
    val ownerName: String,
    val isForSale: Boolean = true
)

data class VideoStream(
    val id: String,
    val title: String,
    val streamerName: String,
    @DrawableRes val thumbnailRes: Int,
    val viewsCount: Int,
    var likesCount: Int,
    val isLive: Boolean = true,
    var isLiked: Boolean = false
)

data class ContestVoucher(
    val id: String,
    val code: String,
    val title: String,
    val rewardPoints: Int,
    val usdValue: Double,
    val winnerUser: String,
    var isClaimed: Boolean = false
)

data class AdSenseState(
    val totalEarningsUsd: Double = 1.32,
    val adsViewedCount: Int = 12,
    val adsInCurrentWindow: Int = 0, // Max 3 ads per 6 min window
    val windowTimeRemainingSec: Int = 360
)

data class MiningTelemetry(
    val hashRateHz: String = "110 TH/s (110,000,000,000,000 Hz)",
    val antminerStatus: String = "S19 Pro Online (62°C / 3250W)",
    val activeWorkers: Int = 4,
    val btcBalance: Double = 0.00000001, // 0.00000001 BTC balance
    val satoshiEarnRate: Long = 60000, // 60,000 Satoshi every 30s
    val isMiningActive: Boolean = false,
    val claimsTodayCount: Int = 0,
    val maxClaimsPerDay: Int = 3, // limit 3 times per day
    val cryptoTabDbStatus: String = "Linked to CryptoTab Global Database (Node #8812)",
    val linkedWalletAddress: String = "3FZbgi29cpjq2Gjm32vL92kP3G3z92kL11",
    val linkedFarmId: String = "CT-FARM-990218",
    val isWalletLinked: Boolean = true,
    val totalMinedBtc: Double = 0.002841,
    val affiliateEarningsBtc: Double = 0.000450
)

data class PurpleReynEarningsDashboard(
    val totalEarningsUsd: Double = 0.00,
    val withdrawMinimumUsd: Double = 10.00,
    val totalDepositedUsd: Double = 0.00,
    val vipTicketsCount: Int = 0,
    val lastDepositMethod: String = "Card"
)

data class MLTradingSignal(
    val id: String,
    val pair: String,
    val signalType: String, // "STRONG BUY", "BUY", "SELL", "STRONG SELL"
    val confidenceScorePct: Double,
    val algorithmName: String, // "Deep Q-Learning Net", "LSTM Momentum Predictor", "Sentiment NLP Transformer"
    val expectedReturnPct: String,
    val rsiIndicator: String,
    val macdHistogram: String,
    val timeframe: String = "15M",
    val entryPrice: Double,
    val targetPrice: Double,
    val stopLossPrice: Double
)

data class MLBotSettings(
    val isAutoTradingActive: Boolean = true,
    val selectedStrategy: String = "Deep Reinforcement Neural Scalper",
    val maxRiskPerTradePct: Double = 2.0,
    val totalTradesExecuted: Int = 142,
    val winRatePct: Double = 89.2,
    val netPnlUsd: Double = 428.50,
    val epochTrainingLoss: Double = 0.0014,
    val modelAccuracyPct: Double = 93.8
)

data class ForexBrokerageAccount(
    val accountNumber: String = "FX-BROKER-889012",
    val brokerageName: String = "PurpleReyn Global Forex Brokerage",
    val balanceUsd: Double = 1250.00,
    val equityUsd: Double = 1384.20,
    val usedMarginUsd: Double = 140.00,
    val freeMarginUsd: Double = 1244.20,
    val marginLevelPct: Double = 988.7,
    val leverageTier: String = "1:200",
    val isVerifiedAccount: Boolean = true
)

data class ForexPosition(
    val id: String,
    val pair: String,
    val positionType: String, // "BUY / LONG", "SELL / SHORT"
    val lots: Double,
    val openPrice: Double,
    val currentPrice: Double,
    val pnlUsd: Double,
    val slPrice: Double,
    val tpPrice: Double,
    val openedAt: String
)

data class CryptoAsset(
    val symbol: String,
    val name: String,
    val amountHeld: Double,
    val currentPriceUsd: Double,
    val priceChange24hPct: Double,
    val iconRes: Int? = null // For custom icons later if needed
)

data class CryptoPortfolio(
    val totalValueUsd: Double = 0.0,
    val totalProfitLossUsd: Double = 0.0,
    val profitLossPct: Double = 0.0,
    val lastUpdate: String = "Live"
)

data class CryptoTransaction(
    val id: String,
    val type: String, // "BUY", "SELL", "RECEIVE", "SEND"
    val assetSymbol: String,
    val amount: Double,
    val priceAtTimeUsd: Double,
    val totalUsd: Double,
    val timestamp: String,
    val status: String = "Completed"
)

data class WithdrawalRecord(
    val id: String,
    val amountUsd: Double,
    val pointsDeducted: Int,
    val method: String, // "PayPal", "BTC"
    val destination: String,
    val timestamp: String,
    val status: String = "Processing", // "Processing", "Completed", "On-Chain Confirmed"
    val txHash: String = ""
)




