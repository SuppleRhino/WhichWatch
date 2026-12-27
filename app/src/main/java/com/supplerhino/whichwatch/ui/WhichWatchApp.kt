package com.supplerhino.whichwatch.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.supplerhino.whichwatch.MainViewModel
import com.supplerhino.whichwatch.WhichWatchUiState
import com.supplerhino.whichwatch.data.formatLongDate
import com.supplerhino.whichwatch.ui.components.BrandMark
import com.supplerhino.whichwatch.ui.components.rememberToday
import com.supplerhino.whichwatch.ui.screens.CalendarScreen
import com.supplerhino.whichwatch.ui.screens.CollectionScreen
import com.supplerhino.whichwatch.ui.screens.SettingsScreen
import com.supplerhino.whichwatch.ui.screens.SummaryScreen
import com.supplerhino.whichwatch.ui.screens.TodayScreen
import com.supplerhino.whichwatch.ui.screens.WatchDetailScreen
import com.supplerhino.whichwatch.ui.screens.WatchFormScreen
import com.supplerhino.whichwatch.ui.theme.AppTheme
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import com.supplerhino.whichwatch.ui.theme.WhichWatchTheme
import com.supplerhino.whichwatch.ui.theme.resolveAppTheme
import java.time.Instant
import java.time.ZoneId

private const val KEY_NOTIFICATION_PROMPT_ASKED = "notification_prompt_asked"

object Routes {
    const val TODAY = "today"
    const val COLLECTION = "collection"
    const val SUMMARY = "summary"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val ARG_WATCH_ID = "watchId"
    const val WATCH_DETAIL = "watch/{$ARG_WATCH_ID}"
    const val WATCH_FORM = "form?$ARG_WATCH_ID={$ARG_WATCH_ID}"

    val topLevel = setOf(TODAY, COLLECTION, SUMMARY, CALENDAR)

    fun watchDetail(watchId: String) = "watch/$watchId"
    fun watchForm(watchId: String?) = if (watchId == null) "form" else "form?$ARG_WATCH_ID=$watchId"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab(Routes.TODAY, "Today", Icons.Rounded.Today),
    Tab(Routes.COLLECTION, "Collection", Icons.Rounded.Watch),
    Tab(Routes.SUMMARY, "Summary", Icons.Rounded.BarChart),
    Tab(Routes.CALENDAR, "Calendar", Icons.Rounded.CalendarMonth),
)

/** The Today heading differs on Rally Chrono, as on the concept boards. */
private fun todayHeadline(theme: AppTheme): String =
    if (theme == AppTheme.RallyChrono) "What's on your wrist today?" else "What are you wearing today?"

@Composable
fun WhichWatchApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val theme = resolveAppTheme(uiState.data.settings.theme, systemDark)

    WhichWatchTheme(theme) {
        val c = WWTheme.colors
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(Unit) {
            viewModel.events.collect { message ->
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
        if (uiState.isLoading) {
            LoadingScreen()
        } else {
            AppScaffold(uiState = uiState, theme = theme, viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        ImportDialogs(uiState = uiState, viewModel = viewModel)
        NotificationPermissionPrompt(uiState = uiState)
        uiState.busyMessage?.let { message ->
            AlertDialog(
                onDismissRequest = {},
                containerColor = c.panel,
                titleContentColor = c.ink,
                textContentColor = c.body,
                title = { Text("One moment", style = WWType.heading, color = c.ink) },
                text = {
                    Column {
                        CircularProgressIndicator(color = c.ink)
                        Spacer(Modifier.height(10.dp))
                        Text(message, style = WWType.body, color = c.body)
                    }
                },
                confirmButton = {},
            )
        }
    }
}

@Composable
private fun LoadingScreen() {
    val c = WWTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.screen),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(size = 56.dp)
            Spacer(Modifier.height(12.dp))
            Text("WhichWatch", style = WWType.heading, color = c.ink)
        }
    }
}

@Composable
private fun AppScaffold(
    uiState: WhichWatchUiState,
    theme: AppTheme,
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val c = WWTheme.colors
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val today = rememberToday()
    val data = uiState.data

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(c.screen)
            .systemBarsPadding(),
        containerColor = c.screen,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = c.ink,
                    contentColor = if (c.dark) c.screen else c.panel,
                )
            }
        },
        bottomBar = {
            if (currentRoute != null && currentRoute in Routes.topLevel) {
                BottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    data = data,
                    today = today,
                    headline = todayHeadline(theme),
                    onAddWatch = { navController.navigate(Routes.watchForm(null)) },
                    onLog = { date, ids, message -> viewModel.setDayWears(date, ids, message) },
                    onSkip = viewModel::skipToday,
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }

            composable(Routes.COLLECTION) {
                CollectionScreen(
                    data = data,
                    today = today,
                    onAddWatch = { navController.navigate(Routes.watchForm(null)) },
                    onOpenWatch = { id -> navController.navigate(Routes.watchDetail(id)) },
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }

            composable(Routes.SUMMARY) {
                SummaryScreen(
                    data = data,
                    today = today,
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenWatch = { id -> navController.navigate(Routes.watchDetail(id)) },
                )
            }

            composable(Routes.CALENDAR) {
                CalendarScreen(
                    data = data,
                    today = today,
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                    onSetDay = { date, ids -> viewModel.setDayWears(date, ids) },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    data = data,
                    onBack = { navController.popBackStack() },
                    onSetTheme = viewModel::setTheme,
                    onSetReminderEnabled = viewModel::setReminderEnabled,
                    onSetNotificationTime = viewModel::setNotificationTime,
                    onSaveThresholds = { dust, sell ->
                        viewModel.saveSettings(
                            data.settings.copy(
                                dustThresholdDays = dust,
                                sellThresholdMonths = sell,
                            ),
                        )
                    },
                    onExport = viewModel::exportBackup,
                    onImport = viewModel::prepareImport,
                )
            }

            composable(
                route = Routes.WATCH_DETAIL,
                arguments = listOf(navArgument(Routes.ARG_WATCH_ID) { type = NavType.StringType }),
            ) { entry ->
                val watchId = entry.arguments?.getString(Routes.ARG_WATCH_ID).orEmpty()
                WatchDetailScreen(
                    watchId = watchId,
                    data = data,
                    today = today,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.watchForm(id)) },
                    onDelete = { id, deleteHistory ->
                        viewModel.deleteWatch(id, deleteHistory)
                        navController.popBackStack()
                    },
                )
            }

            composable(
                route = Routes.WATCH_FORM,
                arguments = listOf(
                    navArgument(Routes.ARG_WATCH_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) { entry ->
                WatchFormScreen(
                    watchId = entry.arguments?.getString(Routes.ARG_WATCH_ID),
                    data = data,
                    today = today,
                    onBack = { navController.popBackStack() },
                    onSave = { watch, uri, removePhoto, focalX, focalY, zoom ->
                        viewModel.saveWatch(watch, uri, removePhoto, focalX, focalY, zoom)
                    },
                )
            }
        }
    }
}

