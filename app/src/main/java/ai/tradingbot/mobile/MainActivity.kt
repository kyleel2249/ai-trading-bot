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

private enum class Tab(val label: String) { Home("Home"), Bots("Bots"), Accounts("Accounts"), History("History"), Settings("Settings") }

@Composable
private fun TradingBotApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    var previewRunning by remember { mutableStateOf(false) }
    val apiConfigured = remember { ApiConfiguration.from(BuildConfig.API_BASE_URL).isConfigured }
    MaterialTheme(colorScheme = darkColorScheme(background = Navy, surface = Panel, primary = Green)) {
        Scaffold(containerColor = Navy, bottomBar = {
            NavigationBar(containerColor = Panel) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(selected = selected == tab, onClick = { selected = tab },
                        icon = { Icon(when (tab) {
                            Tab.Home -> Icons.Default.Home
                            Tab.Bots -> Icons.Default.Bolt
                            Tab.Accounts -> Icons.Default.AccountBalanceWallet
                            Tab.History -> Icons.Default.History
                            Tab.Settings -> Icons.Default.Settings
                        }, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, selectedTextColor = Green,
                            indicatorColor = Green.copy(alpha = .12f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            when (selected) {
                Tab.Home -> HomeScreen(previewRunning, { previewRunning = it }, apiConfigured, Modifier.padding(padding))
                Tab.Bots -> PlaceholderScreen("Trading bots", "Bot creation, strategy configuration and lifecycle controls will be implemented after API behaviour is verified.", Modifier.padding(padding))
                Tab.Accounts -> PlaceholderScreen("Trading accounts", "OANDA and MT5 account linking and environment selection.", Modifier.padding(padding))
                Tab.History -> PlaceholderScreen("Trading history", "Closed trades, positions, performance statistics and filters.", Modifier.padding(padding))
                Tab.Settings -> PlaceholderScreen("Settings", "Profile, notifications, security, subscription and preferences.", Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun HomeScreen(running: Boolean, onRunningChange: (Boolean) -> Unit, apiConfigured: Boolean, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 26.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("AI TRADING BOT", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Trading overview", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("BOT STATUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (running) "Running" else "Stopped", color = if (running) Green else Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = (if (running) Green else Muted).copy(alpha = .14f), shape = RoundedCornerShape(50)) {
                            Text(if (running) "ACTIVE" else "INACTIVE", color = if (running) Green else Muted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Local UI preview only. No trading commands are sent.", color = Muted, fontSize = 12.sp)
                    Button(onClick = { onRunningChange(!running) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFFB94B55) else Green), shape = RoundedCornerShape(12.dp)) {
                        Text(if (running) "Stop preview" else "Start preview", color = Navy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { MetricCard("API configuration", if (apiConfigured) "Configured" else "Not configured", if (apiConfigured) "HTTPS endpoint supplied; connection not yet verified" else "Set -PAPI_BASE_URL=https://your-api-host/") }
        item { MetricCard("Open positions", "—", "Broker data not connected") }
        item { MetricCard("Account equity", "—", "Broker data not connected") }
        item { MetricCard("Today's P/L", "—", "Performance data not connected") }
        item {
            Text("Integrations identified in source APK", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Tag("OANDA"); Tag("MetaTrader 5"); Tag("WebSocket") }
        }
        item { Text("Live execution remains disabled until broker contracts and risk controls are verified.", color = Muted, fontSize = 11.sp) }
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
    Surface(color = Panel, shape = RoundedCornerShape(9.dp)) { Text(text, color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
        Text("Implementation follows the reverse-engineering evidence in /docs.", color = Green, fontSize = 12.sp)
    }
}
