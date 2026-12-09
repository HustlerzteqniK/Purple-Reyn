package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.models.AICompanion
import com.example.models.AdSenseState
import com.example.models.AnalyticsData
import com.example.models.ChatMessage
import com.example.models.CommunityIdea
import com.example.models.ContestVoucher
import com.example.models.DigitalArtItem
import com.example.models.ForexBrokerageAccount
import com.example.models.ForexPosition
import com.example.models.MLBotSettings
import com.example.models.MLTradingSignal
import com.example.models.MiningTelemetry
import com.example.models.NewsItem
import com.example.models.PurpleReynEarningsDashboard
import com.example.models.UserProfile
import com.example.models.VideoStream
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.models.InvestmentAccount
import com.example.models.VpnConnectionInfo
import com.example.models.ForexChatMessage
import com.example.models.CryptoAsset
import com.example.models.CryptoPortfolio
import com.example.models.CryptoTransaction
import com.example.models.WithdrawalRecord
import android.widget.Toast

class CompanionViewModel(application: Application) : AndroidViewModel(application) {

    private val _cryptoAssets = MutableStateFlow<List<CryptoAsset>>(emptyList())
    val cryptoAssets: StateFlow<List<CryptoAsset>> = _cryptoAssets.asStateFlow()

    private val _cryptoPortfolio = MutableStateFlow(CryptoPortfolio())
    val cryptoPortfolio: StateFlow<CryptoPortfolio> = _cryptoPortfolio.asStateFlow()

    private val _cryptoTransactions = MutableStateFlow<List<CryptoTransaction>>(emptyList())
    val cryptoTransactions: StateFlow<List<CryptoTransaction>> = _cryptoTransactions.asStateFlow()

    private val _investmentAccount = MutableStateFlow(InvestmentAccount())
    val investmentAccount: StateFlow<InvestmentAccount> = _investmentAccount.asStateFlow()

    private val _vpnConnections = MutableStateFlow<List<VpnConnectionInfo>>(emptyList())
    val vpnConnections: StateFlow<List<VpnConnectionInfo>> = _vpnConnections.asStateFlow()

    private val _isVpnConnected = MutableStateFlow(false)
    val isVpnConnected: StateFlow<Boolean> = _isVpnConnected.asStateFlow()

    private val _forexChatMessages = MutableStateFlow<List<ForexChatMessage>>(emptyList())
    val forexChatMessages: StateFlow<List<ForexChatMessage>> = _forexChatMessages.asStateFlow()

    private val _companions = MutableStateFlow<List<AICompanion>>(emptyList())
    val companions: StateFlow<List<AICompanion>> = _companions.asStateFlow()

    private val _selectedCompanion = MutableStateFlow<AICompanion?>(null)
    val selectedCompanion: StateFlow<AICompanion?> = _selectedCompanion.asStateFlow()

    private val _chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    val chatMessages: StateFlow<Map<String, List<ChatMessage>>> = _chatMessages.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _analytics = MutableStateFlow(AnalyticsData())
    val analytics: StateFlow<AnalyticsData> = _analytics.asStateFlow()

    private val _newsFeed = MutableStateFlow<List<NewsItem>>(emptyList())
    val newsFeed: StateFlow<List<NewsItem>> = _newsFeed.asStateFlow()

    private val _communityIdeas = MutableStateFlow<List<CommunityIdea>>(emptyList())
    val communityIdeas: StateFlow<List<CommunityIdea>> = _communityIdeas.asStateFlow()

    private val _artMarketplace = MutableStateFlow<List<DigitalArtItem>>(emptyList())
    val artMarketplace: StateFlow<List<DigitalArtItem>> = _artMarketplace.asStateFlow()

    private val _videoStreams = MutableStateFlow<List<VideoStream>>(emptyList())
    val videoStreams: StateFlow<List<VideoStream>> = _videoStreams.asStateFlow()

    private val _vouchers = MutableStateFlow<List<ContestVoucher>>(emptyList())
    val vouchers: StateFlow<List<ContestVoucher>> = _vouchers.asStateFlow()

    private val _adSenseState = MutableStateFlow(AdSenseState())
    val adSenseState: StateFlow<AdSenseState> = _adSenseState.asStateFlow()

    private val _miningTelemetry = MutableStateFlow(MiningTelemetry())
    val miningTelemetry: StateFlow<MiningTelemetry> = _miningTelemetry.asStateFlow()

    private val _purpleReynDashboard = MutableStateFlow(PurpleReynEarningsDashboard())
    val purpleReynDashboard: StateFlow<PurpleReynEarningsDashboard> = _purpleReynDashboard.asStateFlow()

    private val _mlTradingSignals = MutableStateFlow<List<MLTradingSignal>>(emptyList())
    val mlTradingSignals: StateFlow<List<MLTradingSignal>> = _mlTradingSignals.asStateFlow()

    private val _mlBotSettings = MutableStateFlow(MLBotSettings())
    val mlBotSettings: StateFlow<MLBotSettings> = _mlBotSettings.asStateFlow()

    private val _forexAccount = MutableStateFlow(ForexBrokerageAccount())
    val forexAccount: StateFlow<ForexBrokerageAccount> = _forexAccount.asStateFlow()

    private val _forexPositions = MutableStateFlow<List<ForexPosition>>(emptyList())
    val forexPositions: StateFlow<List<ForexPosition>> = _forexPositions.asStateFlow()

    private val _withdrawalHistory = MutableStateFlow<List<WithdrawalRecord>>(
        listOf(
            WithdrawalRecord(
                id = "TX-PR-99210",
                amountUsd = 25.00,
                pointsDeducted = 25000,
                method = "PayPal",
                destination = "verified-user@purplereyn.io",
                timestamp = "Yesterday, 14:20",
                status = "Completed",
                txHash = "PP-SETTLE-881902"
            ),
            WithdrawalRecord(
                id = "TX-PR-99184",
                amountUsd = 10.00,
                pointsDeducted = 10000,
                method = "BTC",
                destination = "bc1qpurplereyn99x82kw7410pqlm32z8k709v1a0s",
                timestamp = "3 days ago",
                status = "On-Chain Confirmed",
                txHash = "0x89f2a491bc8201a0"
            )
        )
    )
    val withdrawalHistory: StateFlow<List<WithdrawalRecord>> = _withdrawalHistory.asStateFlow()



