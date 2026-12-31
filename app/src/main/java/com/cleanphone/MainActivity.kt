package com.cleanphone

import android.app.AppOpsManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Black = Color(0xFF000000)
private val Panel = Color(0xFF101010)
private val White = Color(0xFFF5F5F5)
private val Muted = Color(0xFF858585)

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CleanPhoneApp() }
    }
}

@Composable
private fun CleanPhoneApp() {
    val context = LocalContext.current
    var screen by remember { mutableStateOf("home") }
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var query by remember { mutableStateOf("") }
    var defaultHome by remember { mutableStateOf(isDefaultHome(context)) }

    fun refreshApps() {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        apps = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val pkg = info.activityInfo.packageName
                if (pkg == context.packageName) null else LaunchableApp(info.loadLabel(pm).toString(), pkg)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        defaultHome = isDefaultHome(context)
    }

    fun requestHomeRole() {
        val roleManager = context.getSystemService(RoleManager::class.java)
        val intent = if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
            roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } else {
            Intent("android.settings.HOME_SETTINGS")
        }
        homeRoleLauncher.launch(intent)
    }

    BackHandler(enabled = screen != "home") {
        screen = "home"
        query = ""
    }

    LaunchedEffect(Unit) { refreshApps() }
    LaunchedEffect(screen) {
        if (screen == "setup") defaultHome = isDefaultHome(context)
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Black) {
            Box(
                Modifier.fillMaxSize()
                    .background(Black)
                    .safeDrawingPadding()
            ) {
                when (screen) {
                    "apps" -> AppDrawer(
                        apps.filter { it.label.contains(query, true) || it.packageName.contains(query, true) },
                        query, { query = it }, {
                            screen = "home"
                            query = ""
                        }, { pkg ->
                            context.packageManager.getLaunchIntentForPackage(pkg)?.let(context::startActivity)
                        }
                    )
                    "setup" -> SetupScreen(
                        hasUsageAccess(context), defaultHome, { screen = "home" },
                        { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        { requestHomeRole() },
                        { refreshApps() }
                    )
                    else -> HomeScreen(
                        { query = ""; screen = "apps" }, { screen = "setup" }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onApps: () -> Unit, onSetup: () -> Unit) {
    val context = LocalContext.current
    val now = remember { LocalDateTime.now() }
    Column(
        Modifier.fillMaxSize().background(Black).padding(horizontal = 26.dp, vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text(now.format(DateTimeFormatter.ofPattern("h:mm")), color = White, fontSize = 78.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
        Text(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), color = Muted, fontSize = 14.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(48.dp))
        Text("BE HERE.", color = Color.LightGray, fontSize = 12.sp, letterSpacing = 4.sp)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeTile("Phone") { launchFirst(context, "com.samsung.android.dialer", "com.google.android.dialer") }
            HomeTile("Messages") { launchFirst(context, "com.samsung.android.messaging", "com.google.android.apps.messaging") }
            HomeTile("Camera") { launchFirst(context, "com.sec.android.app.camera") }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeTile("Calendar") { launchFirst(context, "com.samsung.android.calendar", "com.google.android.calendar") }
            HomeTile("Maps") { launchFirst(context, "com.google.android.apps.maps") }
            HomeTile("All apps") { onApps() }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("CLEANYOURPHONE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
            Text("SETUP  ↗", color = White, fontSize = 11.sp, modifier = Modifier.clickable { onSetup() }.padding(8.dp), letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun HomeTile(label: String, onClick: () -> Unit) {
    Box(Modifier.size(width = 96.dp, height = 58.dp).background(Panel, RoundedCornerShape(18.dp)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = White, fontSize = 13.sp)
    }
}

@Composable
private fun AppDrawer(apps: List<LaunchableApp>, query: String, onQuery: (String) -> Unit, onBack: () -> Unit, onLaunch: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Black).padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ArrowBack, "Back", tint = White, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("Applications", color = White, fontSize = 24.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
            placeholder = { Text("Find an app", color = Muted) }
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(apps, key = { it.packageName }) { app ->
                Row(Modifier.fillMaxWidth().clickable { onLaunch(app.packageName) }.padding(vertical = 13.dp, horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(app.label, color = White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Text("OPEN", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun SetupScreen(usageGranted: Boolean, isDefaultHome: Boolean, onBack: () -> Unit, onUsage: () -> Unit, onSetHome: () -> Unit, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Black).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ArrowBack, "Back", tint = White, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("Setup", color = White, fontSize = 24.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(26.dp))
        Text("Make it yours.", color = White, fontSize = 30.sp, fontWeight = FontWeight.Light)
        Text("A few Android settings unlock more considered focus tools.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        SetupCard("Usage access", if (usageGranted) "GRANTED" else "NOT ENABLED", "Lets a future usage-insights feature read app activity. This does not block apps.", onUsage)
        Spacer(Modifier.height(12.dp))
        SetupCard(
            "Default Home app",
            if (isDefaultHome) "ACTIVE" else "NOT SET",
            if (isDefaultHome) "CleanYourPhone is your current Home app." else "Choose CleanYourPhone in Android's Home app picker.",
            onSetHome
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)) { Text("Refresh installed apps") }
        Spacer(Modifier.height(20.dp))
        Text("Private by design · No account · No cloud telemetry", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SetupCard(title: String, status: String, detail: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = White, fontWeight = FontWeight.Medium)
            Text(status, color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(7.dp))
        Text(detail, color = Muted, fontSize = 12.sp)
    }
}

private fun isDefaultHome(context: Context): Boolean {
    val roleManager = context.getSystemService(RoleManager::class.java)
    return roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true &&
        roleManager.isRoleHeld(RoleManager.ROLE_HOME)
}

private fun hasUsageAccess(context: Context): Boolean {
    val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    return ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
}

private fun launchFirst(context: Context, vararg packages: String) {
    packages.firstNotNullOfOrNull { context.packageManager.getLaunchIntentForPackage(it) }?.let(context::startActivity)
}
