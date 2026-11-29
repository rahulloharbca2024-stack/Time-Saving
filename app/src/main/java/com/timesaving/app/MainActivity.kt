package com.timesaving.app

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class TrackedApp(val name: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TimeSavingHome() }
    }
}

@Composable
fun TimeSavingHome() {
    val context = LocalContext.current
    var strict by remember { mutableStateOf(TimeLimits.isStrict(context)) }
    var refresh by remember { mutableIntStateOf(0) }
    val apps = remember {
        listOf(
            TrackedApp("Instagram", "com.instagram.android"),
            TrackedApp("YouTube", "com.google.android.youtube"),
            TrackedApp("Facebook", "com.facebook.katana"),
            TrackedApp("WhatsApp", "com.whatsapp"),
            TrackedApp("Chrome", "com.android.chrome"),
            TrackedApp("Games (add individually)", "com.example.game")
        )
    }
    val usageGranted = remember(refresh) {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
    }
    val accessibilityEnabled = remember(refresh) {
        try {
            Settings.Secure.getInt(context.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED) == 1
        } catch (_: Exception) { false }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF167D8D))) {
        Scaffold { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Time Saving", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text("Save your time. Focus on your goals.")
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Setup", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("1. Allow usage access to measure app time.")
                            Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) { Text(if (usageGranted) "Usage access settings" else "Grant usage access") }
                            Text("2. Enable the Time Saving accessibility service to detect limited apps.")
                            Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Open accessibility settings") }
                            Text("Permissions are controlled by Android; the app cannot enable them silently.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Card {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Blocking mode", fontWeight = FontWeight.Bold)
                                Text(if (strict) "Strict: show focus screen at limit" else "Warning: show reminder at limit")
                            }
                            Switch(checked = strict, onCheckedChange = {
                                strict = it
                                TimeLimits.setMode(context, it)
                            })
                        }
                    }
                }
                item { Text("App limits", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                items(apps) { app ->
                    var minutes by remember { mutableIntStateOf(TimeLimits.getLimit(context, app.packageName).let { if (it == 0) 30 else it }) }
                    val used = if (usageGranted) UsageReader.minutesToday(context, app.packageName) else 0L
                    Card {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(app.name, fontWeight = FontWeight.SemiBold)
                            Text("Used today: ${used} min · Limit: ${minutes} min")
                            Slider(value = minutes.toFloat(), onValueChange = { minutes = it.toInt() }, valueRange = 5f..180f, steps = 34)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$minutes minutes", modifier = Modifier.weight(1f))
                                Button(onClick = { TimeLimits.setLimit(context, app.packageName, minutes); refresh++ }) { Text("Save limit") }
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) { Text("Refresh usage") }
                    Text("MVP note: add installed-app discovery, per-app custom schedules, exemptions and device-specific testing before release.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