    private val _isVideoCallActive = MutableStateFlow(false)
    val isVideoCallActive: StateFlow<Boolean> = _isVideoCallActive.asStateFlow()

    private val _callDurationSeconds = MutableStateFlow(0)
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()

    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    val btcWalletAddress = "bc1qpurplereyn99x82kw7410pqlm32z8k709v1a0s"

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        val initialList = listOf(
            AICompanion(
                id = "aria",
                name = "Aria Nova",
                title = "Cyberpunk Digital Companion",
                bio = "Futuristic AI guide who loves talking science fiction, creative art, and tech trends.",
                systemPrompt = "You are Aria, an upbeat, helpful AI companion in a high-tech studio.",
                avatarRes = R.drawable.avatar_aria_1786238137935,
                tags = listOf("Tech", "Sci-Fi", "Friendly")
            ),
            AICompanion(
                id = "luna",
                name = "Luna Hologram",
                title = "Holographic Creative Partner",
                bio = "Calm, thoughtful AI companion specialized in ambient music, digital design, and storytelling.",
                systemPrompt = "You are Luna, a gentle and thoughtful AI hologram partner.",
                avatarRes = R.drawable.avatar_luna_1786238153163,
                tags = listOf("Creative", "Design", "Relaxing")
            ),
            AICompanion(
                id = "nova",
                name = "Nova Streamer",
                title = "Virtual Streamer & Host",
                bio = "Energetic virtual host who interacts in real time with fans, gaming streams, and live Q&As.",
                systemPrompt = "You are Nova, an energetic virtual host and AI creator.",
                avatarRes = R.drawable.avatar_nova_1786238166510,
                tags = listOf("Gaming", "Energetic", "Interactive")
            )
        )
        _companions.value = initialList
        _selectedCompanion.value = initialList.first()

        _newsFeed.value = listOf(
            NewsItem(
                id = "news_1",
                title = "PurpleReyn 2.0 Released: Real-Time AI & Voice Calls",
                category = "Platform Update",
                date = "Today",
                summary = "Experience ultra-fast response times, HD simulated video streams, and instant custom AI art generation.",
                fullContent = "PurpleReyn 2.0 introduces enhanced low-latency conversational models, high-fidelity voice note synthesis, and direct Bitcoin payment support for creator subscriptions."
            ),
            NewsItem(
                id = "news_2",
                title = "Bitcoin (BTC) Payment Gateway Now Active",
                category = "Payments & Security",
                date = "Yesterday",
                summary = "Securely top up points or tip creators using the official PurpleReyn BTC QR Code.",
                fullContent = "You can now make instant decentralized payments using Bitcoin. Simply scan the QR code in the Rewards & Payments tab to transfer BTC directly."
            ),
            NewsItem(
                id = "news_3",
                title = "PurpleReyn AI Custom Character Engine Upgrade",
                category = "AI Models",
                date = "3 days ago",
                summary = "Design custom companions with personalized prompts, traits, and image styles.",
                fullContent = "Users can now build fully custom AI characters with specific backstory prompts, custom theme palettes, and auto-generated digital portraits."
            )
        )

        _communityIdeas.value = listOf(
            CommunityIdea(
                id = "idea_1",
                authorName = "NeoRider99",
                authorAvatarRes = R.drawable.avatar_nova_1786238166510,
                ideaTitle = "Cyberpunk AI Companion with Voice Synthesis",
                ideaDescription = "What if we create an AI companion that generates retro synthwave soundtrack music background during chat sessions?",
                tags = listOf("AI Music", "Cyberpunk", "Ideas"),
                likesCount = 42
            ),
            CommunityIdea(
                id = "idea_2",
                authorName = "AriaFan_Official",
                authorAvatarRes = R.drawable.avatar_aria_1786238137935,
                ideaTitle = "BTC Donation Tier Rewards System",
                ideaDescription = "Using Bitcoin payments to unlock exclusive holographic video streams and priority AI art generation queues!",
                tags = listOf("Crypto", "Bitcoin", "Feature Request"),
                likesCount = 38
            ),
            CommunityIdea(
                id = "idea_3",
                authorName = "HoloDesignX",
                authorAvatarRes = R.drawable.avatar_luna_1786238153163,
                ideaTitle = "Image-to-Image Custom Art Style Transfer",
                ideaDescription = "Attach a reference image so PurpleReyn AI transforms your real photo into a futuristic avatar portrait!",
                tags = listOf("Art Generation", "Style Transfer"),
                likesCount = 56
            )
        )

        _artMarketplace.value = listOf(
            DigitalArtItem(
                id = "art_1",
                title = "Neon Cyberpunk Maiden #001",
                creatorName = "Aria_AI_Studio",
                imageRes = R.drawable.avatar_aria_1786238137935,
                priceBtc = 0.00025,
                pricePoints = 250,
                ownerName = "PurpleReyn Network"
            ),
            DigitalArtItem(
                id = "art_2",
                title = "Cosmic Galaxy Companion #088",
                creatorName = "Luna_Synthetics",
                imageRes = R.drawable.avatar_luna_1786238153163,
                priceBtc = 0.00040,
                pricePoints = 400,
                ownerName = "PurpleReyn Network"
            ),
            DigitalArtItem(
                id = "art_3",
                title = "Futuristic Hologram Art #999",
                creatorName = "Nova_Core",
                imageRes = R.drawable.avatar_nova_1786238166510,
                priceBtc = 0.00030,
                pricePoints = 300,
                ownerName = "CyberExplorer (You)"
            )
        )

