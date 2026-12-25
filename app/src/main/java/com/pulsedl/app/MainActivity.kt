package com.pulsedl.app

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
import com.pulsedl.app.core.datastore.SettingsRepository
import com.pulsedl.app.core.model.AppSettings
import com.pulsedl.app.core.storage.CookieManagerStore
import com.pulsedl.app.core.ui.components.ExpressiveFloatingNavigationToolbar
import com.pulsedl.app.core.ui.theme.PulseDlTheme
import com.pulsedl.app.core.worker.DownloadQueueCoordinator
import com.pulsedl.app.feature.commands.CustomCommandsScreen
import com.pulsedl.app.feature.commands.CustomCommandsViewModel
import com.pulsedl.app.feature.history.HistoryScreen
import com.pulsedl.app.feature.history.HistoryViewModel
import com.pulsedl.app.feature.home.HomeScreen
import com.pulsedl.app.feature.home.HomeViewModel
import com.pulsedl.app.feature.queue.QueueScreen
import com.pulsedl.app.feature.queue.QueueViewModel
import com.pulsedl.app.feature.settings.SettingsScreen
import com.pulsedl.app.feature.settings.SettingsViewModel
import com.pulsedl.app.feature.settings.WebViewLoginScreen
import com.pulsedl.app.navigation.PulseDlRoute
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

            PulseDlTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                amoledBlack = settings.amoledBlack,
            ) {
                NotificationPermissionRequest()
                PulseDlRoot(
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
private fun PulseDlRoot(
    sharedText: String?,
    activeDownloadCount: Int,
    onSaveWebViewCookies: suspend (String) -> Boolean,
    onConsumeSharedText: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isHome = currentDest == null || currentDest.hasRoute<PulseDlRoute.Home>()
    val isQueue = currentDest?.hasRoute<PulseDlRoute.Queue>() == true
    val isCommands = currentDest?.hasRoute<PulseDlRoute.Commands>() == true
    val isHistory = currentDest?.hasRoute<PulseDlRoute.History>() == true
    val isSettings = currentDest?.hasRoute<PulseDlRoute.Settings>() == true
    val isWebViewLogin = currentDest?.hasRoute<PulseDlRoute.WebViewLogin>() == true

    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank() && !isHome) {
            navController.navigateTopLevel(PulseDlRoute.Home)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = PulseDlRoute.Home,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable<PulseDlRoute.Home> {
                val homeViewModel: HomeViewModel = hiltViewModel()
                LaunchedEffect(sharedText) {
                    if (!sharedText.isNullOrBlank()) {
                        homeViewModel.onSharedTextReceived(sharedText)
                        onConsumeSharedText()
                    }
                }
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenSettings = { navController.navigateTopLevel(PulseDlRoute.Settings) },
                    onOpenQueue = { navController.navigateTopLevel(PulseDlRoute.Queue) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<PulseDlRoute.Queue> {
                val queueViewModel: QueueViewModel = hiltViewModel()
                QueueScreen(
                    viewModel = queueViewModel,
                    onOpenSettings = { navController.navigateTopLevel(PulseDlRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<PulseDlRoute.Commands> {
                val commandsViewModel: CustomCommandsViewModel = hiltViewModel()
                CustomCommandsScreen(
                    viewModel = commandsViewModel,
                    onOpenSettings = { navController.navigateTopLevel(PulseDlRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<PulseDlRoute.History> {
                val historyViewModel: HistoryViewModel = hiltViewModel()
                HistoryScreen(
                    viewModel = historyViewModel,
                    onOpenSettings = { navController.navigateTopLevel(PulseDlRoute.Settings) },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<PulseDlRoute.Settings> {
                val settingsViewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenWebViewLogin = {
                        navController.navigate(PulseDlRoute.WebViewLogin) {
                            launchSingleTop = true
                        }
                    },
                    bottomBarPadding = PaddingValues(bottom = 92.dp),
                )
            }
            composable<PulseDlRoute.WebViewLogin> {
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
                    onClick = { if (!isHome) navController.navigateTopLevel(PulseDlRoute.Home) },
                )
                ToolbarNavIcon(
                    selected = isQueue,
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = stringResource(R.string.nav_queue),
                    badgeCount = activeDownloadCount,
                    onClick = { if (!isQueue) navController.navigateTopLevel(PulseDlRoute.Queue) },
                )
                ToolbarNavIcon(
                    selected = isCommands,
                    icon = Icons.Rounded.Terminal,
                    contentDescription = stringResource(R.string.nav_commands),
                    onClick = { if (!isCommands) navController.navigateTopLevel(PulseDlRoute.Commands) },
                )
                ToolbarNavIcon(
                    selected = isHistory,
                    icon = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.nav_history),
                    onClick = { if (!isHistory) navController.navigateTopLevel(PulseDlRoute.History) },
                )
                ToolbarNavIcon(
                    selected = isSettings,
                    icon = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                    onClick = { if (!isSettings) navController.navigateTopLevel(PulseDlRoute.Settings) },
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

private fun NavHostController.navigateTopLevel(route: PulseDlRoute) {
    navigate(route) {
        popUpTo(PulseDlRoute.Home) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
