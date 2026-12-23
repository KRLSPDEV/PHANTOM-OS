package com.phantom.os

import android.content.Context
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF080811)
private val Panel = Color(0xFF171526)
private val Purple = Color(0xFF9B5CFF)
private val Cyan = Color(0xFF4DEBFF)
private val Muted = Color(0xFFAAA6C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 8, 17)
        window.navigationBarColor = android.graphics.Color.rgb(8, 8, 17)
        setContent { PhantomApp() }
    }
}

private enum class Page { HOME, PHONE, MESSAGES, CONTACTS, CAMERA, GALLERY, PLAY_STORE, BROWSER, CLOCK, FILES, SETTINGS, DEVICE, MUSIC, ABOUT, VULKAN }
private data class AppItem(val name: String, val icon: ImageVector, val page: Page)

@Composable
private fun PhantomApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var quickSettings by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(Purple) }
    BackHandler(locked || page != Page.HOME || quickSettings) {
        if (locked) { /* Keep the lock screen visible. */ }
        else if (quickSettings) quickSettings = false else page = Page.HOME
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Bg, surface = Panel)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17112C), Bg, Color(0xFF080811))))) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().clickable { quickSettings = !quickSettings }.padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(timeNow(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.Wifi, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.BatteryFull, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
                when (page) {
                    Page.HOME -> HomeScreen(accent) { page = it }
                    Page.PHONE -> SimpleScreen("Phone", Icons.Default.Call, "A simulated phone app", accent) { page = Page.HOME }
                    Page.MESSAGES -> SimpleScreen("Messages", Icons.Default.ChatBubble, "Your simulated conversations", accent) { page = Page.HOME }
                    Page.CONTACTS -> SimpleScreen("Contacts", Icons.Default.Contacts, "Your simulated contacts", accent) { page = Page.HOME }
                    Page.CAMERA -> SimpleScreen("Camera", Icons.Default.CameraAlt, "Camera interface preview", accent) { page = Page.HOME }
                    Page.PLAY_STORE -> SimpleScreen("Play Store", Icons.Default.ShoppingBag, "App marketplace preview", accent) { page = Page.HOME }
                    Page.BROWSER -> SimpleScreen("Browser", Icons.Default.Language, "Web browser preview", accent) { page = Page.HOME }
                    Page.CLOCK -> SimpleScreen("Clock", Icons.Default.AccessTime, "Clock and alarms preview", accent) { page = Page.HOME }
                    Page.FILES -> SimpleScreen("Files", Icons.Default.Folder, "Your simulated files", accent) { page = Page.HOME }
                    Page.SETTINGS -> SettingsScreen(accent, { accent = it }) { page = Page.HOME }
                    Page.DEVICE -> DeviceScreen { page = Page.HOME }
                    Page.GALLERY -> SimpleScreen("Gallery", Icons.Default.Photo, "Your simulated photo library", accent) { page = Page.HOME }
                    Page.MUSIC -> SimpleScreen("Music", Icons.Default.MusicNote, "Your sound space", accent) { page = Page.HOME }
                    Page.ABOUT -> SimpleScreen("About PHANTOM OS", Icons.Default.Bolt, "A futuristic phone simulator for Android.", accent) { page = Page.HOME }
                    Page.VULKAN -> VulkanScreen { page = Page.HOME }
                }
            }
            AnimatedVisibility(quickSettings && !locked, enter = fadeIn(), exit = fadeOut()) {
                QuickSettings(accent, { quickSettings = false }) { quickSettings = false; page = Page.SETTINGS }
            }
            if (locked) {
                LockScreen(accent) { locked = false }
            }
            if (!locked) {
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp)
                    .width(108.dp).height(4.dp).background(Color.White.copy(alpha = .8f), CircleShape))
            }
        }
    }
}