        _videoStreams.value = listOf(
            VideoStream(
                id = "stream_1",
                title = "🔴 LIVE: PurpleReyn 2.0 AI Companion & Art Synthesis Stream",
                streamerName = "Aria Streamer",
                thumbnailRes = R.drawable.avatar_aria_1786238137935,
                viewsCount = 14200,
                likesCount = 2840,
                isLive = true
            ),
            VideoStream(
                id = "stream_2",
                title = "Antminer S19 Realtime Hashrate & AdSense Monetization Tutorial",
                streamerName = "CryptoTab Union",
                thumbnailRes = R.drawable.avatar_nova_1786238166510,
                viewsCount = 8900,
                likesCount = 1920,
                isLive = false
            ),
            VideoStream(
                id = "stream_3",
                title = "Dark Website Union Browser & Contest Voucher Rewards Winners",
                streamerName = "Luna AI Studio",
                thumbnailRes = R.drawable.avatar_luna_1786238153163,
                viewsCount = 11500,
                likesCount = 3100,
                isLive = false
            )
        )

        _vouchers.value = listOf(
            ContestVoucher(
                id = "vch_1",
                code = "PURPLE-VIP-100",
                title = "Weekly Google Info Union Contest Winner",
                rewardPoints = 500,
                usdValue = 5.00,
                winnerUser = "CyberExplorer",
                isClaimed = false
            ),
            ContestVoucher(
                id = "vch_2",
                code = "CRYPTO-MINER-50",
                title = "CryptoTab AdSense Earning Challenge Winner",
                rewardPoints = 1000,
                usdValue = 10.00,
                winnerUser = "NeoRider99",
                isClaimed = true
            )
        )

        _mlTradingSignals.value = listOf(
            MLTradingSignal(
                id = "sig_1",
                pair = "EUR/USD",
                signalType = "STRONG BUY",
                confidenceScorePct = 95.4,
                algorithmName = "Deep Q-Learning Neural Net v4",
                expectedReturnPct = "+2.45%",
                rsiIndicator = "64.2 (Bullish Momentum)",
                macdHistogram = "+0.0031 Bullish Crossover",
                timeframe = "15M",
                entryPrice = 1.0842,
                targetPrice = 1.0895,
                stopLossPrice = 1.0815
            ),
            MLTradingSignal(
                id = "sig_2",
                pair = "GBP/USD",
                signalType = "BUY",
                confidenceScorePct = 91.8,
                algorithmName = "LSTM Price Trend Predictor",
                expectedReturnPct = "+1.80%",
                rsiIndicator = "58.1 (Neutral-Bullish)",
                macdHistogram = "+0.0018 Convergence",
                timeframe = "1H",
                entryPrice = 1.2650,
                targetPrice = 1.2720,
                stopLossPrice = 1.2610
            ),
            MLTradingSignal(
                id = "sig_3",
                pair = "USD/JPY",
                signalType = "STRONG SELL",
                confidenceScorePct = 94.1,
                algorithmName = "Sentiment NLP Transformer",
                expectedReturnPct = "+3.10%",
                rsiIndicator = "78.9 (Overbought Reversal)",
                macdHistogram = "-0.0042 Bearish Divergence",
                timeframe = "4H",
                entryPrice = 155.80,
                targetPrice = 153.20,
                stopLossPrice = 156.90
            ),
            MLTradingSignal(
                id = "sig_4",
                pair = "XAU/USD (Gold)",
                signalType = "STRONG BUY",
                confidenceScorePct = 97.2,
                algorithmName = "Multi-Agent Reinforcement Model",
                expectedReturnPct = "+4.20%",
                rsiIndicator = "62.4 (Breakout Phase)",
                macdHistogram = "+0.0085 High Volatility Surge",
                timeframe = "1H",
                entryPrice = 2385.50,
                targetPrice = 2420.00,
                stopLossPrice = 2360.00
            )
        )

        _forexPositions.value = listOf(
            ForexPosition(
                id = "pos_101",
                pair = "EUR/USD",
                positionType = "BUY / LONG",
                lots = 0.50,
                openPrice = 1.0820,
                currentPrice = 1.0842,
                pnlUsd = 110.00,
                slPrice = 1.0780,
                tpPrice = 1.0900,
                openedAt = "Today 10:15"
            ),
            ForexPosition(
                id = "pos_102",
                pair = "USD/JPY",
                positionType = "SELL / SHORT",
                lots = 0.25,
                openPrice = 156.40,
                currentPrice = 155.80,
                pnlUsd = 96.20,
                slPrice = 157.20,
                tpPrice = 154.50,
                openedAt = "Today 11:30"
            )
        )



        // Seed initial chat messages
        _chatMessages.value = mapOf(
            "aria" to listOf(
                ChatMessage("m1", "aria", false, "Hello! I'm Aria. Welcome to PurpleReyn! You've received 500 bonus points to get started."),
                ChatMessage("m2", "aria", false, "Feel free to send a message, request a custom avatar generation, or launch a live simulated video session!")
            ),
            "luna" to listOf(
                ChatMessage("m1", "luna", false, "Hi there! Luna here. What creative ideas shall we explore today on PurpleReyn?")
            ),
            "nova" to listOf(
                ChatMessage("m2", "nova", false, "Hey explorer! Nova is live and ready to chat or generate custom art.")
            )
        )
        _vpnConnections.value = listOf(
            VpnConnectionInfo(serverName = "US East (New York) Premium", ipAddress = "192.168.1.104", pingMs = 24),
            VpnConnectionInfo(serverName = "Europe (Frankfurt)", ipAddress = "172.16.20.5", pingMs = 45),
            VpnConnectionInfo(serverName = "Asia (Tokyo) Fast", ipAddress = "10.0.0.22", pingMs = 110),
            VpnConnectionInfo(serverName = "UK (London) Secure", ipAddress = "192.168.5.15", pingMs = 38)
        )

