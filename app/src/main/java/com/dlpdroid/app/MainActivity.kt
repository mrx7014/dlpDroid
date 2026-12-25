package com.dlpdroid.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.AppSettings
import com.dlpdroid.app.core.storage.CookieManagerStore
import com.dlpdroid.app.core.ui.components.ExpressiveFloatingNavigationToolbar
import com.dlpdroid.app.core.ui.theme.DlpDroidTheme
import com.dlpdroid.app.core.worker.DownloadQueueCoordinator
import com.dlpdroid.app.feature.commands.CustomCommandsScreen
import com.dlpdroid.app.feature.commands.CustomCommandsViewModel
import com.dlpdroid.app.feature.history.HistoryScreen
import com.dlpdroid.app.feature.history.HistoryViewModel
import com.dlpdroid.app.feature.home.HomeScreen
import com.dlpdroid.app.feature.home.HomeViewModel
import com.dlpdroid.app.feature.queue.QueueScreen
import com.dlpdroid.app.feature.queue.QueueViewModel
import com.dlpdroid.app.feature.settings.SettingsScreen
import com.dlpdroid.app.feature.settings.SettingsViewModel
import com.dlpdroid.app.feature.settings.WebViewLoginScreen
import com.dlpdroid.app.navigation.DlpDroidRoute
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var queueCoordinator: DownloadQueueCoordinator

    @Inject
    lateinit var cookieManagerStore: CookieManagerStore

    private val incomingSharedText = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureShareIntent(intent)

        setContent {
            val settings by settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            val activeDownloadCount by queueCoordinator.observeAllTasks()
                .map { tasks -> tasks.count { it.isActive } }
                .collectAsStateWithLifecycle(initialValue = 0)
            val sharedText by incomingSharedText.collectAsStateWithLifecycle()

            DlpDroidTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                amoledBlack = settings.amoledBlack,
            ) {
                NotificationPermissionRequest()
                DlpDroidRoot(
                    sharedText = sharedText,
                    activeDownloadCount = activeDownloadCount,
                    onSaveWebViewCookies = { netscapeContent ->
                        val ok = cookieManagerStore.saveNetscapeCookies(netscapeContent)
                        if (ok) settingsRepository.setCookiesConfigured(true)
                        ok
                    },
                    onConsumeSharedText = { incomingSharedText.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureShareIntent(intent)
    }

    private fun captureShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!text.isNullOrBlank()) {
                incomingSharedText.value = text
            }
        }
    }
}

@Composable
private fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun DlpDroidRoot(
    sharedText: String?,
    activeDownloadCount: Int,
    onSaveWebViewCookies: suspend (String) -> Boolean,
    onConsumeSharedText: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isHome = currentDest == null || currentDest.hasRoute<DlpDroidRoute.Home>()
    val isQueue = currentDest?.hasRoute<DlpDroidRoute.Queue>() == true
    val isCommands = currentDest?.hasRoute<DlpDroidRoute.Commands>() == true
    val isHistory = currentDest?.hasRoute<DlpDroidRoute.History>() == true
    val isSettings = currentDest?.hasRoute<DlpDroidRoute.Settings>() == true
    val isWebViewLogin = currentDest?.hasRoute<DlpDroidRoute.WebViewLogin>() == true

    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank() && !isHome) {
            navController.navigateTopLevel(DlpDroidRoute.Home)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = DlpDroidRoute.Home,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable<DlpDroidRoute.Home> {
                val homeViewModel: HomeViewModel = hiltViewModel()
                LaunchedEffect(sharedText) {
                    if (!sharedText.isNullOrBlank()) {
                        homeViewModel.onSharedTextReceived(sharedText)
                        onConsumeSharedText()
                    }
                }
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenSettings = { navController.navigateTopLevel(DlpDroidRoute.Settings) },
                    onOpenQueue = { navController.navigateTopLevel(DlpDroidRoute.Queue) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<DlpDroidRoute.Queue> {
                val queueViewModel: QueueViewModel = hiltViewModel()
                QueueScreen(
                    viewModel = queueViewModel,
                    onOpenSettings = { navController.navigateTopLevel(DlpDroidRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<DlpDroidRoute.Commands> {
                val commandsViewModel: CustomCommandsViewModel = hiltViewModel()
                CustomCommandsScreen(
                    viewModel = commandsViewModel,
                    onOpenSettings = { navController.navigateTopLevel(DlpDroidRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<DlpDroidRoute.History> {
                val historyViewModel: HistoryViewModel = hiltViewModel()
                HistoryScreen(
                    viewModel = historyViewModel,
                    onOpenSettings = { navController.navigateTopLevel(DlpDroidRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<DlpDroidRoute.Settings> {
                val settingsViewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenWebViewLogin = {
                        navController.navigate(DlpDroidRoute.WebViewLogin) {
                            launchSingleTop = true
                        }
                    },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<DlpDroidRoute.WebViewLogin> {
                WebViewLoginScreen(
                    onSaveNetscapeCookies = onSaveWebViewCookies,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
        }

        // Expressive HorizontalFloatingToolbar navigation bar (hidden on full-screen WebView login)
        if (!isWebViewLogin) {
            ExpressiveFloatingNavigationToolbar(
                expanded = true,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
            ) {
                ToolbarNavIcon(
                    selected = isHome,
                    icon = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.nav_home),
                    onClick = { if (!isHome) navController.navigateTopLevel(DlpDroidRoute.Home) },
                )
                ToolbarNavIcon(
                    selected = isQueue,
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = stringResource(R.string.nav_queue),
                    badgeCount = activeDownloadCount,
                    onClick = { if (!isQueue) navController.navigateTopLevel(DlpDroidRoute.Queue) },
                )
                ToolbarNavIcon(
                    selected = isCommands,
                    icon = Icons.Rounded.Terminal,
                    contentDescription = stringResource(R.string.nav_commands),
                    onClick = { if (!isCommands) navController.navigateTopLevel(DlpDroidRoute.Commands) },
                )
                ToolbarNavIcon(
                    selected = isHistory,
                    icon = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.nav_history),
                    onClick = { if (!isHistory) navController.navigateTopLevel(DlpDroidRoute.History) },
                )
                ToolbarNavIcon(
                    selected = isSettings,
                    icon = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                    onClick = { if (!isSettings) navController.navigateTopLevel(DlpDroidRoute.Settings) },
                )
            }
        }
    }
}

@Composable
private fun ToolbarNavIcon(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        colors = if (selected) {
            IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            IconButtonDefaults.iconButtonColors()
        },
    ) {
        if (badgeCount > 0) {
            BadgedBox(
                badge = {
                    Badge {
                        Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                    }
                },
            ) {
                Icon(imageVector = icon, contentDescription = contentDescription)
            }
        } else {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    }
}

private fun NavHostController.navigateTopLevel(route: DlpDroidRoute) {
    navigate(route) {
        popUpTo(DlpDroidRoute.Home) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