@Composable
private fun LockScreen(accent: Color, onUnlock: () -> Unit) {
    val date = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF302052), Color(0xFF100D20), Color(0xFF070710))))
            .clickable { onUnlock() }
            .padding(horizontal = 28.dp, vertical = 34.dp)
    ) {
        Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("PHANTOM", color = Color.White.copy(alpha = .82f), fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
            Spacer(Modifier.height(62.dp))
            Text(timeNow(), color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Light)
            Text(date, color = Color.White.copy(alpha = .82f), fontSize = 15.sp)
        }
        Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LockShortcut(Icons.Default.FlashlightOn, accent)
                LockShortcut(Icons.Default.CameraAlt, accent)
            }
            Spacer(Modifier.height(28.dp))
            Text("Tap anywhere to unlock", color = Color.White.copy(alpha = .88f), fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Box(Modifier.width(108.dp).height(4.dp).background(Color.White.copy(alpha = .9f), CircleShape))
        }
    }
}

@Composable
private fun LockShortcut(icon: ImageVector, accent: Color) {
    Box(Modifier.size(52.dp).background(Color.White.copy(alpha = .12f), CircleShape),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun HomeScreen(accent: Color, navigate: (Page) -> Unit) {
    var drawerOpen by remember { mutableStateOf(false) }
    var dragDistance by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current
    val battery = remember {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }
    val allApps = listOf(
        AppItem("Phone", Icons.Default.Call, Page.PHONE),
        AppItem("Messages", Icons.Default.ChatBubble, Page.MESSAGES),
        AppItem("Contacts", Icons.Default.Contacts, Page.CONTACTS),
        AppItem("Camera", Icons.Default.CameraAlt, Page.CAMERA),
        AppItem("Gallery", Icons.Default.Photo, Page.GALLERY),
        AppItem("Play Store", Icons.Default.ShoppingBag, Page.PLAY_STORE),
        AppItem("Browser", Icons.Default.Language, Page.BROWSER),
        AppItem("Clock", Icons.Default.AccessTime, Page.CLOCK),
        AppItem("Files", Icons.Default.Folder, Page.FILES),
        AppItem("Settings", Icons.Default.Settings, Page.SETTINGS),
        AppItem("Device", Icons.Default.PhoneAndroid, Page.DEVICE),
        AppItem("Music", Icons.Default.MusicNote, Page.MUSIC),
        AppItem("Vulkan", Icons.Default.Memory, Page.VULKAN),
        AppItem("About", Icons.Default.Bolt, Page.ABOUT)
    )
    val homeApps = allApps.filter { it.page in listOf(Page.CLOCK, Page.CAMERA, Page.GALLERY, Page.FILES, Page.SETTINGS, Page.MUSIC, Page.VULKAN, Page.BROWSER) }

    Box(
        Modifier.fillMaxSize()
            .pointerInput(drawerOpen) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> dragDistance += amount },
                    onDragEnd = {
                        if (dragDistance < -65f) drawerOpen = true
                        if (dragDistance > 65f) drawerOpen = false
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Good day", color = Color.White.copy(alpha = .78f), fontSize = 13.sp)
                    Text("PHANTOM", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Box(Modifier.size(42.dp).background(Color.White.copy(alpha = .10f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xAA281B47)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(timeNow(), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light)
                        Text(SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()),
                            color = Color.White.copy(alpha = .75f), fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("GAMING EDITION", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.BatteryFull, null, tint = accent, modifier = Modifier.size(28.dp))
                        Text("$battery%", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("Battery", color = Muted, fontSize = 10.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xAA171526)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("24 GB", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("SIMULATED RAM", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Column {
                        Text("2 TB", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("SIMULATED STORAGE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Icon(Icons.Default.Memory, null, tint = accent, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Favourites", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Swipe up for all apps", color = Muted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(homeApps) { app -> LauncherIcon(app, accent) { navigate(app.page) } }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC211A35)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    listOf(
                        AppItem("Phone", Icons.Default.Call, Page.PHONE),
                        AppItem("Messages", Icons.Default.ChatBubble, Page.MESSAGES),
                        AppItem("Browser", Icons.Default.Language, Page.BROWSER),
                        AppItem("Camera", Icons.Default.CameraAlt, Page.CAMERA)
                    ).forEach { app ->
                        Box(Modifier.size(52.dp).background(accent.copy(alpha = .18f), RoundedCornerShape(18.dp))
                            .clickable { navigate(app.page) }, contentAlignment = Alignment.Center) {
                            Icon(app.icon, app.name, tint = Color.White, modifier = Modifier.size(25.dp))
                        }
                    }
                }
            }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF211638), Color(0xFF090812))))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("APP DRAWER", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("All apps", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { drawerOpen = false }) {
                        Icon(Icons.Default.Close, "Close app drawer", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allApps) { app -> LauncherIcon(app, accent) { drawerOpen = false; navigate(app.page) } }
                }
                Spacer(Modifier.weight(1f))
                Text("Swipe down to return home", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun LauncherIcon(app: AppItem, accent: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 4.dp)
    ) {
        Box(
            Modifier.size(54.dp)
                .background(Brush.linearGradient(listOf(accent.copy(alpha = .95f), Color(0xFF352354))), RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(app.icon, contentDescription = app.name, tint = Color.White, modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.height(7.dp))
        Text(app.name, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun SettingsScreen(accent: Color, setAccent: (Color) -> Unit, back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        PageHeader("Settings", back)
        Text("PERSONALIZATION", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Accent color", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Choose your system glow", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    listOf(Purple, Cyan, Color(0xFFFF4D9D), Color(0xFF7DFF8A)).forEach { color ->
                        Box(Modifier.size(38.dp).background(color, CircleShape).clickable { setAccent(color) }, contentAlignment = Alignment.Center) {
                            if (color == accent) Icon(Icons.Default.Check, null, tint = Bg)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        SettingRow(Icons.Default.Tune, "Interface", "Gaming glass appearance")
        SettingRow(Icons.Default.Notifications, "Notifications", "Simulator notification panel")
        SettingRow(Icons.Default.Security, "Privacy", "Local simulator settings")
    }
}

@Composable
private fun QuickSettings(accent: Color, onClose: () -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xF20A0914)).clickable { onClose() }.padding(22.dp)) {
        Spacer(Modifier.height(34.dp))
        Text("QUICK CONTROL", color = accent, fontSize = 11.sp, letterSpacing = 3.sp)
        Text(timeNow(), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        listOf("Wi-Fi", "Bluetooth", "Do Not Disturb", "Battery Saver").forEachIndexed { i, name ->
            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp).background(Panel, RoundedCornerShape(16.dp)).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(listOf(Icons.Default.Wifi, Icons.Default.Bluetooth, Icons.Default.DoNotDisturb, Icons.Default.BatterySaver)[i], null, tint = accent)
                Spacer(Modifier.width(14.dp))
                Text(name, color = Color.White, modifier = Modifier.weight(1f))
                Text("SIMULATED", color = Muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = onSettings, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
            Icon(Icons.Default.Settings, null); Spacer(Modifier.width(8.dp)); Text("Open settings")
        }
        Spacer(Modifier.weight(1f))
        Text("Tap anywhere to close", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun DeviceScreen(back: () -> Unit) {
    val context = LocalContext.current
    val battery = remember {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        PageHeader("PHANTOM flagship", back)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xAA281B47)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("VIRTUAL DEVICE PROFILE", color = Purple, fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("PHANTOM X ULTRA", color = Color.White, fontSize = 24.sp,
                    fontWeight = FontWeight.Black)
                Text("Flagship gaming edition • simulated specs", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("24 GB", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("RAM profile", color = Muted, fontSize = 11.sp)
                    }
                    Column {
                        Text("2 TB", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Storage profile", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingRow(Icons.Default.Memory, "Processor", "PHANTOM X1 • 8-core flagship profile")
        SettingRow(Icons.Default.DeveloperBoard, "Graphics", "Immersive GPU profile • Vulkan-ready UI")
        SettingRow(Icons.Default.Smartphone, "Display", "6.9-inch • 144 Hz • AMOLED profile")
        SettingRow(Icons.Default.BatteryChargingFull, "Battery", "6,000 mAh • 120 W charging profile")
        SettingRow(Icons.Default.BatteryFull, "Host battery", "$battery% • actual Android device")
        SettingRow(Icons.Default.Android, "Host Android", "Android ${android.os.Build.VERSION.RELEASE}")
        Spacer(Modifier.height(10.dp))
        Text(
            "These flagship specifications are a virtual profile inside PHANTOM OS. They do not upgrade or change your real phone's RAM, storage, processor, display, battery, or charging speed.",
            color = Muted, fontSize = 11.sp, lineHeight = 16.sp
        )
    }
}

@Composable
private fun SimpleScreen(title: String, icon: ImageVector, description: String, accent: Color, back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        PageHeader(title, back)
        Spacer(Modifier.height(70.dp))
        Icon(icon, null, tint = accent, modifier = Modifier.size(70.dp))
        Spacer(Modifier.height(18.dp))
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted)
        Spacer(Modifier.height(24.dp))
        Text("Coming soon", color = accent, fontSize = 12.sp)
    }
}

@Composable
private fun PageHeader(title: String, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
        Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Purple)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

private fun timeNow(): String = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())


private data class VulkanInfo(
    val supported: Boolean,
    val apiVersion: String,
    val level: String,
    val latestSpec: String
)

private fun readVulkanInfo(context: Context): VulkanInfo {
    val features = context.packageManager.systemAvailableFeatures
    val versionFeature = features.firstOrNull {
        it.name == android.content.pm.PackageManager.FEATURE_VULKAN_HARDWARE_VERSION
    }
    val levelFeature = features.firstOrNull {
        it.name == android.content.pm.PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL
    }
    val encoded = versionFeature?.version ?: 0
    val major = encoded ushr 22
    val minor = (encoded ushr 12) and 0x3ff
    val patch = encoded and 0xfff
    val hasVulkan = versionFeature != null && encoded > 0
    return VulkanInfo(
        supported = hasVulkan,
        apiVersion = if (hasVulkan) "$major.$minor.$patch" else "Not reported",
        level = when (levelFeature?.version) {
            0 -> if (levelFeature != null) "Level 0" else "Not reported"
            1 -> "Level 1"
            else -> if (levelFeature != null) "Level ${levelFeature.version}" else "Not reported"
        },
        latestSpec = "Vulkan 1.4 • specification revision 1.4.372"
    )
}

@Composable
private fun VulkanScreen(back: () -> Unit) {
    val context = LocalContext.current
    val info = remember { readVulkanInfo(context) }
    val status = if (info.supported) "VULKAN AVAILABLE" else "VULKAN NOT REPORTED"
    val statusColor = if (info.supported) Color(0xFF7DFFB2) else Color(0xFFFFB86B)
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        PageHeader("Vulkan graphics", back)
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Memory, null, tint = Purple, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("GPU CAPABILITY", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text(status, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(18.dp))
                SettingRow(Icons.Default.Speed, "Vulkan API", info.apiVersion)
                SettingRow(Icons.Default.Tune, "Hardware level", info.level)
                SettingRow(Icons.Default.Verified, "Latest Khronos specification", info.latestSpec)
                SettingRow(Icons.Default.Android, "Graphics backend", "Android system-managed")
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("HOW GRAPHICS WORK", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "PHANTOM OS uses Android hardware-accelerated rendering for its interface. Android chooses the graphics backend available on your device; it may use Vulkan or another supported backend. The app does not force Vulkan. The latest Vulkan core generation is 1.4; the exact API version shown above is the maximum reported by this device. Newer specification revisions do not automatically mean the phone GPU supports every feature.",
            color = Color.White, fontSize = 13.sp, lineHeight = 20.sp
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "If Vulkan is unavailable or not reported, the simulator keeps using the Android graphics fallback so the interface remains compatible.",
            color = Muted, fontSize = 12.sp, lineHeight = 18.sp
        )
    }
}
