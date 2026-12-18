package com.mahmoudgerman.app.ui.components

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.mahmoudgerman.app.data.GermanArticle
import com.mahmoudgerman.app.data.VocabWord
import com.mahmoudgerman.app.ui.theme.GermanFontFamily
import com.mahmoudgerman.app.ui.theme.LocalArticleColors
import java.util.Locale

@Composable
fun GermanArticle.accentColor(): Color {
    val palette = LocalArticleColors.current
    return when (this) {
        GermanArticle.DER -> palette.der
        GermanArticle.DIE -> palette.die
        GermanArticle.DAS -> palette.das
    }
}

@Composable
fun GermanArticle.containerColor(): Color {
    val palette = LocalArticleColors.current
    return when (this) {
        GermanArticle.DER -> palette.derContainer
        GermanArticle.DIE -> palette.dieContainer
        GermanArticle.DAS -> palette.dasContainer
    }
}

/**
 * Displays the generated gouache illustration for the 6 featured vocabulary words,
 * or a refined Bauhaus-tinted Material icon emblem for bonus A1 words.
 */
@Composable
fun VocabVisual(
    word: VocabWord,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    iconSize: Dp = 44.dp,
    showBorder: Boolean = true,
    tintByArticle: Boolean = false
) {
    val articleColors = LocalArticleColors.current
    val accent = if (tintByArticle) word.article.accentColor() else MaterialTheme.colorScheme.primary
    val container = if (tintByArticle) word.article.containerColor() else MaterialTheme.colorScheme.surfaceVariant
    val border = if (showBorder) BorderStroke(1.dp, articleColors.cardBorder) else null

    Surface(
        modifier = modifier,
        shape = shape,
        color = if (word.imageRes != null) articleColors.imageBackdrop else container,
        border = border
    ) {
        val imageRes = word.imageRes
        if (imageRes != null) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = word.arabic,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.20f),
                                container.copy(alpha = 0.90f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(iconSize * 1.55f)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = word.fallbackIcon,
                        contentDescription = word.arabic,
                        tint = accent,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

@Composable
fun ArticleBadge(
    article: GermanArticle,
    modifier: Modifier = Modifier,
    showArabic: Boolean = false
) {
    val accent = article.accentColor()
    val container = article.containerColor()

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = article.label,
                    color = accent,
                    fontFamily = GermanFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
            if (showArabic) {
                Text(
                    text = article.arabicName,
                    color = accent.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun IllustratedPill(modifier: Modifier = Modifier) {
    val gold = LocalArticleColors.current.gold
    val goldBg = LocalArticleColors.current.goldContainer
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = goldBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = gold,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "مصوّرة",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SpeakButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentDescription: String = stringResource(R.string.action_speak),
    testTag: String = "speak_button"
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Stable
class GermanSpeaker(
    private val tts: TextToSpeech?,
    private val onUnavailable: () -> Unit
) {
    @Volatile
    var isReady: Boolean = false

    fun speak(text: String) {
        val engine = tts
        if (engine != null && isReady) {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mg_${text.hashCode()}")
        } else {
            onUnavailable()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}

@Composable
fun rememberGermanSpeaker(onUnavailable: () -> Unit): GermanSpeaker {
    val context = LocalContext.current
    var speakerRef by remember { mutableStateOf<GermanSpeaker?>(null) }

    DisposableEffect(context) {
        var localTts: TextToSpeech? = null
        val holder = arrayOfNulls<GermanSpeaker>(1)
        val listener = TextToSpeech.OnInitListener { status ->
            val engine = localTts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val result = engine.setLanguage(Locale.GERMAN)
                engine.setSpeechRate(0.88f)
                holder[0]?.isReady =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                holder[0]?.isReady = false
            }
        }
        localTts = TextToSpeech(context.applicationContext, listener)
        val speaker = GermanSpeaker(localTts, onUnavailable)
        holder[0] = speaker
        speakerRef = speaker
        onDispose {
            speaker.shutdown()
        }
    }

    return speakerRef ?: remember { GermanSpeaker(null, onUnavailable) }
}
