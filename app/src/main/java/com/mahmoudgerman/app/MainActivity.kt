package com.mahmoudgerman.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tag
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.mahmoudgerman.app.data.ProgressStore
import com.mahmoudgerman.app.ui.components.rememberGermanSpeaker
import com.mahmoudgerman.app.ui.screens.ArticlesScreen
import com.mahmoudgerman.app.ui.screens.FlashcardsScreen
import com.mahmoudgerman.app.ui.screens.ListScreen
import com.mahmoudgerman.app.ui.screens.QuickQuizScreen
import com.mahmoudgerman.app.ui.screens.TestsScreen
import com.mahmoudgerman.app.ui.theme.MahmoudGermanTheme
import kotlinx.coroutines.launch

enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    FLASHCARDS(
        labelRes = R.string.nav_flashcards,
        selectedIcon = Icons.Rounded.Style,
        unselectedIcon = Icons.Outlined.Style,
        testTag = "nav_flashcards"
    ),
    QUIZ(
        labelRes = R.string.nav_quiz,
        selectedIcon = Icons.Rounded.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_quiz"
    ),
    ARTICLES(
        labelRes = R.string.nav_articles,
        selectedIcon = Icons.Rounded.Tag,
        unselectedIcon = Icons.Outlined.Tag,
        testTag = "nav_articles"
    ),
    TESTS(
        labelRes = R.string.nav_tests,
        selectedIcon = Icons.Rounded.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_tests"
    ),
    LIST(
        labelRes = R.string.nav_list,
        selectedIcon = Icons.Rounded.FormatListBulleted,
        unselectedIcon = Icons.Outlined.FormatListBulleted,
        testTag = "nav_list"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MahmoudGermanTheme {
                MahmoudGermanApp()
            }
        }
    }
}

@Composable
fun MahmoudGermanApp() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context) }
    val progress by store.progress.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ttsUnavailableText = stringResource(R.string.tts_unavailable)

    val speaker = rememberGermanSpeaker(
        onUnavailable = {
            scope.launch {
                snackbarHostState.showSnackbar(ttsUnavailableText)
            }
        }
    )

    var currentTab by rememberSaveable { mutableStateOf(AppTab.FLASHCARDS) }

    BackHandler(enabled = currentTab != AppTab.FLASHCARDS) {
        currentTab = AppTab.FLASHCARDS
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Spacer(Modifier.height(16.dp))
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content"
                        ) { tab ->
                            when (tab) {
                                AppTab.FLASHCARDS -> FlashcardsScreen(
                                    progress = progress,
                                    onSpeak = { speaker.speak(it) },
                                    onMarkMastered = { store.markMastered(it) },
                                    onMarkReview = { store.markNeedsReview(it) },
                                    onNavigateToQuiz = { currentTab = AppTab.QUIZ }
                                )

                                AppTab.QUIZ -> QuickQuizScreen(
                                    progress = progress,
                                    onSpeak = { speaker.speak(it) },
                                    onAnswerRecorded = { store.recordAnswerStreak(it) },
                                    onQuizFinished = { store.recordQuizResult(it) }
                                )

                                AppTab.ARTICLES -> ArticlesScreen(
                                    progress = progress,
                                    onSpeak = { speaker.speak(it) },
                                    onArticleAttempt = { store.recordArticleAttempt(it) }
                                )

                                AppTab.TESTS -> TestsScreen(
                                    progress = progress,
                                    onSpeak = { speaker.speak(it) },
                                    onTestCompleted = { type, score, total ->
                                        store.recordTestScore(type, score, total)
                                    }
                                )

                                AppTab.LIST -> ListScreen(
                                    progress = progress,
                                    onSpeak = { speaker.speak(it) },
                                    onToggleMastered = { store.toggleMastered(it) },
                                    onResetProgress = { store.resetAll() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
