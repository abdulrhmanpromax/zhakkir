package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.ReminderRuleEntity
import com.example.domain.model.MainTab
import com.example.domain.model.MiniPlayerState
import com.example.ui.components.DynamicIslandToastHost
import com.example.ui.components.IosFrostedTabBar
import com.example.ui.components.ShareStudioBottomSheet
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.IlmScreen
import com.example.ui.screens.PrayerToolsScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.DhikrAppTheme
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.viewmodel.DhikrAppViewModel
import com.example.worker.NotificationManagerHelper

class MainActivity : ComponentActivity() {

    private val pendingTabRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingTabRoute.value = intent?.getStringExtra(NotificationManagerHelper.EXTRA_TARGET_TAB)

        setContent {
            val viewModel: DhikrAppViewModel = viewModel()
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()

            LaunchedEffect(pendingTabRoute.value) {
                val route = pendingTabRoute.value
                if (!route.isNullOrBlank()) {
                    MainTab.entries.firstOrNull { it.route == route }?.let { tab ->
                        viewModel.selectTab(tab)
                    }
                    pendingTabRoute.value = null
                }
            }

            DhikrAppTheme(prefs = prefs) {
                DhikrRootHost(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val route = intent.getStringExtra(NotificationManagerHelper.EXTRA_TARGET_TAB)
        if (!route.isNullOrBlank()) {
            pendingTabRoute.value = route
        }
    }
}

@Composable
private fun DhikrRootHost(
    viewModel: DhikrAppViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = LocalDhikrColors.current

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val sharePayload by viewModel.sharePayload.collectAsStateWithLifecycle()
    val miniPlayer by viewModel.miniPlayerState.collectAsStateWithLifecycle()

    var hasNotifPermission by remember {
        mutableStateOf(NotificationManagerHelper.hasNotificationPermission(context))
    }
    var pendingAudioRule by remember { mutableStateOf<ReminderRuleEntity?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = NotificationManagerHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || NotificationManagerHelper.hasNotificationPermission(context)
        if (hasNotifPermission) {
            viewModel.showToast("تم تفعيل إشعارات ذَكِّر بنجاح")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            resolveOfflineGpsCoordinates(context, viewModel)
        } else {
            viewModel.showToast("يمكنك اختيار مدينتك يدوياً من القائمة دون حاجة للموقع")
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val rule = pendingAudioRule
        pendingAudioRule = null
        if (uri != null && rule != null) {
            viewModel.attachCustomAudioToReminder(rule, uri)
        }
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importLocalBackupJson(uri)
        }
    }

    BackHandler(enabled = selectedTab != MainTab.TODAY) {
        viewModel.selectTab(MainTab.TODAY)
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestLocalGps: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            resolveOfflineGpsCoordinates(context, viewModel)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Floating Mini-Player above the bottom tab bar
                    AnimatedVisibility(
                        visible = miniPlayer.isActive,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        AppleMusicFloatingMiniPlayer(
                            state = miniPlayer,
                            onTogglePlayPause = viewModel::toggleMiniPlayerPlayPause,
                            onSeekForward10s = viewModel::seekMiniPlayerForward10s,
                            onToggleLoop = viewModel::toggleMiniPlayerLoop,
                            onCycleSpeed = viewModel::cycleMiniPlayerSpeed,
                            onClose = viewModel::stopMiniPlayer
                        )
                    }
                    if (!useNavigationRail) {
                        IosFrostedTabBar(
                            currentTab = selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = colors.cardBackground,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        val railItems = listOf(
                            Triple(MainTab.TODAY, "اليوم", Icons.Rounded.WbSunny),
                            Triple(MainTab.QURAN, "القرآن", Icons.Rounded.MenuBook),
                            Triple(MainTab.ADHKAR, "الأذكار", Icons.Rounded.AutoStories),
                            Triple(MainTab.ILM, "العلم", Icons.Rounded.School),
                            Triple(MainTab.PRAYER_TOOLS, "الصلاة", Icons.Rounded.Explore)
                        )
                        railItems.forEach { (tab, label, icon) ->
                            val isSelected = selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = colors.secondaryText,
                                    unselectedTextColor = colors.secondaryText
                                ),
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        MainTab.TODAY -> TodayScreen(
                            viewModel = viewModel,
                            hasNotificationPermission = hasNotifPermission,
                            onRequestNotificationPermission = requestNotificationPermission
                        )
                        MainTab.QURAN -> QuranScreen(viewModel = viewModel)
                        MainTab.ADHKAR -> AdhkarScreen(viewModel = viewModel)
                        MainTab.ILM -> IlmScreen(viewModel = viewModel)
                        MainTab.PRAYER_TOOLS -> PrayerToolsScreen(
                            viewModel = viewModel,
                            hasNotificationPermission = hasNotifPermission,
                            onRequestNotificationPermission = requestNotificationPermission,
                            onRequestLocalGps = requestLocalGps,
                            onPickCustomAudioForRule = { rule ->
                                pendingAudioRule = rule
                                audioPickerLauncher.launch(arrayOf("audio/*"))
                            },
                            onRequestImportBackup = {
                                backupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                        )
                    }
                }
            }
        }

        DynamicIslandToastHost(message = toastMessage)

        sharePayload?.let { payload ->
            ShareStudioBottomSheet(
                payload = payload,
                onDismiss = viewModel::dismissShareStudio
            )
        }
    }
}

@Composable
private fun AppleMusicFloatingMiniPlayer(
    state: MiniPlayerState,
    onTogglePlayPause: () -> Unit,
    onSeekForward10s: () -> Unit,
    onToggleLoop: () -> Unit,
    onCycleSpeed: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBackground,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(0.8.dp, colors.separator),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("floating_mini_player")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = colors.accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "مشغل الصوت",
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.titleAr,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(state.subtitleAr)
                            if (!state.statusNoteAr.isNullOrBlank()) {
                                append(" • ")
                                append(state.statusNoteAr)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                        tint = colors.primaryText
                    )
                }

