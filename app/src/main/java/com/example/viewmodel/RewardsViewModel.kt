package com.example.viewmodel

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RewardsRepository
import com.example.models.ConciergeChatMessage
import com.example.models.GiftCardOption
import com.example.models.PartnerActivityRecord
import com.example.models.PartnerEarningPlatform
import com.example.models.UiState
import com.example.models.UserAccount
import com.example.models.WithdrawalRecord
import com.example.ui.theme.BitcoinOrange
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.VividCyan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "RewardsViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val STOP_TIMEOUT_MILLIS = 5000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class RewardsViewModel(
    private val repository: RewardsRepository,
    private val currentUserId: String,
    currentUser: FirebaseUser?
) : ViewModel() {

    private val conciergeSystemInstruction = content {
        text(
            "You are the RewardsHub Concierge inside the PurpleReyn Android app. " +
                "Help users earn points legitimately through verified partner platforms " +
                "(TimeBucks, Earnably, 2Captcha, Wealthy Affiliate, CryptoTab Browser, CPX Research, BitLabs) " +
                "and redeem points (1,000 PTS = \$1.00 USD) for PayPal (\$10.00 min), Bitcoin BTC (\$10.00 min), " +
                "or digital gift cards (Amazon, Visa, Google Play). " +
                "Never invent promo codes, voucher generators, admin credentials, or unauthorized workarounds. " +
                "Keep answers concise, helpful, and accurate."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = conciergeSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    val userAccountState: StateFlow<UiState<UserAccount>> = repository.observeUserAccount(currentUserId)
        .map<UserAccount?, UiState<UserAccount>> { account ->
            if (account != null) UiState.Success(account) else UiState.Loading
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user account", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load account"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRecord>>> = repository.observeWithdrawals(currentUserId)
        .map<List<WithdrawalRecord>, UiState<List<WithdrawalRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing withdrawals", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load withdrawal history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val partnerActivitiesState: StateFlow<UiState<List<PartnerActivityRecord>>> =
        repository.observePartnerActivities(currentUserId)
            .map<List<PartnerActivityRecord>, UiState<List<PartnerActivityRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing partner activities", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load partner history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val chatMessagesState: StateFlow<UiState<List<ConciergeChatMessage>>> =
        repository.observeChatMessages(currentUserId)
            .map<List<ConciergeChatMessage>, UiState<List<ConciergeChatMessage>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing chat messages", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load concierge messages"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    val partnerPlatforms: List<PartnerEarningPlatform> = listOf(
        PartnerEarningPlatform(
            id = "timebucks",
            name = "TimeBucks",
            domain = "timebucks.com",
            url = "https://timebucks.com/",
            category = "Surveys",
            description = "Surveys, daily tasks, content clicks & micro-jobs",
            rewardEstimate = "Up to 5,000 pts",
            accentColor = VividCyan,
            icon = Icons.Default.Poll
        ),
        PartnerEarningPlatform(
            id = "earnably",
            name = "Earnably",
            domain = "earnably.com",
            url = "https://earnably.com/",
            category = "Surveys",
            description = "High-paying survey walls, videos & instant payouts",
            rewardEstimate = "Up to 4,500 pts",
            accentColor = EmeraldCash,
            icon = Icons.Default.MonetizationOn
        ),
        PartnerEarningPlatform(
            id = "2captcha",
            name = "2Captcha",
            domain = "2captcha.com",
            url = "https://2captcha.com/",
            category = "Microtasks",
            description = "Human verification tasks with instant worker balance",
            rewardEstimate = "Microtask Pay",
            accentColor = GoldMetallic,
            icon = Icons.Default.WorkOutline
        ),
        PartnerEarningPlatform(
            id = "wealthy_affiliate",
            name = "Wealthy Affiliate",
            domain = "wealthyaffiliate.com",
            url = "https://www.wealthyaffiliate.com/",
            category = "Affiliate",
            description = "Affiliate marketing platform & recurring referral income",
            rewardEstimate = "Affiliate Commissions",
            accentColor = ElectricAmethyst,
            icon = Icons.Default.Public
        ),
        PartnerEarningPlatform(
            id = "cryptotab",
            name = "CryptoTab Browser",
            domain = "cryptobrowser.site",
            url = "https://cryptobrowser.site/",
            category = "Browser Rewards",
            description = "Official CryptoTab Browser portal & affiliate rewards",
            rewardEstimate = "BTC Referral Hub",
            accentColor = BitcoinOrange,
            icon = Icons.Default.CurrencyBitcoin
        ),
        PartnerEarningPlatform(
            id = "cpx_research",
            name = "CPX Research",
            domain = "cpx-research.com",
            url = "https://www.cpx-research.com/",
            category = "Surveys",
            description = "Verified demographic market research survey wall",
            rewardEstimate = "Up to 10,000 pts",
            accentColor = Color(0xFF38BDF8),
            icon = Icons.Default.Language
        )
    )

    val giftCardOptions: List<GiftCardOption> = listOf(
        GiftCardOption(
            id = "amazon_1",
            methodName = "Amazon Digital Gift Card",
            subtitle = "Digital e-gift code delivered to your email",
            minPoints = 1000L,
            usdValue = 1.00,
            accentColor = Color(0xFFFF9900),
            icon = Icons.Default.CardGiftcard
        ),
        GiftCardOption(
            id = "visa_5",
            methodName = "Visa Virtual Card",
            subtitle = "Prepaid virtual Visa usable online worldwide",
            minPoints = 5000L,
            usdValue = 5.00,
            accentColor = Color(0xFF3B82F6),
            icon = Icons.Default.Payment
        ),
        GiftCardOption(
            id = "gplay_5",
            methodName = "Google Play Gift Card",
            subtitle = "Redeemable for apps, games, and subscriptions",
            minPoints = 5000L,
            usdValue = 5.00,
            accentColor = EmeraldCash,
            icon = Icons.Default.CardGiftcard
        )
    )

    init {
        if (currentUser != null) {
            viewModelScope.launch {
                val result = repository.ensureUserAccount(currentUser)
                result.onFailure { err ->
                    showNotification(err.localizedMessage ?: "Failed to sync account profile.")
                }
            }
        }
    }

    fun launchPartnerPlatform(
        platform: PartnerEarningPlatform,
        accountEmail: String,
        onOpenUrl: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.logPartnerVisit(
                userId = currentUserId,
                platform = platform,
                accountEmail = accountEmail,
                checkInBonusPoints = 25L
            )
            result.onSuccess {
                showNotification("Opening ${platform.name} (${platform.domain}) • +25 PTS check-in logged")
            }.onFailure { err ->
                showNotification(err.localizedMessage ?: "Opening ${platform.name}")
            }
            onOpenUrl(platform.url)
        }
    }

    fun launchRandomWebSurvey(accountEmail: String, onOpenUrl: (String) -> Unit) {
        val randomPlatform = partnerPlatforms.random()
        launchPartnerPlatform(
            platform = randomPlatform.copy(category = "Web Redirect"),
            accountEmail = accountEmail,
            onOpenUrl = onOpenUrl
        )
    }

    fun submitWithdrawal(
        amountUsd: Double,
        method: String,
        category: String,
        destination: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.submitWithdrawal(
                userId = currentUserId,
                amountUsd = amountUsd,
                method = method,
                category = category,
                destination = destination
            )
            result.onSuccess { record ->
                showNotification(
                    "Withdrawal request (${record.referenceCode}) for \$${String.format("%.2f", record.amountUsd)} via ${record.method} saved."
                )
                onComplete(true)
            }.onFailure { err ->
                showNotification(err.localizedMessage ?: "Withdrawal could not be submitted.")
                onComplete(false)
            }
        }
    }

    fun updateProfile(username: String, avatarUri: String?) {
        viewModelScope.launch {
            val result = repository.updateProfile(currentUserId, username, avatarUri)
            result.onSuccess {
                showNotification("Profile updated in Cloud Firestore.")
            }.onFailure { err ->
                showNotification(err.localizedMessage ?: "Failed to update profile.")
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendConciergeMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isAiGenerating.value) return

        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isAiGenerating.value = true
            _streamingReply.value = ""

            val saveUserResult = repository.saveChatMessage(currentUserId, "user", trimmed)
            if (saveUserResult.isFailure) {
                _isAiGenerating.value = false
                _streamingReply.value = null
                _aiErrorMessage.value = saveUserResult.exceptionOrNull()?.localizedMessage
                    ?: "Failed to save message."
                return@launch
            }

            try {
                val existingMessages = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()
                val history: List<Content> = existingMessages.takeLast(12).map { msg ->
                    val role = if (msg.senderRole == "user") "user" else "model"
                    content(role) { text(msg.text) }
                }

                val accountContext = (userAccountState.value as? UiState.Success)?.data
                val promptWithContext = if (accountContext != null) {
                    "[User Context: ${accountContext.pointsBalance} PTS (\$${String.format("%.2f", accountContext.pointsBalance / 1000.0)} USD), Tier: ${accountContext.vipTier}]\n$trimmed"
                } else {
                    trimmed
                }

                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = history)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(promptWithContext).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _streamingReply.value = buffer.toString()
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    repository.saveChatMessage(currentUserId, "assistant", replyText)
                } else {
                    _aiErrorMessage.value = "Concierge returned an empty response."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI concierge timed out after fallback attempt", e)
                _aiErrorMessage.value = "Concierge timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI concierge failed", e)
                _aiErrorMessage.value = e.localizedMessage ?: "Concierge request failed."
            } finally {
                _isAiGenerating.value = false
                _streamingReply.value = null
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory(currentUserId)
                .onSuccess { showNotification("Chat history cleared.") }
                .onFailure { err -> showNotification(err.localizedMessage ?: "Failed to clear chat.") }
        }
    }

    fun showNotification(msg: String) {
        _notificationMessage.value = msg
        viewModelScope.launch {
            delay(3500)
            if (_notificationMessage.value == msg) {
                _notificationMessage.value = null
            }
        }
    }

    fun clearNotification() {
        _notificationMessage.value = null
    }
}
