package com.mahmoudgerman.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import com.mahmoudgerman.app.data.VocabWord
import com.mahmoudgerman.app.ui.components.ArticleBadge
import com.mahmoudgerman.app.ui.components.IllustratedPill
import com.mahmoudgerman.app.ui.components.SpeakButton
import com.mahmoudgerman.app.ui.components.VocabVisual
import com.mahmoudgerman.app.ui.components.accentColor
import com.mahmoudgerman.app.ui.components.containerColor
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors

private enum class ListFilter {
    ALL, ILLUSTRATED, DER, DIE, DAS, MASTERED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    progress: LearningProgress,
    onSpeak: (String) -> Unit,
    onToggleMastered: (String) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ListFilter.ALL) }
    var selectedWord by remember { mutableStateOf<VocabWord?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val filteredWords by remember(query, filter, progress.masteredIds) {
        derivedStateOf {
            val q = query.trim().lowercase()
            VocabData.allWords.filter { word ->
                val matchesFilter = when (filter) {
                    ListFilter.ALL -> true
                    ListFilter.ILLUSTRATED -> word.isIllustrated
                    ListFilter.DER -> word.article == GermanArticle.DER
                    ListFilter.DIE -> word.article == GermanArticle.DIE
                    ListFilter.DAS -> word.article == GermanArticle.DAS
                    ListFilter.MASTERED -> word.id in progress.masteredIds
                }
                val matchesQuery = q.isEmpty() ||
                    word.german.lowercase().contains(q) ||
                    word.withArticle.lowercase().contains(q) ||
                    word.plural.lowercase().contains(q) ||
                    word.arabic.contains(q)
                matchesFilter && matchesQuery
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.list_reset_title)) },
            text = { Text(stringResource(R.string.list_reset_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = articleColors.die)
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val sheetWord = selectedWord
    if (sheetWord != null) {
        val isMastered = sheetWord.id in progress.masteredIds
        ModalBottomSheet(
            onDismissRequest = { selectedWord = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            WordDetailSheet(
                word = sheetWord,
                isMastered = isMastered,
                onSpeak = onSpeak,
                onToggleMastered = { onToggleMastered(sheetWord.id) }
            )
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.list_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${progress.masteredIds.size} / ${VocabData.allWords.size} محفوظة  •  ${stringResource(R.string.list_subtitle)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.testTag("reset_progress_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.list_reset_progress),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Search bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.list_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = articleColors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("list_search_input")
            )

            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == ListFilter.ALL,
                    onClick = { filter = ListFilter.ALL },
                    label = { Text(stringResource(R.string.list_filter_all)) }
                )
                FilterChip(
                    selected = filter == ListFilter.ILLUSTRATED,
                    onClick = { filter = ListFilter.ILLUSTRATED },
                    label = { Text("${stringResource(R.string.list_filter_illustrated)} (6)") }
                )
                FilterChip(
                    selected = filter == ListFilter.DER,
                    onClick = { filter = ListFilter.DER },
                    label = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text("der", fontFamily = GermanFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                FilterChip(
                    selected = filter == ListFilter.DIE,
                    onClick = { filter = ListFilter.DIE },
                    label = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text("die", fontFamily = GermanFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                FilterChip(
                    selected = filter == ListFilter.DAS,
                    onClick = { filter = ListFilter.DAS },
                    label = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text("das", fontFamily = GermanFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                FilterChip(
                    selected = filter == ListFilter.MASTERED,
                    onClick = { filter = ListFilter.MASTERED },
                    label = { Text(stringResource(R.string.list_filter_mastered)) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredWords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, articleColors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.list_empty_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.list_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredWords, key = { it.id }) { word ->
                    val isMastered = word.id in progress.masteredIds
                    VocabRowCard(
                        word = word,
                        isMastered = isMastered,
                        onOpenDetail = { selectedWord = word },
                        onSpeak = { onSpeak(word.withArticle) },
                        onToggleMastered = { onToggleMastered(word.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun VocabRowCard(
    word: VocabWord,
    isMastered: Boolean,
    onOpenDetail: () -> Unit,
    onSpeak: () -> Unit,
    onToggleMastered: () -> Unit
) {
    val articleColors = LocalArticleColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("vocab_row_${word.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMastered) 1.3.dp else 1.dp,
            color = if (isMastered) articleColors.success.copy(alpha = 0.45f) else articleColors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VocabVisual(
                word = word,
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(15.dp),
                iconSize = 26.dp,
                tintByArticle = true
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArticleBadge(article = word.article)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = word.german,
                            fontFamily = GermanFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (word.isIllustrated) IllustratedPill()
                }
                Text(
                    text = word.arabic,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${word.plural}  •  ${word.phoneticAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SpeakButton(
                    onClick = onSpeak,
                    containerColor = word.article.containerColor(),
                    contentColor = word.article.accentColor(),
                    testTag = "row_speak_${word.id}"
                )
                IconButton(
                    onClick = onToggleMastered,
                    modifier = Modifier.testTag("row_master_${word.id}")
                ) {
                    Icon(
                        imageVector = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isMastered) "إزالة من المحفوظة" else "إضافة للمحفوظة",
                        tint = if (isMastered) articleColors.success else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
private fun WordDetailSheet(
    word: VocabWord,
    isMastered: Boolean,
    onSpeak: (String) -> Unit,
    onToggleMastered: () -> Unit
) {
    val articleColors = LocalArticleColors.current
    val accent = word.article.accentColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArticleBadge(article = word.article, showArabic = true)
                if (word.isIllustrated) IllustratedPill()
            }
            SpeakButton(
                onClick = { onSpeak(word.withArticle) },
                containerColor = word.article.containerColor(),
                contentColor = accent
            )
        }

        VocabVisual(
            word = word,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f),
            shape = RoundedCornerShape(22.dp),
            iconSize = 56.dp,
            tintByArticle = true
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = word.withArticle,
                    fontFamily = GermanFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = word.arabic,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = "${stringResource(R.string.list_phonetic_label)} ${word.phoneticAr}  •  ${stringResource(R.string.flashcards_plural_label)} ${word.plural}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = articleColors.cardBorder)

        Surface(
            shape = RoundedCornerShape(16.dp),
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
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    SpeakButton(
                        onClick = { onSpeak(word.exampleDe) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = accent,
                        contentDescription = stringResource(R.string.action_speak_sentence)
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = word.exampleDe,
                        fontFamily = GermanFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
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
                text = "${stringResource(R.string.list_word_tip_title)}: ${word.grammarTip}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(
            onClick = onToggleMastered,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isMastered) MaterialTheme.colorScheme.surfaceVariant else articleColors.success,
                contentColor = if (isMastered) MaterialTheme.colorScheme.onSurface else Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isMastered) "مُدرَجة ضمن المحفوظة" else "تحديد ككلمة محفوظة",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
