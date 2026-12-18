package com.mahmoudgerman.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.mahmoudgerman.app.data.TestType
import com.mahmoudgerman.app.data.VocabData
import com.mahmoudgerman.app.data.VocabWord
import com.mahmoudgerman.app.ui.components.SpeakButton
import com.mahmoudgerman.app.ui.components.VocabVisual
import com.mahmoudgerman.app.ui.components.accentColor
import com.mahmoudgerman.app.ui.components.containerColor
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors

private data class ExamQuestion(
    val word: VocabWord,
    val promptText: String,
    val promptIsLtr: Boolean,
    val subPrompt: String,
    val options: List<String>,
    val optionsAreLtr: Boolean,
    val correctOption: String,
    val showImage: Boolean = true
)

private data class ExamAnswerRecord(
    val question: ExamQuestion,
    val chosen: String
) {
    val isCorrect: Boolean get() = chosen == question.correctOption
}

private fun generateExam(type: TestType): List<ExamQuestion> {
    val all = VocabData.allWords
    return when (type) {
        TestType.ILLUSTRATED -> VocabData.illustratedWords.shuffled().mapIndexed { idx, word ->
            if (idx % 2 == 0) {
                val opts = (all.filter { it.id != word.id }.shuffled().take(3).map { it.arabic } + word.arabic).shuffled()
                ExamQuestion(
                    word = word,
                    promptText = word.withArticle,
                    promptIsLtr = true,
                    subPrompt = "ما معنى هذه الكلمة المصوّرة؟",
                    options = opts,
                    optionsAreLtr = false,
                    correctOption = word.arabic,
                    showImage = true
                )
            } else {
                ExamQuestion(
                    word = word,
                    promptText = word.german,
                    promptIsLtr = true,
                    subPrompt = "اختر أداة التعريف الصحيحة (${word.arabic})",
                    options = listOf("der", "die", "das"),
                    optionsAreLtr = true,
                    correctOption = word.article.label,
                    showImage = true
                )
            }
        }

        TestType.ARTICLES -> (VocabData.illustratedWords.shuffled().take(4) +
            all.filterNot { it.isIllustrated }.shuffled().take(4)).shuffled().map { word ->
            ExamQuestion(
                word = word,
                promptText = word.german,
                promptIsLtr = true,
                subPrompt = "اختر الأداة الصحيحة • ${word.arabic}",
                options = listOf("der", "die", "das"),
                optionsAreLtr = true,
                correctOption = word.article.label,
                showImage = true
            )
        }

        TestType.REVERSE -> all.shuffled().take(type.questionCount).map { word ->
            val opts = (all.filter { it.id != word.id }.shuffled().take(3).map { it.withArticle } + word.withArticle).shuffled()
            ExamQuestion(
                word = word,
                promptText = word.arabic,
                promptIsLtr = false,
                subPrompt = "اختر الترجمة الألمانية مع الأداة الصحيحة",
                options = opts,
                optionsAreLtr = true,
                correctOption = word.withArticle,
                showImage = word.isIllustrated
            )
        }

        TestType.MIXED -> all.shuffled().take(type.questionCount).mapIndexed { idx, word ->
            when (idx % 3) {
                0 -> {
                    val opts = (all.filter { it.id != word.id }.shuffled().take(3).map { it.arabic } + word.arabic).shuffled()
                    ExamQuestion(
                        word = word,
                        promptText = word.withArticle,
                        promptIsLtr = true,
                        subPrompt = "اختر المعنى العربي الصحيح",
                        options = opts,
                        optionsAreLtr = false,
                        correctOption = word.arabic,
                        showImage = word.isIllustrated
                    )
                }
                1 -> ExamQuestion(
                    word = word,
                    promptText = word.german,
                    promptIsLtr = true,
                    subPrompt = "اختر أداة التعريف المناسبة (${word.arabic})",
                    options = listOf("der", "die", "das"),
                    optionsAreLtr = true,
                    correctOption = word.article.label,
                    showImage = word.isIllustrated
                )
                else -> {
                    val validPlurals = all.filter { it.id != word.id && !it.plural.startsWith("—") }.shuffled().take(3).map { it.plural }
                    val opts = (validPlurals + word.plural).distinct().shuffled()
                    ExamQuestion(
                        word = word,
                        promptText = word.withArticle,
                        promptIsLtr = true,
                        subPrompt = "ما صيغة الجمع الصحيحة لكلمة ${word.arabic}؟",
                        options = opts,
                        optionsAreLtr = true,
                        correctOption = word.plural,
                        showImage = false
                    )
                }
            }
        }
    }
}

