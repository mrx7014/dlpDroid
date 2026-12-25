package com.dlpdroid.app.feature.settings

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.dlpdroid.app.R
import com.dlpdroid.app.core.ui.components.ExpressiveWavyProgress
import com.dlpdroid.app.core.util.NetscapeCookieFormatter
import kotlinx.coroutines.launch

private val QUICK_LOGIN_SITES = listOf(
    "YouTube" to "https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fm.youtube.com%2F",
    "X / Twitter" to "https://x.com/i/flow/login",
    "Instagram" to "https://www.instagram.com/accounts/login/",
    "TikTok" to "https://www.tiktok.com/login",
    "Twitch" to "https://www.twitch.tv/login",
    "Vimeo" to "https://vimeo.com/log_in",
)

private val CORE_YOUTUBE_ORIGINS = listOf(
    "https://www.youtube.com",
    "https://m.youtube.com",
    "https://music.youtube.com",
    "https://youtube.com",
    "https://accounts.google.com",
    "https://www.google.com",
    "https://google.com",
)

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebViewLoginScreen(
    onSaveNetscapeCookies: suspend (netscapeContent: String) -> Boolean,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var urlInput by remember { mutableStateOf(QUICK_LOGIN_SITES.first().second) }
    var pageProgress by remember { mutableIntStateOf(0) }
    val visitedOrigins = remember { mutableStateListOf<String>() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun navigateToUrl(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
        urlInput = normalized
        webViewRef?.loadUrl(normalized)
    }

    fun captureAndSaveCookies() {
        scope.launch {
            val cookieManager = CookieManager.getInstance()
            cookieManager.flush()

            val candidateOrigins = LinkedHashSet<String>()
            candidateOrigins.addAll(CORE_YOUTUBE_ORIGINS)
            candidateOrigins.addAll(visitedOrigins)
            webViewRef?.url?.takeIf { it.isNotBlank() }?.let { candidateOrigins.add(it) }
            if (urlInput.isNotBlank()) candidateOrigins.add(urlInput)

            // Also add root domains for every visited host so subdomain cookies are captured
            val expandedOrigins = LinkedHashSet<String>(candidateOrigins)
            for (origin in candidateOrigins) {
                val host = NetscapeCookieFormatter.extractNormalizedHost(origin) ?: continue
                expandedOrigins.add("https://$host")
                NetscapeCookieFormatter.rootDomainOf(host)?.let { root ->
                    expandedOrigins.add("https://$root")
                    expandedOrigins.add("https://www.$root")
                }
            }

            val cookieMap = LinkedHashMap<String, String>()
            for (origin in expandedOrigins) {
                val rawCookie = cookieManager.getCookie(origin)
                if (!rawCookie.isNullOrBlank()) {
                    cookieMap[origin] = rawCookie
                }
            }

            val export = NetscapeCookieFormatter.buildNetscapeCookies(cookieMap)
            if (export.cookieCount <= 0) {
                snackbarHostState.showSnackbar(context.getString(R.string.webview_login_no_cookies))
                return@launch
            }

            val saved = onSaveNetscapeCookies(export.content)
            if (saved) {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.webview_login_captured_snackbar, export.cookieCount),
                )
                onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.webview_login_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_close),
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = ::captureAndSaveCookies,
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Icon(Icons.Rounded.Cookie, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.webview_login_capture))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = { Text(stringResource(R.string.webview_login_url_hint)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go,
                        ),
                        keyboardActions = KeyboardActions(onGo = { navigateToUrl(urlInput) }),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { webViewRef?.reload() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QUICK_LOGIN_SITES.forEach { (label, siteUrl) ->
                        AssistChip(
                            onClick = { navigateToUrl(siteUrl) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            if (pageProgress in 1..99) {
                ExpressiveWavyProgress(progressFraction = pageProgress / 100f)
            }

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    WebView(ctx).apply {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val nextUrl = request?.url?.toString().orEmpty()
                                if (nextUrl.startsWith("http://") || nextUrl.startsWith("https://")) {
                                    urlInput = nextUrl
                                    if (nextUrl !in visitedOrigins) visitedOrigins.add(nextUrl)
                                    return false
                                }
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (!url.isNullOrBlank()) {
                                    urlInput = url
                                    if (url !in visitedOrigins) visitedOrigins.add(url)
                                }
                                CookieManager.getInstance().flush()
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress
                            }
                        }

                        webViewRef = this
                        loadUrl(urlInput)
                    }
                },
            )
        }
    }
}
