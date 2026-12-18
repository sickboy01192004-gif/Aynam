package com.mahmoudgerman.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.mahmoudgerman.app.ui.components.SpeakButton
import com.mahmoudgerman.app.ui.components.VocabVisual
import com.mahmoudgerman.app.ui.components.accentColor
import com.mahmoudgerman.app.ui.components.containerColor
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors

private enum class QuizMode { DE_TO_AR, AR_TO_DE }

private data class QuizRoundItem(
    val word: VocabWord,
    val options: List<VocabWord>
)

private fun buildQuickQuizRound(roundSize: Int = 8): List<QuizRoundItem> {
    val all = VocabData.allWords
    // Always prioritize several illustrated words so the artwork shines in every round
    val featured = VocabData.illustratedWords.shuffled().take(4)
    val others = all.filterNot { it in featured }.shuffled().take(roundSize - featured.size)
    val selected = (featured + others).shuffled()
    return selected.map { target ->
        val distractors = all.filter { it.id != target.id }.shuffled().take(3)
        QuizRoundItem(target, (distractors + target).shuffled())
    }
}

@Composable
fun QuickQuizScreen(
    progress: LearningProgress,
    onSpeak: (String) -> Unit,
    onAnswerRecorded: (Boolean) -> Unit,
    onQuizFinished: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    var mode by remember { mutableStateOf(QuizMode.DE_TO_AR) }
    var questions by remember { mutableStateOf(buildQuickQuizRound()) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var roundFinished by remember { mutableStateOf(false) }
    val missedWords = remember { mutableStateListOf<VocabWord>() }

    fun restart(newMode: QuizMode = mode) {
        mode = newMode
        questions = buildQuickQuizRound()
        questionIndex = 0
        selectedOptionId = null
        score = 0
        roundFinished = false
        missedWords.clear()
    }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.quiz_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.quiz_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = articleColors.goldContainer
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
                            text = "${progress.currentStreak}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Direction toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = mode == QuizMode.DE_TO_AR,
                    onClick = { if (mode != QuizMode.DE_TO_AR) restart(QuizMode.DE_TO_AR) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("quiz_mode_de_ar")
                ) {
                    Text(stringResource(R.string.quiz_mode_de_ar))
                }
                SegmentedButton(
                    selected = mode == QuizMode.AR_TO_DE,
                    onClick = { if (mode != QuizMode.AR_TO_DE) restart(QuizMode.AR_TO_DE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("quiz_mode_ar_de")
                ) {
                    Text(stringResource(R.string.quiz_mode_ar_de))
                }
            }

            if (roundFinished) {
                QuizSummaryCard(
                    score = score,
                    total = questions.size,
                    bestPercent = progress.bestQuizPercent,
                    missedWords = missedWords.toList(),
                    onSpeak = onSpeak,
                    onRestart = { restart() }
                )
            } else {
                val item = questions[questionIndex]
                val fraction = (questionIndex + 1).toFloat() / questions.size

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.quiz_question_progress, questionIndex + 1, questions.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = articleColors.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$score صحيحة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }

                AnimatedContent(
                    targetState = item,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "quiz_q"
                ) { currentItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, articleColors.cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VocabVisual(
                                word = currentItem.word,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                                shape = RoundedCornerShape(18.dp),
                                iconSize = 48.dp,
                                tintByArticle = mode == QuizMode.DE_TO_AR
                            )

                            if (mode == QuizMode.DE_TO_AR) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ArticleBadge(article = currentItem.word.article)
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = currentItem.word.german,
                                            fontFamily = GermanFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 28.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    SpeakButton(
                                        onClick = { onSpeak(currentItem.word.withArticle) },
                                        containerColor = currentItem.word.article.containerColor(),
                                        contentColor = currentItem.word.article.accentColor(),
                                        testTag = "quiz_speak_button"
                                    )
                                }
                                Text(
                                    text = "اختر المعنى العربي الصحيح",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = currentItem.word.arabic,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "اختر الكلمة الألمانية الصحيحة مع أداتها",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Options
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.options.forEach { option ->
                        val isAnswered = selectedOptionId != null
                        val isSelected = selectedOptionId == option.id
                        val isCorrectOption = option.id == item.word.id

                        val bgColor by animateColorAsState(
                            targetValue = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isCorrectOption -> articleColors.successContainer
                                isSelected && !isCorrectOption -> articleColors.dieContainer
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            },
                            label = "opt_bg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                !isAnswered -> articleColors.cardBorder
                                isCorrectOption -> articleColors.success
                                isSelected && !isCorrectOption -> articleColors.die
                                else -> articleColors.cardBorder.copy(alpha = 0.5f)
                            },
                            label = "opt_border"
                        )

                        Surface(
                            onClick = {
                                if (!isAnswered) {
                                    selectedOptionId = option.id
                                    val correct = option.id == item.word.id
                                    if (correct) score++ else missedWords.add(item.word)
                                    onAnswerRecorded(correct)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("quiz_option_${option.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = bgColor,
                            border = BorderStroke(if (isAnswered && (isCorrectOption || isSelected)) 1.8.dp else 1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (mode == QuizMode.DE_TO_AR) {
                                    Text(
                                        text = option.arabic,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = option.withArticle,
                                            fontFamily = GermanFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                if (isAnswered && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "صحيح",
                                        tint = articleColors.success
                                    )
                                } else if (isAnswered && isSelected && !isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "خطأ",
                                        tint = articleColors.die
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedOptionId != null) {
                    val wasRight = selectedOptionId == item.word.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (wasRight) articleColors.successContainer else articleColors.dieContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (wasRight) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (wasRight) articleColors.success else articleColors.die
                            )
                            Text(
                                text = if (wasRight) {
                                    "${stringResource(R.string.quiz_correct_feedback)} (${item.word.withArticle} = ${item.word.arabic})"
                                } else {
                                    "${stringResource(R.string.quiz_wrong_feedback)} ${item.word.withArticle} — ${item.word.arabic}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (questionIndex < questions.lastIndex) {
                                questionIndex++
                                selectedOptionId = null
                            } else {
                                val pct = ((score * 100f) / questions.size).toInt()
                                onQuizFinished(pct)
                                roundFinished = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (questionIndex < questions.lastIndex) {
                                stringResource(R.string.action_next)
                            } else {
                                stringResource(R.string.test_finish)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuizSummaryCard(
    score: Int,
    total: Int,
    bestPercent: Int,
    missedWords: List<VocabWord>,
    onSpeak: (String) -> Unit,
    onRestart: () -> Unit
) {
    val articleColors = LocalArticleColors.current
    val pct = if (total == 0) 0 else ((score * 100f) / total).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, articleColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(articleColors.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = articleColors.gold,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = stringResource(R.string.quiz_complete_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "$score / $total  ($pct%)",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.quiz_best_score, maxOf(bestPercent, pct)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (missedWords.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "كلمات تستحق المراجعة:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    missedWords.forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ArticleBadge(article = w.article)
                                    Column {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = w.german,
                                                fontFamily = GermanFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                        }
                                        Text(
                                            text = w.arabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                SpeakButton(
                                    onClick = { onSpeak(w.withArticle) },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = w.article.accentColor()
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_restart_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.quiz_restart), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