@Composable
fun TestsScreen(
    progress: LearningProgress,
    onSpeak: (String) -> Unit,
    onTestCompleted: (TestType, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTest by remember { mutableStateOf<TestType?>(null) }
    var examQuestions by remember { mutableStateOf<List<ExamQuestion>>(emptyList()) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var chosenOption by remember { mutableStateOf<String?>(null) }
    val records = remember { mutableStateListOf<ExamAnswerRecord>() }
    var showResults by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    fun startTest(type: TestType) {
        activeTest = type
        examQuestions = generateExam(type)
        currentIdx = 0
        chosenOption = null
        records.clear()
        showResults = false
    }

    val runningTest = activeTest
    if (runningTest != null) {
        BackHandler {
            if (showResults) {
                activeTest = null
            } else {
                showExitConfirm = true
            }
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = { showExitConfirm = false },
                title = { Text(stringResource(R.string.test_exit_title)) },
                text = { Text(stringResource(R.string.test_exit_body)) },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitConfirm = false
                            activeTest = null
                        }
                    ) { Text(stringResource(R.string.action_confirm)) }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        if (showResults) {
            ExamResultScreen(
                records = records.toList(),
                onSpeak = onSpeak,
                onRetry = { startTest(runningTest) },
                onBackToDashboard = { activeTest = null },
                modifier = modifier
            )
        } else {
            ExamActiveScreen(
                questions = examQuestions,
                currentIndex = currentIdx,
                chosenOption = chosenOption,
                onSpeak = onSpeak,
                onExitRequest = { showExitConfirm = true },
                onSelectOption = { opt ->
                    if (chosenOption == null) {
                        chosenOption = opt
                        records.add(ExamAnswerRecord(examQuestions[currentIdx], opt))
                    }
                },
                onNext = {
                    if (currentIdx < examQuestions.lastIndex) {
                        currentIdx++
                        chosenOption = null
                    } else {
                        val correctCount = records.count { it.isCorrect }
                        onTestCompleted(runningTest, correctCount, examQuestions.size)
                        showResults = true
                    }
                },
                modifier = modifier
            )
        }
        return
    }

    // DASHBOARD
    val articleColors = LocalArticleColors.current
    val totalStars = progress.testScores.values.sumOf { it.stars }
    val maxStars = TestType.entries.size * 3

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.tests_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.tests_subtitle),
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
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = articleColors.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$totalStars / $maxStars",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            TestCardItem(
                title = stringResource(R.string.test_illustrated_title),
                description = stringResource(R.string.test_illustrated_desc),
                questionCount = TestType.ILLUSTRATED.questionCount,
                icon = Icons.Rounded.AutoAwesome,
                accentColor = articleColors.gold,
                containerColor = articleColors.goldContainer,
                bestScore = progress.testScores[TestType.ILLUSTRATED.id],
                testTag = "start_test_illustrated",
                onStart = { startTest(TestType.ILLUSTRATED) }
            )

            TestCardItem(
                title = stringResource(R.string.test_articles_title),
                description = stringResource(R.string.test_articles_desc),
                questionCount = TestType.ARTICLES.questionCount,
                icon = Icons.Rounded.Style,
                accentColor = GermanArticle.DER.accentColor(),
                containerColor = GermanArticle.DER.containerColor(),
                bestScore = progress.testScores[TestType.ARTICLES.id],
                testTag = "start_test_articles",
                onStart = { startTest(TestType.ARTICLES) }
            )

            TestCardItem(
                title = stringResource(R.string.test_mixed_title),
                description = stringResource(R.string.test_mixed_desc),
                questionCount = TestType.MIXED.questionCount,
                icon = Icons.Rounded.Assignment,
                accentColor = GermanArticle.DAS.accentColor(),
                containerColor = GermanArticle.DAS.containerColor(),
                bestScore = progress.testScores[TestType.MIXED.id],
                testTag = "start_test_mixed",
                onStart = { startTest(TestType.MIXED) }
            )

            TestCardItem(
                title = stringResource(R.string.test_reverse_title),
                description = stringResource(R.string.test_reverse_desc),
                questionCount = TestType.REVERSE.questionCount,
                icon = Icons.Rounded.Translate,
                accentColor = GermanArticle.DIE.accentColor(),
                containerColor = GermanArticle.DIE.containerColor(),
                bestScore = progress.testScores[TestType.REVERSE.id],
                testTag = "start_test_reverse",
                onStart = { startTest(TestType.REVERSE) }
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TestCardItem(
    title: String,
    description: String,
    questionCount: Int,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    bestScore: com.mahmoudgerman.app.data.TestBestScore?,
    testTag: String,
    onStart: () -> Unit
) {
    val articleColors = LocalArticleColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onStart)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, articleColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.action_start),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$questionCount أسئلة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (bestScore != null) {
                            stringResource(R.string.test_best_label, bestScore.score, bestScore.total)
                        } else {
                            stringResource(R.string.test_not_taken)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        repeat(3) { starIdx ->
                            val filled = (bestScore?.stars ?: 0) > starIdx
                            Icon(
                                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = if (filled) articleColors.gold else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamActiveScreen(
    questions: List<ExamQuestion>,
    currentIndex: Int,
    chosenOption: String?,
    onSpeak: (String) -> Unit,
    onExitRequest: () -> Unit,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    val q = questions[currentIndex]
    val progressFrac = (currentIndex + 1).toFloat() / questions.size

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onExitRequest) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_close)
                    )
                }
                Text(
                    text = stringResource(R.string.quiz_question_progress, currentIndex + 1, questions.size),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.size(48.dp))
            }

            LinearProgressIndicator(
                progress = { progressFrac },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, articleColors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (q.showImage) {
                        VocabVisual(
                            word = q.word,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                            shape = RoundedCornerShape(18.dp),
                            iconSize = 48.dp
                        )
                    }
                    Text(
                        text = q.subPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (q.promptIsLtr) LayoutDirection.Ltr else LayoutDirection.Rtl
                        ) {
                            Text(
                                text = q.promptText,
                                fontFamily = if (q.promptIsLtr) GermanFontFamily else MaterialTheme.typography.displaySmall.fontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (q.promptIsLtr) {
                            SpeakButton(
                                onClick = { onSpeak(q.promptText) },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEach { opt ->
                    val answered = chosenOption != null
                    val isRight = opt == q.correctOption
                    val isPicked = opt == chosenOption

                    val bg by animateColorAsState(
                        targetValue = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isRight -> articleColors.successContainer
                            isPicked && !isRight -> articleColors.dieContainer
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        },
                        label = "exam_opt_bg"
                    )
                    val borderCol by animateColorAsState(
                        targetValue = when {
                            !answered -> articleColors.cardBorder
                            isRight -> articleColors.success
                            isPicked && !isRight -> articleColors.die
                            else -> articleColors.cardBorder.copy(alpha = 0.5f)
                        },
                        label = "exam_opt_border"
                    )

                    Surface(
                        onClick = { onSelectOption(opt) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        border = BorderStroke(if (answered && (isRight || isPicked)) 1.8.dp else 1.dp, borderCol)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (q.optionsAreLtr) LayoutDirection.Ltr else LayoutDirection.Rtl
                            ) {
                                Text(
                                    text = opt,
                                    fontFamily = if (q.optionsAreLtr) GermanFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (answered && isRight) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = articleColors.success)
                            } else if (answered && isPicked) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = articleColors.die)
                            }
                        }
                    }
                }
            }

            if (chosenOption != null) {
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("exam_next_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (currentIndex < questions.lastIndex) {
                            stringResource(R.string.test_submit_next)
                        } else {
                            stringResource(R.string.test_finish)
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ExamResultScreen(
    records: List<ExamAnswerRecord>,
    onSpeak: (String) -> Unit,
    onRetry: () -> Unit,
    onBackToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val articleColors = LocalArticleColors.current
    val score = records.count { it.isCorrect }
    val total = records.size
    val percent = if (total == 0) 0 else ((score * 100f) / total).toInt()
    val stars = when {
        percent >= 90 -> 3
        percent >= 70 -> 2
        percent >= 40 -> 1
        else -> 0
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { idx ->
                            Icon(
                                imageVector = if (idx < stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = if (idx < stars) articleColors.gold else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Text(
                        text = "$score / $total  ($percent%)",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when (stars) {
                            3 -> "أداء ممتاز جداً! أنت تتقدم بسرعة رائعة"
                            2 -> "نتيجة رائعة! بقي القليل للعلامة الكاملة"
                            1 -> "بداية جيدة، راجع الأخطاء وجرّب مجدداً"
                            else -> "لا تقلق، راجع البطاقات وأعد الاختبار"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackToDashboard,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.test_back_dashboard))
                        }
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.test_result_review),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            records.forEach { rec ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (rec.isCorrect) articleColors.successContainer.copy(alpha = 0.65f) else articleColors.dieContainer.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (rec.isCorrect) articleColors.success.copy(alpha = 0.4f) else articleColors.die.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = rec.question.word.withArticle,
                                    fontFamily = GermanFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Text(
                                text = "الصحيح: ${rec.question.correctOption}" +
                                    if (!rec.isCorrect) "  •  إجابتك: ${rec.chosen}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpeakButton(
                            onClick = { onSpeak(rec.question.word.withArticle) },
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = if (rec.isCorrect) articleColors.success else articleColors.die
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