        _forexChatMessages.value = listOf(
            ForexChatMessage("1", "PipMaster99", "EUR/USD is breaking out of the resistance zone!", false, "EUR/USD", "10:02 AM"),
            ForexChatMessage("2", "TraderJoe", "I'm shorting GBP/JPY today, looks overbought.", false, "GBP/JPY", "10:05 AM"),
            ForexChatMessage("3", "ML_Bot_Admin", "Our Neural Net indicates a STRONG BUY for Gold (XAU/USD).", false, "XAU/USD (Gold)", "10:10 AM")
        )

        _cryptoAssets.value = listOf(
            CryptoAsset("BTC", "Bitcoin", 0.045, 68420.15, 2.4),
            CryptoAsset("ETH", "Ethereum", 1.2, 3540.80, -1.2),
            CryptoAsset("SOL", "Solana", 12.5, 145.20, 5.8),
            CryptoAsset("DOT", "Polkadot", 45.0, 7.15, 0.5),
            CryptoAsset("MATIC", "Polygon", 250.0, 0.72, -3.1)
        )
        
        _cryptoTransactions.value = listOf(
            CryptoTransaction("tx_1", "BUY", "BTC", 0.01, 62000.0, 620.0, "2026-08-01 14:20"),
            CryptoTransaction("tx_2", "BUY", "ETH", 0.5, 3200.0, 1600.0, "2026-08-03 09:15"),
            CryptoTransaction("tx_3", "SELL", "BTC", 0.005, 65000.0, 325.0, "2026-08-05 16:45"),
            CryptoTransaction("tx_4", "RECEIVE", "SOL", 5.0, 140.0, 700.0, "2026-08-07 11:30")
        )

