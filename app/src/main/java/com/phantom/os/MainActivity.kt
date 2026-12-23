package com.phantom.os

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Bundle
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.content.IntentFilter
import android.widget.ImageView
import android.graphics.drawable.Drawable
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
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

private enum class Page { HOME, PHONE, MESSAGES, CONTACTS, CAMERA, GALLERY, PLAY_STORE, BROWSER, CLOCK, FILES, SETTINGS, DEVICE, MUSIC, ABOUT, VULKAN, WALLPAPER, GOOGLE, GMAIL, MAPS, YOUTUBE, PHOTOS, DRIVE }
private data class AppItem(val name: String, val icon: ImageVector, val page: Page, val packageNames: List<String> = emptyList())
private data class InstalledLauncherApp(val label: String, val packageName: String, val className: String, val icon: Drawable, val category: Int)

@Composable
private fun PhantomApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var quickSettings by remember { mutableStateOf(false) }
    var gamePanelOpen by remember { mutableStateOf(false) }
    var gameMode by remember { mutableStateOf("Normal") }
    var floatingWindow by remember { mutableStateOf<String?>(null) }
    var locked by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(Purple) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("phantom_wallpapers", Context.MODE_PRIVATE) }
    var wallpaperId by remember { mutableIntStateOf(prefs.getInt("selected_id", 0)) }
    var importedWallpaper by remember { mutableStateOf(prefs.getString("imported_uri", null)) }
    val importWallpaper = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            importedWallpaper = uri.toString()
            prefs.edit().putString("imported_uri", uri.toString()).putInt("selected_id", -1).apply()
            wallpaperId = -1
        }
    }
    BackHandler(locked || page != Page.HOME || quickSettings || gamePanelOpen || floatingWindow != null) {
        if (locked) { /* Keep the lock screen visible. */ }
        else if (floatingWindow != null) floatingWindow = null else if (gamePanelOpen) gamePanelOpen = false else if (quickSettings) quickSettings = false else page = Page.HOME
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Bg, surface = Panel)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17112C), Bg, Color(0xFF080811))))) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().clickable { quickSettings = !quickSettings }.padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(rememberLiveTime(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    SystemStatusIndicators()
                }
                when (page) {
                    Page.HOME -> HomeScreen(accent) { page = it }
                    Page.PHONE -> SimpleScreen("Phone", Icons.Default.Call, "A simulated phone app", accent) { page = Page.HOME }
                    Page.MESSAGES -> SimpleScreen("Messages", Icons.Default.ChatBubble, "Your simulated conversations", accent) { page = Page.HOME }
                    Page.CONTACTS -> SimpleScreen("Contacts", Icons.Default.Contacts, "Your simulated contacts", accent) { page = Page.HOME }
                    Page.CAMERA -> SimpleScreen("Camera", Icons.Default.CameraAlt, "Camera interface preview", accent) { page = Page.HOME }
                    Page.PLAY_STORE -> SimpleScreen("Play Store", Icons.Default.ShoppingBag, "App marketplace preview", accent) { page = Page.HOME }
                    Page.BROWSER -> SimpleScreen("Browser", Icons.Default.Language, "Web browser preview", accent) { page = Page.HOME }
                    Page.GOOGLE -> ExternalAppScreen("Google", Icons.Default.Search, "Search the web with Google.", "https://www.google.com", accent) { page = Page.HOME }
                    Page.GMAIL -> ExternalAppScreen("Gmail", Icons.Default.Email, "Open your Gmail inbox.", "https://mail.google.com", accent) { page = Page.HOME }
                    Page.MAPS -> ExternalAppScreen("Maps", Icons.Default.Map, "Explore maps and directions.", "geo:0,0?q=", accent) { page = Page.HOME }
                    Page.YOUTUBE -> ExternalAppScreen("YouTube", Icons.Default.SmartDisplay, "Watch videos on YouTube.", "https://www.youtube.com", accent) { page = Page.HOME }
                    Page.PHOTOS -> ExternalAppScreen("Google Photos", Icons.Default.PhotoLibrary, "Open your Google Photos library.", "https://photos.google.com", accent) { page = Page.HOME }
                    Page.DRIVE -> ExternalAppScreen("Google Drive", Icons.Default.Cloud, "Open your Google Drive files.", "https://drive.google.com", accent) { page = Page.HOME }
                    Page.CLOCK -> SimpleScreen("Clock", Icons.Default.AccessTime, "Clock and alarms preview", accent) { page = Page.HOME }
                    Page.FILES -> SimpleScreen("Files", Icons.Default.Folder, "Your simulated files", accent) { page = Page.HOME }
                    Page.SETTINGS -> SettingsScreen(accent, { accent = it }) { page = Page.HOME }
                    Page.DEVICE -> DeviceScreen { page = Page.HOME }
                    Page.GALLERY -> SimpleScreen("Gallery", Icons.Default.Photo, "Your simulated photo library", accent) { page = Page.HOME }
                    Page.MUSIC -> SimpleScreen("Music", Icons.Default.MusicNote, "Your sound space", accent) { page = Page.HOME }
                    Page.ABOUT -> SimpleScreen("About PHANTOM OS", Icons.Default.Bolt, "A futuristic phone simulator for Android.", accent) { page = Page.HOME }
                    Page.VULKAN -> VulkanScreen { page = Page.HOME }
                    Page.WALLPAPER -> WallpaperScreen(
                        selectedId = wallpaperId,
                        importedUri = importedWallpaper,
                        onSelect = { id -> wallpaperId = id; prefs.edit().putInt("selected_id", id).apply() },
                        onImport = { importWallpaper.launch(arrayOf("image/*")) },
                        onBack = { page = Page.HOME }
                    )
                }
            }
            AnimatedVisibility(quickSettings && !locked, enter = fadeIn(), exit = fadeOut()) {
                QuickSettings(accent, { quickSettings = false }) { quickSettings = false; page = Page.SETTINGS }
            }
            if (locked) {
                LockScreen(accent, wallpaperId, importedWallpaper) { locked = false }
            }
            if (!locked) {
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp)
                    .width(108.dp).height(4.dp).background(Color.White.copy(alpha = .8f), CircleShape))
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) {
                    IconButton(onClick = { gamePanelOpen = !gamePanelOpen; floatingWindow = null },
                        modifier = Modifier.size(44.dp).background(Color(0xDD281B47), CircleShape)) {
                        Icon(Icons.Default.SportsEsports, "Game assistant", tint = Color.White)
                    }
                }
            }
            AnimatedVisibility(gamePanelOpen && !locked, enter = fadeIn(), exit = fadeOut()) {
                GameAssistantPanel(gameMode, { gameMode = it }, { floatingWindow = it }, { gamePanelOpen = false })
            }
            if (floatingWindow != null && !locked) {
                FloatingMiniWindow(floatingWindow!!, { floatingWindow = null })
            }
        }
    }
}


