package com.aitradingbotmobile

import android.os.Bundle
import ai.tradingbot.mobile.data.ApiConfiguration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF090D18)
private val Panel = Color(0xFF141C2B)
private val Muted = Color(0xFF8B97AA)
private val Green = Color(0xFF29D391)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TradingBotApp() }
    }
}

private enum class Tab(val label: String) {
    Home("Home"), Bots("Bots"), Accounts("Accounts"), History("History"), Settings("Settings")
}

@Composable
private fun TradingBotApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    val apiConfigured = remember { ApiConfiguration.from(BuildConfig.API_BASE_URL).isConfigured }
    MaterialTheme(colorScheme = darkColorScheme(background = Navy, surface = Panel, primary = Green)) {
        Scaffold(containerColor = Navy, bottomBar = {
            NavigationBar(containerColor = Panel) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = {
                            Icon(when (tab) {
                                Tab.Home -> Icons.Default.Home
                                Tab.Bots -> Icons.Default.Bolt
                                Tab.Accounts -> Icons.Default.AccountBalanceWallet
                                Tab.History -> Icons.Default.History
                                Tab.Settings -> Icons.Default.Settings
                            }, contentDescription = tab.label)
                        },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            indicatorColor = Green.copy(alpha = .12f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }) { padding ->
            when (selected) {
                Tab.Home -> HomeScreen(apiConfigured, Modifier.padding(padding))
                Tab.Bots -> BotsScreen(apiConfigured, Modifier.padding(padding))
                Tab.Accounts -> AccountsScreen(Modifier.padding(padding))
                Tab.History -> HistoryScreen(Modifier.padding(padding))
                Tab.Settings -> SettingsScreen(apiConfigured, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(apiConfigured: Boolean, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 26.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("AI TRADING BOT", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Trading overview", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BOT STATUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Not connected", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("The app will display server-confirmed bot state after account authentication.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            MetricCard(
                "API configuration",
                if (apiConfigured) "Configured" else "Not configured",
                if (apiConfigured) "HTTPS endpoint supplied; reachability not yet verified"
                else "Supply -PAPI_BASE_URL=https://your-api-host/"
            )
        }
        item { MetricCard("Open positions", "—", "Waiting for authenticated broker data") }
        item { MetricCard("Account equity", "—", "Waiting for authenticated broker data") }
        item { MetricCard("Today's P/L", "—", "Waiting for authenticated performance data") }
        item {
            Text("Connected services in original client", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("OANDA")
                Tag("MetaTrader 5")
                Tag("Firebase")
            }
        }
        item {
            Text(
                "Forex and CFDs involve significant risk of loss. Past performance does not guarantee future results.",
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun BotsScreen(apiConfigured: Boolean, modifier: Modifier = Modifier) {
    Page(modifier) {
        PageTitle("Trading bots", "Create, configure and monitor automated strategies.")
        InfoCard("Create & Edit Bot", "The original client exposes bot creation, bot configuration, limits and lifecycle controls.")
        InfoCard("Bot lifecycle", "Start, stop and emergency-stop operations are identified in the original client.")
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) { Text("Create bot", color = Navy, fontWeight = FontWeight.Bold) }
        Text(
            if (apiConfigured) "Account authentication and server contract verification are required before bot controls can be enabled."
            else "Configure the authorised HTTPS API endpoint and authenticate an account before bot controls can be enabled.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AccountsScreen(modifier: Modifier = Modifier) {
    Page(modifier) {
        PageTitle("Trading accounts", "Broker connections and account environments.")
        InfoCard("OANDA", "The original mobile client includes OANDA cloud account, account-summary, enrollment and practice-environment routes.")
        InfoCard("MetaTrader 5", "The original client includes MT5 account management and mode-switching routes. Its client text directs MT5 setup through the Windows desktop client.")
        InfoCard("Broker switching", "The original app requires removing the currently linked broker before switching. Its client text also references a maximum of three broker changes.")
        Text("No broker credentials are requested or stored by this reconstruction until the original authentication and account-linking contracts are verified.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun HistoryScreen(modifier: Modifier = Modifier) {
    Page(modifier) {
        PageTitle("Positions & history", "Review active positions and previously closed trades.")
        InfoCard("Open positions", "The original client exposes a positions feed and position-manager status/cache routes.")
        InfoCard("Closed trades", "The original client exposes a closed-trades history route.")
        InfoCard("Position management", "A close-position operation is present in the client bundle. It will require verified account scoping and confirmation safeguards before activation.")
    }
}

@Composable
private fun SettingsScreen(apiConfigured: Boolean, modifier: Modifier = Modifier) {
    Page(modifier) {
        PageTitle("Settings", "Account, security, notifications and subscription.")
        InfoCard("Security", "The original client includes biometric login and biometric-token flows. This app includes Android Keystore token-storage plumbing.")
        InfoCard("Notifications", "The original client exposes notification preferences and Firebase device registration.")
        InfoCard("Subscription", "The original client exposes current subscription, entitlements, trial status, payment methods and invoice routes.")
        InfoCard("API connection", if (apiConfigured) "An HTTPS API base URL is configured. Authentication and endpoint reachability have not been established." else "No API base URL has been configured.")
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, note: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(note, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun Tag(text: String) {
    Surface(color = Panel, shape = RoundedCornerShape(9.dp)) {
        Text(text, color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
