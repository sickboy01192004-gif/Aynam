package com.mahmoudgerman.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.mahmoudgerman.app.data.GermanArticle
import com.mahmoudgerman.app.data.LearningProgress
import com.mahmoudgerman.app.data.VocabData
import com.mahmoudgerman.app.ui.components.SpeakButton
import com.mahmoudgerman.app.ui.components.VocabVisual
import com.mahmoudgerman.app.ui.components.accentColor
import com.mahmoudgerman.app.ui.components.containerColor
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors

@Composable
fun ArticlesScreen(
    progress: LearningProgress,
    onSpeak: (String) -> Unit,
    onArticleAttempt: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    // Start with the 6 illustrated words first, followed by shuffled A1 nouns for endless smooth drilling
    val deck = remember {
        VocabData.illustratedWords.shuffled() +
            VocabData.allWords.filterNot { it.isIllustrated }.shuffled()
    }
    var index by remember { mutableIntStateOf(0) }
    var selectedArticle by remember { mutableStateOf<GermanArticle?>(null) }
    val word = deck[index % deck.size]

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
                        text = stringResource(R.string.articles_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.articles_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.articles_accuracy, progress.articleAccuracyPercent),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Color Legend Strip (Bauhaus der / die / das memory system)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GermanArticle.entries.forEach { article ->
                    val accent = article.accentColor()
                    val bg = article.containerColor()
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Spacer(Modifier.size(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = article.label,
                                    fontFamily = GermanFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = accent
                                )
                            }
                            Spacer(Modifier.size(5.dp))
                            Text(
                                text = article.arabicName,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Trainer Card
            AnimatedContent(
                targetState = word,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "article_word"
            ) { currentWord ->
                val isAnswered = selectedArticle != null
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (isAnswered) 2.dp else 1.dp,
                        color = if (isAnswered) currentWord.article.accentColor() else articleColors.cardBorder
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.articles_prompt),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        VocabVisual(
                            word = currentWord,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f),
                            shape = RoundedCornerShape(22.dp),
                            iconSize = 58.dp,
                            tintByArticle = isAnswered
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isAnswered) currentWord.article.containerColor() else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (isAnswered) currentWord.article.accentColor() else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Text(
                                            text = if (isAnswered) currentWord.article.label else "___",
                                            fontFamily = GermanFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 24.sp,
                                            color = if (isAnswered) currentWord.article.accentColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = currentWord.german,
                                        fontFamily = GermanFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 28.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (isAnswered) {
                                SpeakButton(
                                    onClick = { onSpeak(currentWord.withArticle) },
                                    containerColor = currentWord.article.containerColor(),
                                    contentColor = currentWord.article.accentColor(),
                                    testTag = "article_speak_button"
                                )
                            }
                        }

                        Text(
                            text = "${currentWord.arabic}  •  الجمع: ${currentWord.plural}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3 Big Color-Coded Article Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GermanArticle.entries.forEach { article ->
                    val accent = article.accentColor()
                    val isAnswered = selectedArticle != null
                    val isCorrect = article == word.article
                    val isChosen = selectedArticle == article

                    val btnContainer = when {
                        !isAnswered -> accent
                        isCorrect -> accent
                        isChosen && !isCorrect -> articleColors.die.copy(alpha = 0.25f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val btnContent = when {
                        !isAnswered -> Color.White
                        isCorrect -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Button(
                        onClick = {
                            if (!isAnswered) {
                                selectedArticle = article
                                onArticleAttempt(article == word.article)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .testTag("article_btn_${article.label}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = btnContainer,
                            contentColor = btnContent
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (!isAnswered) 2.dp else 0.dp
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = article.label,
                                    fontFamily = GermanFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                )
                            }
                            Text(
                                text = article.arabicName,
                                style = MaterialTheme.typography.labelSmall,
                                color = btnContent.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Grammar Tip Feedback
            AnimatedVisibility(visible = selectedArticle != null) {
                val chosen = selectedArticle ?: return@AnimatedVisibility
                val wasRight = chosen == word.article
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (wasRight) articleColors.successContainer else word.article.containerColor(),
                        border = BorderStroke(
                            1.dp,
                            if (wasRight) articleColors.success.copy(alpha = 0.45f) else word.article.accentColor().copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (wasRight) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = if (wasRight) articleColors.success else articleColors.die
                                )
                                Text(
                                    text = if (wasRight) {
                                        stringResource(R.string.articles_correct)
                                    } else {
                                        stringResource(R.string.articles_wrong, word.withArticle)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = articleColors.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${stringResource(R.string.articles_tip_label)} ${word.grammarTip}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            selectedArticle = null
                            index++
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("article_next_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_next),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