@Composable
private fun LockScreen(accent: Color, wallpaperId: Int, importedUri: String?, onUnlock: () -> Unit) {
    val date = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }
    Box(Modifier.fillMaxSize().clickable { onUnlock() }) {
        if (wallpaperId == -1 && importedUri != null) {
            AndroidView(
                factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
                update = { it.setImageURI(Uri.parse(importedUri)) },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            WallpaperArtwork(wallpaperId.coerceIn(0, wallpaperPresets.lastIndex), Modifier.fillMaxSize())
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .08f), Color.Black.copy(alpha = .08f), Color.Black.copy(alpha = .48f)))))
        Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 34.dp)) {
          Column(Modifier.align(Alignment.CenterHorizontally), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { SystemStatusIndicators() }
            Spacer(Modifier.height(12.dp))
            Text("PHANTOM", color = Color.White.copy(alpha = .82f), fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
            Spacer(Modifier.height(62.dp))
            Text(rememberLiveTime(), color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Light)
            Text(date, color = Color.White.copy(alpha = .82f), fontSize = 15.sp)
          }
          Spacer(Modifier.weight(1f))
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
        AppItem("Phone", Icons.Default.Call, Page.PHONE, listOf("com.google.android.dialer", "com.android.dialer", "com.vivo.dialer")),
        AppItem("Messages", Icons.Default.ChatBubble, Page.MESSAGES, listOf("com.google.android.apps.messaging", "com.android.messaging", "com.vivo.messaging")),
        AppItem("Contacts", Icons.Default.Contacts, Page.CONTACTS, listOf("com.google.android.contacts", "com.android.contacts", "com.vivo.contacts")),
        AppItem("Camera", Icons.Default.CameraAlt, Page.CAMERA, listOf("com.android.camera", "com.vivo.camera", "com.google.android.GoogleCamera")),
        AppItem("Gallery", Icons.Default.Photo, Page.GALLERY, listOf("com.google.android.apps.photos", "com.vivo.gallery", "com.android.gallery3d")),
        AppItem("Play Store", Icons.Default.ShoppingBag, Page.PLAY_STORE, listOf("com.android.vending")),
        AppItem("Browser", Icons.Default.Language, Page.BROWSER, listOf("com.android.chrome", "com.vivo.browser", "com.android.browser")),
        AppItem("Clock", Icons.Default.AccessTime, Page.CLOCK, listOf("com.google.android.deskclock", "com.android.deskclock", "com.vivo.clock")),
        AppItem("Files", Icons.Default.Folder, Page.FILES, listOf("com.google.android.documentsui", "com.google.android.apps.nbu.files", "com.vivo.filemanager", "com.android.documentsui")),
        AppItem("Settings", Icons.Default.Settings, Page.SETTINGS, listOf("com.android.settings")),
        AppItem("Device", Icons.Default.PhoneAndroid, Page.DEVICE),
        AppItem("Music", Icons.Default.MusicNote, Page.MUSIC, listOf("com.vivo.music", "com.google.android.music", "com.android.music")),
        AppItem("Vulkan", Icons.Default.Memory, Page.VULKAN),
        AppItem("About", Icons.Default.Bolt, Page.ABOUT),
        AppItem("Wallpapers", Icons.Default.Wallpaper, Page.WALLPAPER),
        AppItem("Google", Icons.Default.Search, Page.GOOGLE, listOf("com.google.android.googlequicksearchbox")),
        AppItem("Gmail", Icons.Default.Email, Page.GMAIL, listOf("com.google.android.gm")),
        AppItem("Maps", Icons.Default.Map, Page.MAPS, listOf("com.google.android.apps.maps")),
        AppItem("YouTube", Icons.Default.SmartDisplay, Page.YOUTUBE, listOf("com.google.android.youtube")),
        AppItem("Photos", Icons.Default.PhotoLibrary, Page.PHOTOS, listOf("com.google.android.apps.photos")),
        AppItem("Drive", Icons.Default.Cloud, Page.DRIVE, listOf("com.google.android.apps.docs"))
    )
    val packageManager = context.packageManager
    val installedApps = remember {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .mapNotNull { info ->
                try {
                    InstalledLauncherApp(
                        label = info.loadLabel(packageManager).toString(),
                        packageName = info.activityInfo.packageName,
                        className = info.activityInfo.name,
                        icon = info.loadIcon(packageManager),
                        category = info.activityInfo.applicationInfo.category
                    )
                } catch (_: Exception) { null }
            }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    val openApp: (AppItem) -> Unit = { app ->
        var launched = false
        for (packageName in app.packageNames) {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                try { context.startActivity(launchIntent); launched = true; break } catch (_: Exception) {}
            }
        }
        if (!launched) {
            val fallback = when (app.page) {
                Page.PHONE -> Intent(Intent.ACTION_DIAL)
                Page.MESSAGES -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
                Page.CONTACTS -> Intent(Intent.ACTION_PICK, android.provider.ContactsContract.Contacts.CONTENT_URI)
                Page.CAMERA -> Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                Page.GALLERY, Page.PHOTOS -> Intent(Intent.ACTION_GET_CONTENT).setType("image/*")
                Page.PLAY_STORE -> Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store"))
                Page.BROWSER -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                Page.CLOCK -> Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)
                Page.FILES -> Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)
                Page.GOOGLE -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                Page.GMAIL -> Intent(Intent.ACTION_VIEW, Uri.parse("https://mail.google.com"))
                Page.MAPS -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
                Page.YOUTUBE -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
                Page.DRIVE -> Intent(Intent.ACTION_VIEW, Uri.parse("https://drive.google.com"))
                else -> null
            }
            try {
                if (fallback != null) context.startActivity(fallback) else navigate(app.page)
            } catch (_: Exception) {
                navigate(app.page)
            }
        }
    }
    val homeApps = allApps.filter { it.page in listOf(Page.PHONE, Page.MESSAGES, Page.CAMERA, Page.PLAY_STORE, Page.GOOGLE, Page.GMAIL, Page.MAPS, Page.YOUTUBE, Page.PHOTOS, Page.DRIVE, Page.FILES, Page.SETTINGS) }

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
                        Text(rememberLiveTime(), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light)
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
                items(homeApps) { app -> LauncherIcon(app, accent) { openApp(app) } }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC211A35)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    listOf(
                        AppItem("Phone", Icons.Default.Call, Page.PHONE, listOf("com.google.android.dialer", "com.android.dialer", "com.vivo.dialer")),
                        AppItem("Messages", Icons.Default.ChatBubble, Page.MESSAGES, listOf("com.google.android.apps.messaging", "com.android.messaging", "com.vivo.messaging")),
                        AppItem("Browser", Icons.Default.Language, Page.BROWSER, listOf("com.android.chrome", "com.vivo.browser", "com.android.browser")),
                        AppItem("Camera", Icons.Default.CameraAlt, Page.CAMERA, listOf("com.android.camera", "com.vivo.camera", "com.google.android.GoogleCamera"))
                    ).forEach { app ->
                        Box(Modifier.size(52.dp).background(accent.copy(alpha = .18f), RoundedCornerShape(18.dp))
                            .clickable { openApp(app) }, contentAlignment = Alignment.Center) {
                            val realDockIcon = remember(app.packageNames) { app.packageNames.firstNotNullOfOrNull { name -> try { packageManager.getApplicationIcon(name) } catch (_: Exception) { null } } }
                            if (realDockIcon != null) AndroidView(factory = { ImageView(it).apply { setImageDrawable(realDockIcon); scaleType = ImageView.ScaleType.FIT_CENTER } }, modifier = Modifier.size(34.dp)) else Icon(app.icon, app.name, tint = Color.White, modifier = Modifier.size(25.dp))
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
                LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Text("PHANTOM FEATURES", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Spacer(Modifier.height(10.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.height(210.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(allApps.filter { it.page in listOf(Page.DEVICE, Page.VULKAN, Page.ABOUT, Page.WALLPAPER, Page.SETTINGS) }) { app ->
                                LauncherIcon(app, accent) { drawerOpen = false; navigate(app.page) }
                            }
                        }
                    }
                    item {
                        Text("GAMES LIBRARY", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Your installed Play Store games appear here. Tap any game to launch the real app.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                    items(installedApps.filter { it.category == ApplicationInfo.CATEGORY_GAME }) { game ->
                        InstalledLauncherIcon(game) {
                            drawerOpen = false
                            try {
                                context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                                    .setComponent(ComponentName(game.packageName, game.className)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {
                                android.widget.Toast.makeText(context, "This game could not be opened.", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    item {
                        Text("PLAY STORE", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Row(Modifier.fillMaxWidth().clickable {
                            openApp(AppItem("Play Store", Icons.Default.ShoppingBag, Page.PLAY_STORE, listOf("com.android.vending")))
                            drawerOpen = false
                        }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingBag, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Browse and install more games", color = Color.White, fontSize = 13.sp)
                        }
                    }
                    item {
                        Text("INSTALLED APPS · ${installedApps.size}", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                    items(installedApps) { app -> InstalledLauncherIcon(app) {
                        drawerOpen = false
                        try {
                            context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                                .setComponent(ComponentName(app.packageName, app.className)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            android.widget.Toast.makeText(context, "This app could not be opened.", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } }
                }
                Text("Swipe down to return home", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun InstalledLauncherIcon(app: InstalledLauncherApp, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 5.dp)
    ) {
        AndroidView(
            factory = { ImageView(it).apply { setImageDrawable(app.icon); scaleType = ImageView.ScaleType.FIT_CENTER } },
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 2)
    }
}

@Composable
private fun LauncherIcon(app: AppItem, accent: Color, onClick: () -> Unit) {
    val context = LocalContext.current
    val realIcon = remember(app.packageNames) {
        app.packageNames.firstNotNullOfOrNull { packageName ->
            try { context.packageManager.getApplicationIcon(packageName) } catch (_: Exception) { null }
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 4.dp)
    ) {
        Box(
            Modifier.size(54.dp)
                .background(Brush.linearGradient(listOf(accent.copy(alpha = .95f), Color(0xFF352354))), RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (realIcon != null) {
                AndroidView(
                    factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER; setImageDrawable(realIcon) } },
                    modifier = Modifier.size(38.dp)
                )
            } else {
                Icon(app.icon, contentDescription = app.name, tint = Color.White, modifier = Modifier.size(25.dp))
            }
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
        Text(rememberLiveTime(), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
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
        SettingRow(Icons.Default.Smartphone, "Display", "6.9-inch • 185 Hz OLED • under-display front camera")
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
private fun ExternalAppScreen(title: String, icon: ImageVector, description: String, target: String, accent: Color, back: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        PageHeader(title, back)
        Spacer(Modifier.height(64.dp))
        Icon(icon, null, tint = accent, modifier = Modifier.size(72.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted)
        Spacer(Modifier.height(28.dp))
        Button(onClick = {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target))
                context.startActivity(intent)
            } catch (_: Exception) {
                android.widget.Toast.makeText(context, "No app or browser available to open this service.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }) {
            Icon(Icons.Default.OpenInNew, null)
            Spacer(Modifier.width(8.dp))
            Text("Open $title")
        }
        Spacer(Modifier.height(12.dp))
        Text("Opens the installed app when Android supports its app link, otherwise opens the website.", color = Muted, fontSize = 11.sp)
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


private data class WallpaperPreset(val name: String, val colors: List<Color>, val style: Int)
private val wallpaperPresets = listOf(
    WallpaperPreset("Violet Bloom", listOf(Color(0xFF080512), Color(0xFF54258D), Color(0xFFE6A6FF)), 0),
    WallpaperPreset("Aurora", listOf(Color(0xFF061522), Color(0xFF087D88), Color(0xFF8DF5D4)), 1),
    WallpaperPreset("Solar Flare", listOf(Color(0xFF180914), Color(0xFF9B315B), Color(0xFFFFB45E)), 2),
    WallpaperPreset("Midnight Blue", listOf(Color(0xFF030817), Color(0xFF173B83), Color(0xFF65C8FF)), 3),
    WallpaperPreset("Rose Glass", listOf(Color(0xFF1A0718), Color(0xFF873D76), Color(0xFFFFB4D9)), 0),
    WallpaperPreset("Emerald Wave", listOf(Color(0xFF03130F), Color(0xFF116B55), Color(0xFF8CF2B0)), 1),
    WallpaperPreset("Crimson Edge", listOf(Color(0xFF130509), Color(0xFF8D1738), Color(0xFFFF7B76)), 2),
    WallpaperPreset("Arctic Glow", listOf(Color(0xFF06121C), Color(0xFF276A9A), Color(0xFFB3F4FF)), 3),
    WallpaperPreset("Nebula", listOf(Color(0xFF09051B), Color(0xFF44247D), Color(0xFFB58BFF)), 0),
    WallpaperPreset("Golden Hour", listOf(Color(0xFF1B1006), Color(0xFF9A5B20), Color(0xFFFFD58A)), 2),
    WallpaperPreset("Cyber Mint", listOf(Color(0xFF031511), Color(0xFF087B72), Color(0xFF9BFFE6)), 1),
    WallpaperPreset("Obsidian", listOf(Color(0xFF030307), Color(0xFF292638), Color(0xFFB8A9D8)), 3)
)

@Composable
private fun WallpaperArtwork(id: Int, modifier: Modifier = Modifier) {
    val preset = wallpaperPresets[id.coerceIn(0, wallpaperPresets.lastIndex)]
    Box(modifier.background(Brush.linearGradient(preset.colors))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val glow = preset.colors.last()
            when (preset.style) {
                0 -> {
                    drawCircle(glow.copy(alpha = .20f), radius = w * .70f, center = androidx.compose.ui.geometry.Offset(w * .82f, h * .31f))
                    drawCircle(glow.copy(alpha = .28f), radius = w * .42f, center = androidx.compose.ui.geometry.Offset(w * .82f, h * .31f))
                    drawCircle(Color.White.copy(alpha = .10f), radius = w * .24f, center = androidx.compose.ui.geometry.Offset(w * .82f, h * .31f))
                    drawCircle(preset.colors[1].copy(alpha = .48f), radius = w * .50f, center = androidx.compose.ui.geometry.Offset(w * .04f, h * .78f))
                }
                1 -> {
                    for (i in 0..5) {
                        val y = h * (.22f + i * .12f)
                        drawOval(Brush.horizontalGradient(listOf(Color.Transparent, glow.copy(alpha = .20f), Color.Transparent)),
                            topLeft = androidx.compose.ui.geometry.Offset(-w * .2f, y), size = androidx.compose.ui.geometry.Size(w * 1.5f, h * .12f))
                    }
                    drawCircle(glow.copy(alpha = .16f), radius = w * .62f, center = androidx.compose.ui.geometry.Offset(w * .76f, h * .25f))
                }
                2 -> {
                    drawCircle(glow.copy(alpha = .24f), radius = w * .58f, center = androidx.compose.ui.geometry.Offset(w * .72f, h * .35f))
                    drawCircle(glow.copy(alpha = .32f), radius = w * .34f, center = androidx.compose.ui.geometry.Offset(w * .72f, h * .35f))
                    val path = Path().apply { moveTo(0f, h * .72f); cubicTo(w * .3f, h * .52f, w * .65f, h * .95f, w, h * .66f); lineTo(w, h); lineTo(0f, h); close() }
                    drawPath(path, Brush.verticalGradient(listOf(preset.colors[1].copy(alpha = .25f), Color.Black.copy(alpha = .38f))))
                }
                else -> {
                    for (i in 0..7) {
                        val x = w * (i / 7f)
                        drawLine(glow.copy(alpha = .12f), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x - w * .3f, h), strokeWidth = 2.dp.toPx())
                    }
                    drawCircle(glow.copy(alpha = .22f), radius = w * .55f, center = androidx.compose.ui.geometry.Offset(w * .78f, h * .72f))
                }
            }
            drawCircle(Color.White.copy(alpha = .12f), radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w * .18f, h * .22f))
            drawCircle(Color.White.copy(alpha = .16f), radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w * .76f, h * .56f))
            drawCircle(Color.White.copy(alpha = .10f), radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w * .42f, h * .68f))
        }
    }
}

@Composable
private fun WallpaperScreen(
    selectedId: Int,
    importedUri: String?,
    onSelect: (Int) -> Unit,
    onImport: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageHeader("Wallpapers", onBack)
        Text("MAKE IT YOURS", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Choose your lock-screen look", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("12 built-in designs • Import your own photo", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.AddPhotoAlternate, null)
            Spacer(Modifier.width(8.dp))
            Text("Import from gallery")
        }
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(wallpaperPresets.size) { index ->
                val preset = wallpaperPresets[index]
                Column(Modifier.clickable { onSelect(index) }) {
                    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.TopEnd) {
                        WallpaperArtwork(index, Modifier.fillMaxSize())
                        if (selectedId == index) {
                            Icon(Icons.Default.CheckCircle, "Selected", tint = Color.White, modifier = Modifier.padding(9.dp).size(23.dp))
                        }
                    }
                    Text(preset.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 6.dp, bottom = 3.dp))
                }
            }
        }
        if (selectedId == -1 && importedUri != null) {
            Text("Your imported photo is active on the lock screen.", color = Muted, fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}


@Composable
private fun rememberLiveTime(): String {
    var current by remember { mutableStateOf(timeNow()) }
    LaunchedEffect(Unit) {
        while (true) {
            current = timeNow()
            delay(1000)
        }
    }
    return current
}

@Composable
private fun SystemStatusIndicators() {
    val context = LocalContext.current
    var batteryPercent by remember { mutableIntStateOf(100) }
    var charging by remember { mutableStateOf(false) }
    var wifiConnected by remember { mutableStateOf(false) }
    var cellularConnected by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            val batteryIntent = context.registerReceiver(null, IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            if (batteryIntent != null) {
                val level = batteryIntent.getIntExtra("level", -1)
                val scale = batteryIntent.getIntExtra("scale", -1)
                if (level >= 0 && scale > 0) batteryPercent = (level * 100 / scale).coerceIn(0, 100)
                val status = batteryIntent.getIntExtra("status", -1)
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            }
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork
            val caps = network?.let { cm.getNetworkCapabilities(it) }
            wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            cellularConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            delay(3000)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (cellularConnected) {
            Icon(Icons.Default.SignalCellularAlt, "Mobile network connected", tint = Color.White, modifier = Modifier.size(15.dp))
        } else {
            Icon(Icons.Default.SignalCellularOff, "Mobile network unavailable", tint = Color.White.copy(alpha = .55f), modifier = Modifier.size(15.dp))
        }
        if (wifiConnected) {
            Icon(Icons.Default.Wifi, "Wi-Fi connected", tint = Color.White, modifier = Modifier.size(15.dp))
        } else {
            Icon(Icons.Default.WifiOff, "Wi-Fi disconnected", tint = Color.White.copy(alpha = .55f), modifier = Modifier.size(15.dp))
        }
        Icon(if (charging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
            if (charging) "Charging" else "Battery", tint = Color.White, modifier = Modifier.size(16.dp))
        Text("$batteryPercent%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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

 
@Composable
private fun GameAssistantPanel(mode: String, onMode: (String) -> Unit, onFloat: (String) -> Unit, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .58f)).clickable { onClose() }, contentAlignment = Alignment.CenterEnd) {
        Card(Modifier.fillMaxHeight(.82f).fillMaxWidth(.88f), shape = RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp), colors = CardDefaults.cardColors(containerColor = Color(0xF21A142B))) {
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SportsEsports, null, tint = Purple, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("GAME ASSISTANT", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("Quick gaming controls", color = Muted, fontSize = 11.sp)
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close", tint = Color.White) }
                }
                Spacer(Modifier.height(20.dp))
                Text("PERFORMANCE PROFILE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                listOf(
                    Triple("Performance Boost", "Performance profile", Icons.Default.Bolt),
                    Triple("Normal", "Balanced profile", Icons.Default.Tune),
                    Triple("Battery Saver", "Battery-friendly profile", Icons.Default.BatterySaver)
                ).forEach { option ->
                    val selected = mode == option.first
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(if (selected) Purple.copy(alpha = .28f) else Panel, RoundedCornerShape(16.dp)).clickable { onMode(option.first) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(option.third, null, tint = if (selected) Cyan else Color.White)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(option.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(option.second, color = Muted, fontSize = 10.sp)
                        }
                        if (selected) Icon(Icons.Default.CheckCircle, null, tint = Cyan)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("FLOATING WINDOWS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Open a small app window over your game.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                listOf("Calculator", "Messages", "Browser").forEach { app ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(Panel, RoundedCornerShape(14.dp)).clickable { onFloat(app) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(when (app) { "Calculator" -> Icons.Default.Calculate; "Messages" -> Icons.Default.ChatBubble; else -> Icons.Default.Language }, null, tint = Purple)
                        Spacer(Modifier.width(12.dp))
                        Text(app, color = Color.White, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.OpenInNew, null, tint = Muted)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("These are simulated profiles. They do not overclock the phone or change Android power settings.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
    }
}

@Composable
private fun FloatingMiniWindow(title: String, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.TopEnd) {
        Card(Modifier.fillMaxWidth(.78f).padding(top = 70.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xF5221B36)), elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close floating window", tint = Color.White) }
                }
                Text(when (title) { "Calculator" -> "Mini calculator preview"; "Messages" -> "Quick messages preview"; else -> "Browser mini-window preview" }, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text("FLOATING WINDOW", color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
    }
}
