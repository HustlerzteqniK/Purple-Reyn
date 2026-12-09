package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.RewardsRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.models.UiState
import com.example.models.UserAccount
import com.example.ui.components.PushNotificationBanner
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CashoutScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PremiumGoldBrush
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.viewmodel.RewardsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class AppTab(val title: String, val icon: ImageVector, val tag: String, val route: String) {
    EARN("Earn", Icons.Default.MonetizationOn, "tab_earn", "earn"),
    CASHOUT("Withdraw", Icons.Default.AccountBalanceWallet, "tab_cashout", "cashout"),
    CHAT("Concierge", Icons.Default.Chat, "tab_chat", "chat"),
    PROFILE("Profile", Icons.Default.Person, "tab_profile", "profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* authStateFlow updates automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedRewardsApp(user = user)
        }
    }
}

@Composable
fun AuthenticatedRewardsApp(user: FirebaseUser) {
    val viewModel: RewardsViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RewardsViewModel(
                    repository = RewardsRepository(db = db),
                    currentUserId = user.uid,
                    currentUser = user
                )
            }
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.EARN.route

    val userAccountState by viewModel.userAccountState.collectAsStateWithLifecycle()
    val notificationMessage by viewModel.notificationMessage.collectAsStateWithLifecycle()

    val activeAccount = when (val state = userAccountState) {
        is UiState.Success -> state.data
        else -> UserAccount(
            userId = user.uid,
            username = user.displayName ?: "Rewards Member",
            email = user.email ?: "",
            avatarUri = user.photoUrl?.toString(),
            pointsBalance = 0L
        )
    }

    Scaffold(
        containerColor = ObsidianDark,
        topBar = {
            Surface(
                color = ObsidianCard,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                ObsidianBorder.copy(alpha = 0.5f)
                            )
                        ),
                        shape = RectangleShape
                    )
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .shadow(6.dp, RoundedCornerShape(10.dp), spotColor = ElectricAmethyst)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                ElectricAmethyst,
                                                Color(0xFF6D28D9)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = "RewardsHub",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "RewardsHub",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = TextWhite,
                                    letterSpacing = 0.2.sp
                                )
                                Text(
                                    text = "CLOUD SYNCED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricAmethyst,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }

                        // Live Firestore Points Capsule
                        Box(
                            modifier = Modifier
                                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = GoldMetallic.copy(alpha = 0.4f))
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF2B2011),
                                            Color(0xFF191309)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFFFDF70),
                                            Color(0xFFD4AF37),
                                            Color(0xFF8C6615)
                                        )
                                    ),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(PremiumGoldBrush),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = Color(0xFF1E1404),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (userAccountState is UiState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 1.5.dp,
                                        color = GoldMetallic
                                    )
                                } else {
                                    Text(
                                        text = "${activeAccount.pointsBalance}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldMetallic
                                    )
                                }
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "PTS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFE082).copy(alpha = 0.8f),
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    PushNotificationBanner(message = notificationMessage)
                }
            }
        },
        bottomBar = {
            Surface(
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                ObsidianBorder,
                                Color.Transparent
                            )
                        ),
                        shape = RectangleShape
                    )
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    contentColor = TextWhite,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (currentRoute == tab.route) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricAmethyst,
                                selectedTextColor = ElectricAmethyst,
                                unselectedIconColor = Color(0xFF94A3B8),
                                unselectedTextColor = Color(0xFF94A3B8),
                                indicatorColor = ObsidianElevated
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (val state = userAccountState) {
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Unable to sync cloud wallet",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(
                            text = state.message,
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            else -> {
                NavHost(
                    navController = navController,
                    startDestination = AppTab.EARN.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(AppTab.EARN.route) {
                        EarnScreen(
                            viewModel = viewModel,
                            userAccount = activeAccount
                        )
                    }
                    composable(AppTab.CASHOUT.route) {
                        CashoutScreen(
                            viewModel = viewModel,
                            userAccount = activeAccount
                        )
                    }
                    composable(AppTab.CHAT.route) {
                        ChatRoomScreen(
                            viewModel = viewModel,
                            userAccount = activeAccount
                        )
                    }
                    composable(AppTab.PROFILE.route) {
                        ProfileScreen(
                            viewModel = viewModel,
                            userAccount = activeAccount
                        )
                    }
                }
            }
        }
    }
}