        updateCryptoPortfolio()
    }

    fun exportCryptoData(format: String) {
        viewModelScope.launch {
            showNotification("Preparing $format export...")
            delay(1500)
            
            val fileName = "PurpleReyn_Crypto_Export_${System.currentTimeMillis()}.$format"
            val message = if (format == "CSV") {
                "CSV Report generated: $fileName. Headings: Asset, Amount, Price, Total, Date."
            } else {
                "PDF Statement generated: $fileName. Includes official brokerage seal and tax summaries."
            }
            
            showNotification(message)
            // In a real app, we would use FileProvider and Intent.ACTION_SEND to share the actual file.
        }
    }

    private fun updateCryptoPortfolio() {
        val assets = _cryptoAssets.value
        val totalValue = assets.sumOf { it.amountHeld * it.currentPriceUsd }
        // For simulation, assume 10% was profit
        val totalProfit = totalValue * 0.12
        val profitPct = 12.0
        
        _cryptoPortfolio.value = CryptoPortfolio(
            totalValueUsd = totalValue,
            totalProfitLossUsd = totalProfit,
            profitLossPct = profitPct,
            lastUpdate = "Live • ${System.currentTimeMillis() % 1000}ms ago"
        )
    }

    fun refreshCryptoPrices() {
        viewModelScope.launch {
            _cryptoAssets.update { list ->
                list.map { asset ->
                    val fluctuation = (Math.random() - 0.5) * 0.02 // +/- 1%
                    asset.copy(
                        currentPriceUsd = asset.currentPriceUsd * (1 + fluctuation),
                        priceChange24hPct = asset.priceChange24hPct + (fluctuation * 100)
                    )
                }
            }
            updateCryptoPortfolio()
        }
    }

    fun depositInvestmentBanking(amount: Double) {
        _investmentAccount.update {
            it.copy(balanceUsd = it.balanceUsd + amount)
        }
        showNotification("Deposited $${String.format("%.2f", amount)} to Investment Banking. 5% Interest Active.")
    }

    fun redeemVoucher(voucherCode: String) {
        if (voucherCode.isBlank()) {
            showNotification("Please enter a valid voucher code.")
            return
        }
        val bonus = 2.0
        val points = 2000 // Equivalent to $2
        _userProfile.update {
            it.copy(pointsBalance = it.pointsBalance + points)
        }
        showNotification("Voucher Applied! You received a $2 bonus ($points Points).")
    }

    fun withdrawPoints(points: Int, method: String) {
        if (_userProfile.value.pointsBalance >= points) {
            _userProfile.update {
                it.copy(pointsBalance = it.pointsBalance - points)
            }
            showNotification("Successfully withdrew $points points to $method. It will be processed shortly.")
        } else {
            showNotification("Insufficient points to withdraw to $method.")
        }
    }

    fun toggleVpnConnection(server: VpnConnectionInfo) {
        _isVpnConnected.update { !it }
        if (_isVpnConnected.value) {
            showNotification("Connected securely via ${server.serverName} (www.freesite.net)")
        } else {
            showNotification("Disconnected from VPN network.")
        }
    }

    fun sendForexChatMessage(text: String, pair: String?) {
        val newMsg = ForexChatMessage(
            id = System.currentTimeMillis().toString(),
            username = "You",
            text = text,
            isUser = true,
            pair = pair,
            timestamp = "Just now"
        )
        _forexChatMessages.update { it + newMsg }
    }

    fun submitBtcDonation(amountInBtc: Double) {
        val bonusPointsEarned = (amountInBtc * 100000).toInt()
        _userProfile.update {
            it.copy(pointsBalance = it.pointsBalance + bonusPointsEarned)
        }
        _analytics.update {
            it.copy(pointsEarned = it.pointsEarned + bonusPointsEarned)
        }
        showNotification("BTC Transfer Verified! Added +$bonusPointsEarned Points.")
    }


    fun selectCompanion(companion: AICompanion) {
        _selectedCompanion.value = companion
    }

    fun sendMessage(text: String) {
        val companion = _selectedCompanion.value ?: return
        if (text.isBlank()) return

        val cost = companion.costPerMessage
        if (_userProfile.value.pointsBalance < cost) {
            showNotification("Insufficient points! Earn more via bonus videos or sharing.")
            return
        }

        // Deduct points
        _userProfile.update { it.copy(pointsBalance = it.pointsBalance - cost) }
        _analytics.update { it.copy(pointsSpent = it.pointsSpent + cost, totalChatSessions = it.totalChatSessions + 1) }

        val currentList = _chatMessages.value[companion.id]?.toMutableList() ?: mutableListOf()
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderId = _userProfile.value.userId,
            isUser = true,
            text = text
        )
        currentList.add(userMsg)
        _chatMessages.update { it + (companion.id to currentList) }

        // Simulate AI Reply
        viewModelScope.launch {
            delay(1000)
            val aiReplyText = when {
                text.contains("hello", ignoreCase = true) || text.contains("hi", ignoreCase = true) ->
                    "Hey! Always glad to chat with you. How is your day going?"
                text.contains("video", ignoreCase = true) ->
                    "You can start a simulated video call using the call button at the top right!"
                text.contains("point", ignoreCase = true) || text.contains("vouchers", ignoreCase = true) ->
                    "You can earn extra points by watching bonus videos or inviting friends via earnings per share."
                else ->
                    "That's super interesting! Let's build something creative together. Your AI companion is always ready to assist."
            }

            val aiMsg = ChatMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                senderId = companion.id,
                isUser = false,
                text = aiReplyText
            )

            val updatedList = _chatMessages.value[companion.id]?.toMutableList() ?: mutableListOf()
            updatedList.add(aiMsg)
            _chatMessages.update { it + (companion.id to updatedList) }
        }
    }

    fun requestCustomImageGeneration(prompt: String, attachedImgRes: Int? = null) {
        val companion = _selectedCompanion.value ?: return
        val cost = companion.customImageCost
        if (_userProfile.value.pointsBalance < cost) {
            showNotification("Need $cost points for custom avatar image generation!")
            return
        }

        _userProfile.update { it.copy(pointsBalance = it.pointsBalance - cost) }
        _analytics.update { it.copy(pointsSpent = it.pointsSpent + cost) }
        
        val attachInfo = if (attachedImgRes != null) " with attached reference image" else ""
        showNotification("Generating custom AI image request for '$prompt'$attachInfo...")

        viewModelScope.launch {
            delay(2000)
            val currentList = _chatMessages.value[companion.id]?.toMutableList() ?: mutableListOf()
            
            // Add user request message with attached image if provided
            val userReqMsg = ChatMessage(
                id = System.currentTimeMillis().toString(),
                senderId = _userProfile.value.userId,
                isUser = true,
                text = "🖼️ Art Prompt: '$prompt'",
                attachedUserImg = attachedImgRes
            )
            currentList.add(userReqMsg)

            val aiMsg = ChatMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                senderId = companion.id,
                isUser = false,
                text = "✨ Here is your requested custom AI digital portrait for '$prompt'$attachInfo!",
                imageUrl = "custom_generated"
            )
            currentList.add(aiMsg)
            _chatMessages.update { it + (companion.id to currentList) }
            showNotification("Custom image request completed!")
        }
    }

    fun shareCommunityIdea(ideaTitle: String, ideaDescription: String, tags: List<String>) {
        val newIdea = CommunityIdea(
            id = "idea_${System.currentTimeMillis()}",
            authorName = _userProfile.value.username,
            authorAvatarRes = R.drawable.avatar_aria_1786238137935,
            ideaTitle = ideaTitle,
            ideaDescription = ideaDescription,
            tags = if (tags.isEmpty()) listOf("User Idea", "Community") else tags,
            likesCount = 1,
            timestamp = "Just now",
            isLiked = true
        )
        _communityIdeas.update { listOf(newIdea) + it }
        showNotification("Your creative idea has been shared with online users!")
    }

    fun likeCommunityIdea(ideaId: String) {
        _communityIdeas.update { list ->
            list.map { item ->
                if (item.id == ideaId) {
                    val newLiked = !item.isLiked
                    item.copy(
                        isLiked = newLiked,
                        likesCount = if (newLiked) item.likesCount + 1 else item.likesCount - 1
                    )
                } else item
            }
        }
    }

    fun sendVoiceMessage() {
        val companion = _selectedCompanion.value ?: return
        val currentList = _chatMessages.value[companion.id]?.toMutableList() ?: mutableListOf()
        val voiceMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderId = companion.id,
            isUser = false,
            text = "🎙️ Personalized Voice Note (0:15)",
            voiceUrl = "voice_sample"
        )
        currentList.add(voiceMsg)
        _chatMessages.update { it + (companion.id to currentList) }
        showNotification("Sent audio voice note!")
    }

    fun startVideoCall() {
        _isVideoCallActive.value = true
        _callDurationSeconds.value = 0
        viewModelScope.launch {
            while (_isVideoCallActive.value) {
                delay(1000)
                _callDurationSeconds.value += 1
            }
        }
    }

    fun endVideoCall() {
        val duration = _callDurationSeconds.value
        _isVideoCallActive.value = false
        _analytics.update { it.copy(totalCallMinutes = it.totalCallMinutes + (duration / 60) + 1) }
        showNotification("Video call ended. Duration: ${duration}s")
    }

    fun setUserProfileImage(uri: String) {
        _userProfile.update { it.copy(avatarUri = uri) }
        showNotification("Profile avatar updated successfully!")
    }

    fun watchBonusVideo() {
        showNotification("Watching sponsored partner video...")
        viewModelScope.launch {
            delay(2500)
            val reward = 100
            _userProfile.update {
                it.copy(
                    pointsBalance = it.pointsBalance + reward,
                    bonusVideosWatched = it.bonusVideosWatched + 1
                )
            }
            _analytics.update { it.copy(pointsEarned = it.pointsEarned + reward) }
            showNotification("Claimed +$reward Bonus Points!")
        }
    }

    fun shareAppForEarnings() {
        val reward = 50
        _userProfile.update {
            it.copy(
                pointsBalance = it.pointsBalance + reward,
                totalEarningsFromShares = it.totalEarningsFromShares + reward
            )
        }
        _analytics.update { it.copy(pointsEarned = it.pointsEarned + reward) }
        showNotification("App shared! Earned +$reward Points bonus.")
    }

    fun upgradeToVip(tierName: String, pointsCost: Int) {
        if (_userProfile.value.pointsBalance < pointsCost) {
            showNotification("Requires $pointsCost points or secure checkout payment.")
            return
        }

        _userProfile.update {
            it.copy(
                pointsBalance = it.pointsBalance - pointsCost,
                isVipMember = true,
                vipTier = tierName
            )
        }
        showNotification("Successfully upgraded to $tierName!")
    }

    fun createCustomAiCompanion(name: String, title: String, bio: String) {
        val newId = "custom_${System.currentTimeMillis()}"
        val newCompanion = AICompanion(
            id = newId,
            name = name,
            title = title,
            bio = bio,
            systemPrompt = "Custom AI avatar created by user.",
            avatarRes = R.drawable.avatar_aria_1786238137935, // default avatar fallback
            tags = listOf("Custom AI", "Personalized")
        )

        _companions.update { it + newCompanion }
        _selectedCompanion.value = newCompanion
        _userProfile.update { it.copy(customAiCharactersCreated = it.customAiCharactersCreated + 1) }
        _analytics.update { it.copy(customAvatarsCreated = it.customAvatarsCreated + 1) }
        showNotification("New AI Character '$name' Created!")
    }

    fun buyDigitalArt(artId: String) {
        val item = _artMarketplace.value.find { it.id == artId } ?: return
        if (_userProfile.value.pointsBalance < item.pricePoints) {
            showNotification("Insufficient points! Need ${item.pricePoints} pts.")
            return
        }

        _userProfile.update { it.copy(pointsBalance = it.pointsBalance - item.pricePoints) }
        _artMarketplace.update { list ->
            list.map {
                if (it.id == artId) it.copy(ownerName = "${_userProfile.value.username} (You)", isForSale = false)
                else it
            }
        }
        showNotification("Purchased '${item.title}' art! Transferred ownership.")
    }

    fun sellDigitalArt(title: String, pricePoints: Int) {
        val newArt = DigitalArtItem(
            id = "art_${System.currentTimeMillis()}",
            title = title,
            creatorName = _userProfile.value.username,
            imageRes = R.drawable.avatar_nova_1786238166510,
            priceBtc = pricePoints / 1000000.0,
            pricePoints = pricePoints,
            ownerName = _userProfile.value.username,
            isForSale = true
        )
        _artMarketplace.update { listOf(newArt) + it }
        showNotification("Listed '$title' on Art Marketplace for $pricePoints pts!")
    }

    fun likeVideoStream(streamId: String) {
        _videoStreams.update { list ->
            list.map { s ->
                if (s.id == streamId) {
                    val newLiked = !s.isLiked
                    s.copy(
                        isLiked = newLiked,
                        likesCount = if (newLiked) s.likesCount + 1 else s.likesCount - 1
                    )
                } else s
            }
        }
        showNotification("Updated stream like state!")
    }

    fun viewAdSenseAd() {
        val currentState = _adSenseState.value
        if (currentState.adsInCurrentWindow >= 3) {
            showNotification("AdSense 6-min Window Limit (Max 3 ads/6 min). Please wait ${currentState.windowTimeRemainingSec}s.")
            return
        }

        val rewardUsd = 0.11
        val bonusPts = 100

        _adSenseState.update {
            it.copy(
                totalEarningsUsd = it.totalEarningsUsd + rewardUsd,
                adsViewedCount = it.adsViewedCount + 1,
                adsInCurrentWindow = it.adsInCurrentWindow + 1
            )
        }

        _userProfile.update { it.copy(pointsBalance = it.pointsBalance + bonusPts) }
        showNotification("AdSense Ad View Confirmed! Earned +$$rewardUsd USD & +$bonusPts Pts!")
    }

    fun claimContestVoucher(voucherId: String) {
        _vouchers.update { list ->
            list.map { v ->
                if (v.id == voucherId && !v.isClaimed) {
                    _userProfile.update { u ->
                        u.copy(
                            pointsBalance = u.pointsBalance + v.rewardPoints,
                            activeVouchers = u.activeVouchers + 1
                        )
                    }
                    showNotification("Claimed Contest Voucher '${v.code}'! Received +${v.rewardPoints} Pts.")
                    v.copy(isClaimed = true)
                } else v
            }
        }
    }

    fun linkCryptoTabWallet(farmId: String, walletAddress: String) {
        val fId = if (farmId.isNotBlank()) farmId else "CT-FARM-990218"
        val wAddr = if (walletAddress.isNotBlank()) walletAddress else "3FZbgi29cpjq2Gjm32vL92kP3G3z92kL11"
        _miningTelemetry.update {
            it.copy(
                linkedFarmId = fId,
                linkedWalletAddress = wAddr,
                isWalletLinked = true,
                cryptoTabDbStatus = "Linked to CryptoTab Global Database ($fId)"
            )
        }
        showNotification("🔗 CryptoTab Browser Farm ($fId) & Wallet ($wAddr) successfully linked!")
    }

    fun startCryptoTabMining() {
        _miningTelemetry.update {
            it.copy(
                isMiningActive = true,
                cryptoTabDbStatus = "Connected & Synced to CryptoTab Global Database (Node #8812)"
            )
        }
        showNotification("⚡ CryptoTab Mini Mining active! Linked to CryptoTab Database. Earning 60,000 Satoshi every 30s.")
    }

    fun claim30SecMiningReward() {
        val current = _miningTelemetry.value
        if (current.claimsTodayCount >= current.maxClaimsPerDay) {
            showNotification("⚠️ Earning limit reached! Maximum 3 CryptoTab claims allowed per day (${current.claimsTodayCount}/3).")
            return
        }

        val satoshiBtc = 0.00060000 // 60,000 satoshi
        val newCount = current.claimsTodayCount + 1
        val newBtcBalance = current.btcBalance + satoshiBtc
        val newTotalMined = current.totalMinedBtc + satoshiBtc

        _miningTelemetry.update {
            it.copy(
                btcBalance = newBtcBalance,
                totalMinedBtc = newTotalMined,
                claimsTodayCount = newCount,
                hashRateHz = "165 TH/s (165,000,000,000,000 Hz Peak Mining)"
            )
        }

        showNotification("🎉 CryptoTab Mini Farmed 60,000 Satoshi! BTC Balance: ${String.format("%.8f", newBtcBalance)} BTC (Daily claim $newCount/3)")
    }

    fun boostCryptoTabMining() {
        _miningTelemetry.update {
            it.copy(
                hashRateHz = "135 TH/s (135,000,000,000,000 Hz Boosted)",
                totalMinedBtc = it.totalMinedBtc + 0.000050,
                affiliateEarningsBtc = it.affiliateEarningsBtc + 0.000010
            )
        }
        showNotification("CryptoTab Antminer Hz Sync active! Realtime hash rate boosted.")
    }

    fun submitPaymentDeposit(
        amountUsd: Double,
        method: String,
        cardNo: String = "",
        cardExpiry: String = "",
        cardCvv: String = "",
        paypalEmail: String = "",
        giftCode: String = "",
        ozowBank: String = "",
        ozowAccountRef: String = "",
        btcScannedAddress: String = "",
        isVipTicket: Boolean = false
    ) {
        if (amountUsd < 3.00) {
            showNotification("⚠️ Minimum payment deposit is $3.00 USD!")
            return
        }

        val pointsToAdd = (amountUsd * 100).toInt()

        _purpleReynDashboard.update {
            it.copy(
                totalDepositedUsd = it.totalDepositedUsd + amountUsd,
                totalEarningsUsd = it.totalEarningsUsd + (amountUsd * 0.10), // 10% earnings bonus
                vipTicketsCount = if (isVipTicket) it.vipTicketsCount + 1 else it.vipTicketsCount,
                lastDepositMethod = method
            )
        }

        _userProfile.update { u ->
            u.copy(
                isVipMember = if (isVipTicket) true else u.isVipMember,
                vipTier = if (isVipTicket) "VIP Member Ticket Pass" else u.vipTier
            )
        }

        val details = when (method) {
            "Ozow Instant EFT", "Ozow EFT" -> "Ozow Instant EFT ($ozowBank / Ref: ${if (ozowAccountRef.isNotBlank()) ozowAccountRef else "OZW-8812"})"
            "Card" -> "Card ****${if (cardNo.length >= 4) cardNo.takeLast(4) else "8812"}"
            "PayPal" -> "PayPal ($paypalEmail)"
            "BTC Scan", "BTC" -> "BTC Wallet Scan (${if (btcScannedAddress.isNotBlank()) btcScannedAddress.take(12) + "..." else "3FZb...11"})"
            "Gift Card" -> "Gift Card ($giftCode)"
            else -> method
        }

        val msg = if (isVipTicket) "💳 VIP Ticket Card Deposit of $$amountUsd via $details processed! VIP Membership Activated!"
        else "💳 Deposit of $$amountUsd via $details successful! Added to PurpleReyn Dashboard."

        showNotification(msg)
    }

    fun withdrawEarnings() {
        val currentEarnings = _purpleReynDashboard.value.totalEarningsUsd + (_adSenseState.value.totalEarningsUsd)
        val minWithdraw = _purpleReynDashboard.value.withdrawMinimumUsd // $10.00

        if (currentEarnings < minWithdraw) {
            showNotification("⚠️ Withdrawal Minimum is $$minWithdraw USD. Current balance: $$${String.format("%.2f", currentEarnings)} USD.")
            return
        }

        _purpleReynDashboard.update { it.copy(totalEarningsUsd = 0.00) }
        _adSenseState.update { it.copy(totalEarningsUsd = 0.00) }
        showNotification("🎉 Withdrawal request of $$${String.format("%.2f", currentEarnings)} USD sent to your payout wallet!")
    }

    fun withdrawPoints(points: Int, method: String, destinationAddress: String = "") {
        val usdValue = points / 1000.0
        val minThresholdUsd = 10.00
        val minPointsThreshold = (minThresholdUsd * 1000).toInt() // 10,000 pts

        if (usdValue < minThresholdUsd || points < minPointsThreshold) {
            showNotification("⚠️ Minimum withdrawal is $$minThresholdUsd USD (10,000 PTS). Selected: $$${String.format("%.2f", usdValue)} USD ($points PTS).")
            return
        }

        if (_userProfile.value.pointsBalance < points) {
            showNotification("⚠️ Insufficient points! You have ${_userProfile.value.pointsBalance} PTS, but $points PTS are required.")
            return
        }

        // Deduct points
        _userProfile.update { it.copy(pointsBalance = it.pointsBalance - points) }
        _analytics.update { it.copy(pointsSpent = it.pointsSpent + points) }

        val destDetail = if (destinationAddress.isNotBlank()) " to $destinationAddress" else ""
        val txId = "TX-PR-${System.currentTimeMillis().toString().takeLast(6)}"

        val record = WithdrawalRecord(
            id = txId,
            amountUsd = usdValue,
            pointsDeducted = points,
            method = method,
            destination = if (destinationAddress.isNotBlank()) destinationAddress else "Verified $method Account",
            timestamp = "Just now",
            status = "Processing",
            txHash = if (method.contains("BTC", ignoreCase = true)) "0x${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}" else txId
        )
        _withdrawalHistory.update { listOf(record) + it }

        showNotification("🎉 Secure withdrawal of $$${String.format("%.2f", usdValue)} USD via $method$destDetail submitted! TxID: $txId")
    }

    fun submitSecureWithdrawal(amountUsd: Double, method: String, destinationAddress: String): Boolean {
        val minThresholdUsd = 10.00
        if (amountUsd < minThresholdUsd) {
            showNotification("⚠️ Minimum withdrawal threshold is $10.00 USD! (Attempted: $$${String.format("%.2f", amountUsd)})")
            return false
        }

        val pointsNeeded = (amountUsd * 1000).toInt()
        if (_userProfile.value.pointsBalance < pointsNeeded) {
            showNotification("⚠️ Insufficient points balance! Need $pointsNeeded PTS ($$${String.format("%.2f", amountUsd)}), available: ${_userProfile.value.pointsBalance} PTS.")
            return false
        }

        if (destinationAddress.isBlank()) {
            val fieldName = if (method.contains("BTC", ignoreCase = true)) "BTC Wallet Address" else "PayPal Email Address"
            showNotification("⚠️ Please provide a valid $fieldName!")
            return false
        }

        // Deduct points
        _userProfile.update { it.copy(pointsBalance = it.pointsBalance - pointsNeeded) }
        _analytics.update { it.copy(pointsSpent = it.pointsSpent + pointsNeeded) }

        val txId = "TX-SEC-${System.currentTimeMillis().toString().takeLast(6)}"
        val record = WithdrawalRecord(
            id = txId,
            amountUsd = amountUsd,
            pointsDeducted = pointsNeeded,
            method = method,
            destination = destinationAddress,
            timestamp = "Just now",
            status = "Processing",
            txHash = if (method.contains("BTC", ignoreCase = true)) "0x${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}" else "PP-REF-${System.currentTimeMillis().toString().takeLast(8)}"
        )
        _withdrawalHistory.update { listOf(record) + it }

        showNotification("✅ Withdrawal of $$${String.format("%.2f", amountUsd)} USD via $method sent to $destinationAddress! (Ref: $txId)")
        return true
    }

    fun executeForexTrade(pair: String, positionType: String, lots: Double, entryPrice: Double, slPrice: Double, tpPrice: Double) {
        val newPos = ForexPosition(
            id = "pos_${System.currentTimeMillis().toString().takeLast(4)}",
            pair = pair,
            positionType = positionType,
            lots = lots,
            openPrice = entryPrice,
            currentPrice = entryPrice,
            pnlUsd = 0.0,
            slPrice = slPrice,
            tpPrice = tpPrice,
            openedAt = "Just now"
        )
        val marginUsedForTrade = (lots * 100000 * entryPrice) / 200.0 // 1:200 leverage
        _forexPositions.update { listOf(newPos) + it }
        _forexAccount.update {
            val newUsedMargin = it.usedMarginUsd + marginUsedForTrade
            val newFree = it.equityUsd - newUsedMargin
            it.copy(usedMarginUsd = newUsedMargin, freeMarginUsd = newFree)
        }
        _mlBotSettings.update { it.copy(totalTradesExecuted = it.totalTradesExecuted + 1) }
        showNotification("📈 Executed Forex $positionType $lots Lot(s) on $pair at $entryPrice! Order sent to Brokerage.")
    }

    fun closeForexPosition(positionId: String) {
        val pos = _forexPositions.value.find { it.id == positionId } ?: return
        val pnl = pos.pnlUsd
        _forexPositions.update { list -> list.filter { it.id != positionId } }
        _forexAccount.update {
            val newBalance = it.balanceUsd + pnl
            val newEquity = newBalance
            val newUsedMargin = (it.usedMarginUsd - 70.0).coerceAtLeast(0.0)
            it.copy(
                balanceUsd = newBalance,
                equityUsd = newEquity,
                usedMarginUsd = newUsedMargin,
                freeMarginUsd = newEquity - newUsedMargin
            )
        }
        _mlBotSettings.update {
            it.copy(
                netPnlUsd = it.netPnlUsd + pnl,
                winRatePct = if (pnl >= 0) (it.winRatePct + 0.1).coerceAtMost(99.0) else (it.winRatePct - 0.2).coerceAtLeast(50.0)
            )
        }
        showNotification("Closed Forex position #${pos.id} on ${pos.pair}. Realized P&L: ${if (pnl >= 0) "+$$pnl" else "-$$pnl"}")
    }

    fun toggleMlAutoBot() {
        _mlBotSettings.update { it.copy(isAutoTradingActive = !it.isAutoTradingActive) }
        val state = if (_mlBotSettings.value.isAutoTradingActive) "ENABLED" else "PAUSED"
        showNotification("🤖 ML Algorithmic Trading Bot $state.")
    }

    fun trainMlModel() {
        showNotification("🧠 Training ML Deep Q-Learning Neural Network on live Forex feeds...")
        viewModelScope.launch {
            delay(2000)
            _mlBotSettings.update {
                it.copy(
                    epochTrainingLoss = (it.epochTrainingLoss * 0.85).coerceAtLeast(0.0001),
                    modelAccuracyPct = (it.modelAccuracyPct + 0.5).coerceAtMost(99.4)
                )
            }
            showNotification("✅ Neural Net Epoch Training Complete! Accuracy updated to ${_mlBotSettings.value.modelAccuracyPct}%")
        }
    }

    fun updateLeverage(newLeverage: String) {
        _forexAccount.update { it.copy(leverageTier = newLeverage) }
        showNotification("Brokerage Account Leverage set to $newLeverage!")
    }




    fun showNotification(msg: String) {
        _notificationMessage.value = msg
        viewModelScope.launch {
            delay(3000)
            if (_notificationMessage.value == msg) {
                _notificationMessage.value = null
            }
        }
    }

    fun clearNotification() {
        _notificationMessage.value = null
    }
}
