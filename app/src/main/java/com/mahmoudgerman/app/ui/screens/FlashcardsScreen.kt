package com.mahmoudgerman.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.mahmoudgerman.app.data.LearningProgress
import com.mahmoudgerman.app.data.VocabData
import com.mahmoudgerman.app.data.VocabWord
import com.mahmoudgerman.app.ui.components.ArticleBadge
import com.mahmoudgerman.app.ui.components.IllustratedPill
import com.mahmoudgerman.app.ui.components.SpeakButton
import com.mahmoudgerman.app.ui.components.VocabVisual
import com.mahmoudgerman.app.ui.components.accentColor
import com.mahmoudgerman.app.ui.components.containerColor
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors

private enum class DeckFilter {
    ILLUSTRATED, ALL, REVIEW
}

@Composable
fun FlashcardsScreen(
    progress: LearningProgress,
    onSpeak: (String) -> Unit,
    onMarkMastered: (String) -> Unit,
    onMarkReview: (String) -> Unit,
    onNavigateToQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    var activeFilter by remember { mutableStateOf(DeckFilter.ILLUSTRATED) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var showArticleHint by remember { mutableStateOf(true) }

    val deck = remember(activeFilter, progress.reviewIds) {
        when (activeFilter) {
            DeckFilter.ILLUSTRATED -> VocabData.illustratedWords
            DeckFilter.ALL -> VocabData.allWords
            DeckFilter.REVIEW -> VocabData.allWords.filter { it.id in progress.reviewIds }
        }
    }

    val safeIndex = if (deck.isEmpty()) 0 else currentIndex.coerceIn(0, deck.lastIndex)
    val masteredTotal = progress.masteredIds.size
    val allTotal = VocabData.allWords.size
    val masteryFraction = if (allTotal == 0) 0f else masteredTotal.toFloat() / allTotal

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with greeting, streak badge, and XP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.flashcards_greeting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = articleColors.goldContainer,
                    border = BorderStroke(1.dp, articleColors.gold.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = articleColors.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${progress.totalXp} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Mastery Progress Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.86f)
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = articleColors.gold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "تقدّمك في الحفظ",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.flashcards_mastered_count, masteredTotal, allTotal),
                            style = MaterialTheme.typography.labelLarge,
                            color = articleColors.gold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { masteryFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = articleColors.gold,
                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            // Filter Chips + Article Hint toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = activeFilter == DeckFilter.ILLUSTRATED,
                    onClick = {
                        activeFilter = DeckFilter.ILLUSTRATED
                        currentIndex = 0
                        isFlipped = false
                    },
                    label = { Text(stringResource(R.string.flashcards_filter_illustrated)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("filter_illustrated")
                )
                FilterChip(
                    selected = activeFilter == DeckFilter.ALL,
                    onClick = {
                        activeFilter = DeckFilter.ALL
                        currentIndex = 0
                        isFlipped = false
                    },
                    label = {
                        Text("${stringResource(R.string.flashcards_filter_all)} (${VocabData.allWords.size})")
                    },
                    modifier = Modifier.testTag("filter_all")
                )
                FilterChip(
                    selected = activeFilter == DeckFilter.REVIEW,
                    onClick = {
                        activeFilter = DeckFilter.REVIEW
                        currentIndex = 0
                        isFlipped = false
                    },
                    label = {
                        Text("${stringResource(R.string.flashcards_filter_review)} (${progress.reviewIds.size})")
                    },
                    modifier = Modifier.testTag("filter_review")
                )
            }

            if (deck.isEmpty()) {
                EmptyReviewCard(onStartQuiz = onNavigateToQuiz)
            } else {
                val word = deck[safeIndex]
                val isMastered = word.id in progress.masteredIds

                // Deck counter + Article hint toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بطاقة ${safeIndex + 1} من ${deck.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { showArticleHint = !showArticleHint },
                        modifier = Modifier.testTag("toggle_article_hint")
                    ) {
                        Icon(
                            imageVector = if (showArticleHint) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showArticleHint) {
                                stringResource(R.string.flashcards_hide_article)
                            } else {
                                stringResource(R.string.flashcards_show_article)
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // 3D Flip Card
                AnimatedContent(
                    targetState = word,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "card_switch"
                ) { currentWord ->
                    FlippableVocabCard(
                        word = currentWord,
                        isFlipped = isFlipped,
                        isMastered = isMastered,
                        showArticleHint = showArticleHint,
                        onToggleFlip = { isFlipped = !isFlipped },
                        onSpeak = onSpeak
                    )
                }

                // Action Row: Mark Review / Prev / Next / Mark Mastered
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onMarkReview(word.id)
                            isFlipped = false
                            if (safeIndex < deck.lastIndex) currentIndex = safeIndex + 1
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("mark_review_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, articleColors.die.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = articleColors.die
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.flashcards_mark_review),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = {
                            onMarkMastered(word.id)
                            isFlipped = false
                            if (safeIndex < deck.lastIndex) currentIndex = safeIndex + 1
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("mark_mastered_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = articleColors.success,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.flashcards_mark_known),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Prev / Dots / Next controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (safeIndex > 0) {
                                currentIndex = safeIndex - 1
                                isFlipped = false
                            }
                        },
                        enabled = safeIndex > 0,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(),
                        modifier = Modifier.testTag("prev_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_previous)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val visibleDots = deck.take(10)
                        visibleDots.forEachIndexed { idx, item ->
                            val isCurrent = idx == safeIndex
                            val dotColor = when {
                                isCurrent -> word.article.accentColor()
                                item.id in progress.masteredIds -> articleColors.success.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (isCurrent) 22.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                        if (deck.size > 10) {
                            Text(
                                text = "+${deck.size - 10}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (safeIndex < deck.lastIndex) {
                                currentIndex = safeIndex + 1
                                isFlipped = false
                            }
                        },
                        enabled = safeIndex < deck.lastIndex,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(),
                        modifier = Modifier.testTag("next_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.action_next)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FlippableVocabCard(
    word: VocabWord,
    isFlipped: Boolean,
    isMastered: Boolean,
    showArticleHint: Boolean,
    onToggleFlip: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "flip_rotation"
    )
    val density = LocalDensity.current.density
    val articleAccent = word.article.accentColor()
    val articleColors = LocalArticleColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onToggleFlip)
            .testTag("flashcard_container"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            width = if (isFlipped) 1.8.dp else 1.2.dp,
            color = if (isFlipped) articleAccent.copy(alpha = 0.6f) else articleColors.cardBorder
        )
    ) {
        if (rotation <= 90f) {
            // FRONT FACE
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showArticleHint) {
                            ArticleBadge(article = word.article, showArabic = true)
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "??? الأداة مخفية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (word.isIllustrated) IllustratedPill()
                    }
                    if (isMastered) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "محفوظة",
                            tint = articleColors.success,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                VocabVisual(
                    word = word,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f),
                    shape = RoundedCornerShape(22.dp),
                    iconSize = 64.dp,
                    tintByArticle = showArticleHint
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = if (showArticleHint) word.withArticle else word.german,
                                fontFamily = GermanFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                lineHeight = 36.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = word.phoneticAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SpeakButton(
                        onClick = { onSpeak(word.withArticle) },
                        containerColor = if (showArticleHint) word.article.containerColor() else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (showArticleHint) articleAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                        testTag = "flashcard_speak_button"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flip,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_flip_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // BACK FACE (mirrored rotationY = 180f so text reads properly!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArticleBadge(article = word.article, showArabic = true)
                    SpeakButton(
                        onClick = { onSpeak(word.withArticle) },
                        containerColor = word.article.containerColor(),
                        contentColor = articleAccent,
                        testTag = "flashcard_back_speak_button"
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = word.arabic,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = word.withArticle,
                        fontFamily = GermanFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = articleAccent
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.flashcards_plural_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = word.plural,
                                fontFamily = GermanFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider(color = articleColors.cardBorder)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = word.article.containerColor().copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.flashcards_example_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = articleAccent,
                                fontWeight = FontWeight.Bold
                            )
                            SpeakButton(
                                onClick = { onSpeak(word.exampleDe) },
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = articleAccent,
                                contentDescription = stringResource(R.string.action_speak_sentence),
                                testTag = "flashcard_speak_sentence_button"
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = word.exampleDe,
                                fontFamily = GermanFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = word.exampleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "💡 ${word.grammarTip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EmptyReviewCard(onStartQuiz: () -> Unit) {
    val articleColors = LocalArticleColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, articleColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(articleColors.successContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = articleColors.success,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = stringResource(R.string.flashcards_empty_review_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.flashcards_empty_review_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onStartQuiz,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.quiz_title))
            }
        }
    }
}
