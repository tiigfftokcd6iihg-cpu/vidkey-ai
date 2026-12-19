package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppDestination
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.viewmodel.VidKeyViewModel
import kotlinx.coroutines.launch

@Composable
fun VidKeyApp(viewModel: VidKeyViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val urlInput by viewModel.urlInput.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeDestination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val selectedAnalysis by viewModel.selectedAnalysis.collectAsStateWithLifecycle()
    val resultTab by viewModel.resultTab.collectAsStateWithLifecycle()
    val transcriptQuery by viewModel.transcriptQuery.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()

    fun copyToClipboard(label: String, text: String, feedback: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(feedback)
        }
    }

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        if (clipText.isBlank()) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(context.getString(R.string.msg_clipboard_empty))
            }
        } else {
            viewModel.onUrlInputChanged(clipText)
        }
    }

    fun shareText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, context.getString(R.string.action_share))
        runCatching { context.startActivity(chooser) }
    }

    fun openExternalUrl(url: String) {
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(viewIntent) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && selectedAnalysis == null) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = activeDestination == AppDestination.HOME,
                            onClick = { viewModel.selectDestination(AppDestination.HOME) },
                            icon = {
                                Icon(
                                    imageVector = if (activeDestination == AppDestination.HOME) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = stringResource(R.string.nav_scan)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_scan)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = CyanContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_home_item")
                        )
                        NavigationBarItem(
                            selected = activeDestination == AppDestination.HISTORY,
                            onClick = { viewModel.selectDestination(AppDestination.HISTORY) },
                            icon = {
                                Icon(
                                    imageVector = if (activeDestination == AppDestination.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                    contentDescription = stringResource(R.string.nav_history)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = CyanContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_history_item")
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
                if (useNavigationRail && selectedAnalysis == null) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavigationRailItem(
                            selected = activeDestination == AppDestination.HOME,
                            onClick = { viewModel.selectDestination(AppDestination.HOME) },
                            icon = {
                                Icon(
                                    imageVector = if (activeDestination == AppDestination.HOME) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = stringResource(R.string.nav_scan)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_scan)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = CyanContainer
                            ),
                            modifier = Modifier.testTag("rail_home_item")
                        )
                        NavigationRailItem(
                            selected = activeDestination == AppDestination.HISTORY,
                            onClick = { viewModel.selectDestination(AppDestination.HISTORY) },
                            icon = {
                                Icon(
                                    imageVector = if (activeDestination == AppDestination.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                    contentDescription = stringResource(R.string.nav_history)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = CyanContainer
                            ),
                            modifier = Modifier.testTag("rail_history_item")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val activeResult = selectedAnalysis
                    if (activeResult != null) {
                        ResultScreen(
                            analysis = activeResult,
                            selectedTab = resultTab,
                            transcriptQuery = transcriptQuery,
                            onSelectTab = viewModel::selectResultTab,
                            onTranscriptQueryChanged = viewModel::onTranscriptQueryChanged,
                            onCopyPassword = { password ->
                                copyToClipboard(
                                    label = "Password",
                                    text = password,
                                    feedback = "${context.getString(R.string.msg_copied_password)}: $password"
                                )
                            },
                            onCopyAllPasswords = {
                                val text = activeResult.allPasswords.joinToString("\n") {
                                    "${it.value} (${it.timestamp})"
                                }
                                copyToClipboard(
                                    label = "All Passwords",
                                    text = text,
                                    feedback = context.getString(R.string.msg_copied_all_passwords)
                                )
                            },
                            onCopySummary = {
                                copyToClipboard(
                                    label = "Summary",
                                    text = activeResult.summaryTldr,
                                    feedback = context.getString(R.string.msg_copied_summary)
                                )
                            },
                            onCopyTranscript = {
                                val full = activeResult.transcript.joinToString("\n") {
                                    "[${it.timestamp}] ${it.text}"
                                }
                                copyToClipboard(
                                    label = "Transcript",
                                    text = full,
                                    feedback = context.getString(R.string.msg_copied_transcript)
                                )
                            },
                            onShare = { shareText(viewModel.buildShareSummary(activeResult)) },
                            onOpenVideo = { openExternalUrl(activeResult.videoUrl) },
                            onBack = viewModel::closeAnalysis
                        )
                    } else {
                        AnimatedContent(
                            targetState = activeDestination,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "destination_switch"
                        ) { destination ->
                            when (destination) {
                                AppDestination.HOME -> HomeScreen(
                                    urlInput = urlInput,
                                    uiState = uiState,
                                    recentItems = historyItems,
                                    isSampleMode = viewModel.isSampleMode,
                                    onUrlChanged = viewModel::onUrlInputChanged,
                                    onPasteClicked = ::pasteFromClipboard,
                                    onClearClicked = viewModel::clearUrlInput,
                                    onAnalyzeClicked = viewModel::analyzeCurrentUrl,
                                    onSampleLinkClicked = viewModel::analyzeUrl,
                                    onOpenAnalysis = viewModel::openAnalysis,
                                    onSeeAllHistory = { viewModel.selectDestination(AppDestination.HISTORY) }
                                )

                                AppDestination.HISTORY -> HistoryScreen(
                                    items = historyItems,
                                    searchQuery = historyQuery,
                                    onSearchQueryChanged = viewModel::onHistoryQueryChanged,
                                    onOpenAnalysis = viewModel::openAnalysis,
                                    onDeleteAnalysis = { id ->
                                        viewModel.deleteAnalysis(id)
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(context.getString(R.string.msg_deleted))
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