@Composable
private fun BottomBar(currentRoute: String, onNavigate: (String) -> Unit) {
    val c = WWTheme.colors
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.border),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TABS.forEach { tab ->
                val selected = tab.route == currentRoute
                val shape = RoundedCornerShape(10.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .background(if (selected) c.control else Color.Transparent, shape)
                        .then(if (selected) Modifier.border(1.dp, c.cardEdge, shape) else Modifier)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onNavigate(tab.route) },
                        )
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (selected) c.ink else c.meta,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = tab.label,
                        style = WWType.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                        color = if (selected) c.ink else c.meta,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportDialogs(uiState: WhichWatchUiState, viewModel: MainViewModel) {
    val c = WWTheme.colors
    uiState.importError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissImportError,
            containerColor = c.panel,
            titleContentColor = c.ink,
            textContentColor = c.body,
            title = { Text("Backup not imported", style = WWType.heading, color = c.ink) },
            text = { Text(message, style = WWType.body, color = c.body) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissImportError) {
                    Text("OK", style = WWType.button, color = c.link)
                }
            },
        )
    }
    uiState.pendingImport?.let { preview ->
        val data = preview.data
        val removed = data.watches.count { it.removed }
        val madeOn = remember(preview.exportedAt) {
            runCatching {
                formatLongDate(Instant.parse(preview.exportedAt).atZone(ZoneId.systemDefault()).toLocalDate())
            }.getOrNull()
        }
        val watchesLine = buildString {
            append(data.watches.size)
            append(if (data.watches.size == 1) " watch" else " watches")
            if (removed > 0) append(" ($removed removed)")
        }
        val wearLine = if (data.wearDays.size == 1) "1 wear-day" else "${data.wearDays.size} wear-days"
        val photoLine = if (data.photos.size == 1) "1 photo" else "${data.photos.size} photos"
        AlertDialog(
            onDismissRequest = viewModel::cancelImport,
            containerColor = c.panel,
            titleContentColor = c.ink,
            textContentColor = c.body,
            title = { Text("Restore this backup?", style = WWType.heading, color = c.ink) },
            text = {
                Column {
                    if (madeOn != null) {
                        Text("Made on $madeOn.", style = WWType.label, color = c.meta)
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        text = "This backup has $watchesLine, $wearLine and $photoLine.",
                        style = WWType.body,
                        color = c.ink,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Restoring replaces your current library on this phone. Cancel leaves everything as it is.",
                        style = WWType.body,
                        color = c.body,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmImport) {
                    Text("Restore backup", style = WWType.button, color = c.link)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelImport) {
                    Text("Cancel", style = WWType.button, color = c.ink)
                }
            },
        )
    }
}

/**
 * Android 13+ asks for notification permission once watches exist, with a plain reason.
 * The reminder is already scheduled; granting permission lets the notification show.
 */
@Composable
private fun NotificationPermissionPrompt(uiState: WhichWatchUiState) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val c = WWTheme.colors
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("whichwatch_ui", Context.MODE_PRIVATE)
    }
    var asked by rememberSaveable {
        mutableStateOf(prefs.getBoolean(KEY_NOTIFICATION_PROMPT_ASKED, false))
    }
    var show by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun markAsked() {
        prefs.edit { putBoolean(KEY_NOTIFICATION_PROMPT_ASKED, true) }
        asked = true
        show = false
    }

    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    LaunchedEffect(uiState.isLoading, uiState.data.watches.size, asked, granted) {
        if (!uiState.isLoading && !asked && !granted && uiState.data.watches.isNotEmpty()) {
            show = true
        }
    }

    if (show) {
        AlertDialog(
            onDismissRequest = { markAsked() },
            containerColor = c.panel,
            titleContentColor = c.ink,
            textContentColor = c.body,
            title = { Text("Daily reminder?", style = WWType.heading, color = c.ink) },
            text = {
                Text(
                    text = "WhichWatch can ask once a day what you're wearing. It only reminds you if nothing is logged yet. You can change the time or turn it off in Settings.",
                    style = WWType.body,
                    color = c.body,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        markAsked()
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                ) {
                    Text("Allow reminder", style = WWType.button, color = c.link)
                }
            },
            dismissButton = {
                TextButton(onClick = { markAsked() }) {
                    Text("Not now", style = WWType.button, color = c.ink)
                }
            },
        )
    }
}
