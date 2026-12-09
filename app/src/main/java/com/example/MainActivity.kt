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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.CashoutScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PremiumGoldBrush
import com.example.ui.theme.TextWhite
import com.example.viewmodel.CompanionViewModel

enum class AppTab(val title: String, val icon: ImageVector, val tag: String, val route: String) {
    EARN("Earn", Icons.Default.MonetizationOn, "tab_earn", "earn"),
    CASHOUT("Cashout", Icons.Default.AccountBalanceWallet, "tab_cashout", "cashout"),
    CHAT("Chat", Icons.Default.Chat, "tab_chat", "chat"),
    PROFILE("Profile", Icons.Default.Person, "tab_profile", "profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: CompanionViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.EARN.route

    val userProfile by viewModel.userProfile.collectAsState()

    Scaffold(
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
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Brand Logo
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                ElectricAmethyst,
                                                Color(0xFF6D28D9)
                                            )
                                        )
                                    )
                                    .shadow(6.dp, RoundedCornerShape(10.dp), spotColor = ElectricAmethyst),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PurpleReyn",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = TextWhite,
                                    letterSpacing = 0.2.sp
                                )
                                Text(
                                    text = "PREMIER REWARDS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricAmethyst,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }

                        // Realistic Gold Points Capsule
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
                                Text(
                                    text = "${userProfile.pointsBalance}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldMetallic
                                )
                                Spacer(modifier = Modifier.width(2.dp))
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
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    contentColor = TextWhite
                ) {
                    AppTab.values().forEach { tab ->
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
                    userProfile = userProfile
                )
            }
            composable(AppTab.CASHOUT.route) {
                CashoutScreen(
                    viewModel = viewModel,
                    userProfile = userProfile
                )
            }
            composable(AppTab.CHAT.route) {
                ChatRoomScreen(
                    viewModel = viewModel,
                    userProfile = userProfile
                )
            }
            composable(AppTab.PROFILE.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    userProfile = userProfile
                )
            }
        }
    }
}