                // Repeat Mode Pill (1× / 3× / 5× / مستمر)
                Surface(
                    onClick = onToggleLoop,
                    shape = RoundedCornerShape(8.dp),
                    color = if (state.isLooping) colors.accent.copy(alpha = 0.18f) else colors.tertiaryBackground,
                    modifier = Modifier.testTag("mini_player_repeat_mode")
                ) {
                    Text(
                        text = "تكرار ${state.repeatMode.labelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.isLooping) colors.accent else colors.primaryText,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                // Playback Speed Pill (0.85× / 1.0× / 1.25×)
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(8.dp),
                    color = colors.tertiaryBackground,
                    modifier = Modifier.testTag("mini_player_speed")
                ) {
                    val speedText = if (state.playbackSpeed == 1.0f) "1×" else "${state.playbackSpeed}×"
                    Text(
                        text = speedText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.secondaryText,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = onSeekForward10s,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forward10,
                        contentDescription = "تقديم ١٠ ثوانٍ",
                        tint = colors.secondaryText,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("mini_player_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق المشغل",
                        tint = colors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { state.progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = colors.accent,
                trackColor = colors.tertiaryBackground
            )
        }
    }
}

@SuppressLint("MissingPermission")
private fun resolveOfflineGpsCoordinates(context: Context, viewModel: DhikrAppViewModel) {
    try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val loc = lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        if (loc != null) {
            viewModel.updateGpsCoordinates(loc.latitude, loc.longitude)
        } else {
            viewModel.showToast("لم يتوفر آخر موقع محلي — يرجى اختيار مدينتك من القائمة")
        }
    } catch (_: Exception) {
        viewModel.showToast("يرجى اختيار مدينتك من القائمة المحلية")
    }
}
