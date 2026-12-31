package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyVersePreferences
import com.example.data.VerseEntity
import com.example.data.WallpaperOption
import com.example.data.WidgetThemePreset
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.InterFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ComposeWidgetColors(
    val bgBrush: Brush,
    val borderColor: Color,
    val textColor: Color,
    val mutedTextColor: Color,
)

fun resolveComposeWidgetColors(prefs: DailyVersePreferences): ComposeWidgetColors {
    return when (prefs.themePreset) {
        WidgetThemePreset.MIDNIGHT -> ComposeWidgetColors(
            bgBrush = Brush.linearGradient(
                listOf(Color(0xD6182E4E), Color(0xE80A1424)),
            ),
            borderColor = Color(0x45FFFFFF),
            textColor = Color(0xFFF4F7FB),
            mutedTextColor = Color(0xFFC6D2E3),
        )
        WidgetThemePreset.BLACK -> ComposeWidgetColors(
            bgBrush = Brush.linearGradient(
                listOf(Color(0xEC16161B), Color(0xF508080A)),
            ),
            borderColor = Color(0x36FFFFFF),
            textColor = Color(0xFFF5F5F7),
            mutedTextColor = Color(0xFFB3B7C0),
        )
        WidgetThemePreset.PAPER -> ComposeWidgetColors(
            bgBrush = Brush.linearGradient(
                listOf(Color(0xF5F7F3EA), Color(0xF8ECE5D7)),
            ),
            borderColor = Color(0x261E1D1A),
            textColor = Color(0xFF1E1D1A),
            mutedTextColor = Color(0xFF5D594F),
        )
        WidgetThemePreset.CUSTOM -> {
            val base = Color(prefs.customBgArgb.toInt())
            val alpha = prefs.customOpacity.coerceIn(0.15f, 1f)
            val txt = Color(prefs.customTextArgb.toInt())
            ComposeWidgetColors(
                bgBrush = Brush.linearGradient(
                    listOf(
                        base.copy(alpha = alpha),
                        lerp(base, Color.Black, 0.24f).copy(alpha = alpha),
                    ),
                ),
                borderColor = txt.copy(alpha = 0.24f),
                textColor = txt,
                mutedTextColor = txt.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
fun LockScreenPreview(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            now = System.currentTimeMillis()
        }
    }

    val hourText = remember(now) { SimpleDateFormat("hh", Locale.getDefault()).format(Date(now)) }
    val minuteText = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(Date(now)) }
    val dateText = remember(now) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(now))
    }
    val widgetColors = remember(prefs) { resolveComposeWidgetColors(prefs) }
    val isLightBg = prefs.wallpaperOption == WallpaperOption.BLUE
    val clockColor = if (isLightBg) Color(0xFFF9FCFF) else Color(0xFFF4F7FB)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(356.dp)
            .clip(RoundedCornerShape(30.dp))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(30.dp)),
    ) {
        WallpaperStageBackdrop(
            prefs = prefs,
            darkScrimAlpha = if (isLightBg) 0.16f else 0.18f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PreviewBadge(label = "Preview")
            Spacer(Modifier.height(14.dp))
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Lock screen indicator",
                tint = clockColor.copy(alpha = 0.92f),
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.height(6.dp))
            // Tall ultra-light stacked clock matching reference Lock Screen preview
            Text(
                text = hourText,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Thin,
                fontSize = 72.sp,
                lineHeight = 68.sp,
                color = clockColor,
            )
            Text(
                text = minuteText,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Thin,
                fontSize = 72.sp,
                lineHeight = 68.sp,
                color = clockColor,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = dateText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = clockColor.copy(alpha = 0.96f),
                ),
            )
            Spacer(Modifier.height(14.dp))

            // 2x1 translucent Bible Verse widget pill preview — auto-fits 100% of verse + reference
            Box(
                modifier = Modifier
                    .width(204.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(widgetColors.bgBrush)
                    .border(1.dp, widgetColors.borderColor, RoundedCornerShape(20.dp))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
            ) {
                AnimatedContent(
                    targetState = verse,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "lock_verse_fade",
                ) { activeVerse ->
                    AutoFitLockVerseContent(
                        verseText = activeVerse?.text
                            ?: "And being found in appearance as a man, he humbled himself by becoming obedient to death—even death on a cross!",
                        reference = activeVerse?.reference ?: "Philippians 2:8",
                        textColor = widgetColors.textColor,
                        refColor = widgetColors.mutedTextColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoFitLockVerseContent(
    verseText: String,
    reference: String,
    textColor: Color,
    refColor: Color,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.CenterStart,
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }.toInt().coerceAtLeast(1)
        val maxHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val gapPx = with(density) { 2.dp.toPx() }

        val fitted = remember(verseText, reference, maxWidthPx, maxHeightPx) {
            var low = 4.5f
            var high = 16f
            var bestBody = low
            var bestRef = 4.5f

            for (i in 0 until 16) {
                val mid = (low + high) / 2f
                val refSize = (mid * 0.90f).coerceIn(4.5f, 11f)

                val bodyResult = textMeasurer.measure(
                    text = verseText,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontSize = mid.sp,
                        lineHeight = (mid * 1.12f).sp,
                    ),
                    constraints = Constraints(maxWidth = maxWidthPx),
                )
                val refResult = textMeasurer.measure(
                    text = reference,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = refSize.sp,
                        lineHeight = (refSize * 1.1f).sp,
                    ),
                    constraints = Constraints(maxWidth = maxWidthPx),
                    maxLines = 1,
                )

                val totalH = bodyResult.size.height + gapPx + refResult.size.height
                if (totalH <= maxHeightPx) {
                    bestBody = mid
                    bestRef = refSize
                    low = mid
                } else {
                    high = mid
                }
            }
            bestBody to bestRef
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = verseText,
                fontFamily = InterFontFamily,
                fontSize = fitted.first.sp,
                lineHeight = (fitted.first * 1.12f).sp,
                color = textColor,
            )
            Text(
                text = reference,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fitted.second.sp,
                lineHeight = (fitted.second * 1.1f).sp,
                color = refColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun HomeScreenPreviewCarousel(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    onPageChanged: (Int) -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = prefs.homePreviewPage.coerceIn(0, 2),
        pageCount = { 3 },
    )
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            onPageChanged(page)
        }
    }

    val widgetColors = remember(prefs) { resolveComposeWidgetColors(prefs) }
    val dateLine = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(30.dp)),
        ) {
            WallpaperStageBackdrop(
                prefs = prefs,
                darkScrimAlpha = 0.22f,
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PreviewBadge(label = "Preview")
                Spacer(Modifier.height(14.dp))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (page) {
                            0 -> SquareHomeCardPreview(
                                prefs = prefs,
                                verse = verse,
                                dateLine = dateLine,
                                colors = widgetColors,
                                onRefreshClick = onRefreshClick,
                            )
                            1 -> StripHomeCardPreview(
                                prefs = prefs,
                                verse = verse,
                                dateLine = dateLine,
                                colors = widgetColors,
                            )
                            else -> WideHomeCardPreview(
                                prefs = prefs,
                                verse = verse,
                                dateLine = dateLine,
                                colors = widgetColors,
                                onRefreshClick = onRefreshClick,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(3) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .size(if (active) 8.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) Color(0xFFF4F7FB) else Color(0x55A9B8CC),
                        ),
                )
            }
        }
    }
}

@Composable
private fun SquareHomeCardPreview(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    dateLine: String,
    colors: ComposeWidgetColors,
    onRefreshClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(182.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(colors.bgBrush)
            .border(1.dp, colors.borderColor, RoundedCornerShape(26.dp))
            .padding(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (prefs.showLogo) {
                    Text(
                        text = "Daily Verse",
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.textColor,
                        maxLines = 1,
                    )
                } else {
                    Spacer(Modifier.width(4.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.textColor.copy(alpha = 0.14f))
                        .clickable(onClick = onRefreshClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Show another verse",
                        tint = colors.textColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            AnimatedContent(
                targetState = verse,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "home_sq_fade",
            ) { v ->
                Text(
                    text = "\u201C${v?.text ?: "As the heavens are higher than the earth, so are my ways higher than your ways."}\u201D",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 14.5.sp,
                    color = colors.textColor,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (prefs.showDate) {
                    Text(
                        text = dateLine,
                        fontFamily = InterFontFamily,
                        fontSize = 9.5.sp,
                        color = colors.mutedTextColor,
                        maxLines = 1,
                    )
                } else {
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = verse?.reference ?: "Isaiah 55:9",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = colors.mutedTextColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun StripHomeCardPreview(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    dateLine: String,
    colors: ComposeWidgetColors,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, colors.borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgBrush)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "\u201C${verse?.text ?: "For God so loved the world..."}\u201D",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = colors.textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildString {
                        if (prefs.showLogo) append("Daily Verse")
                        if (prefs.showLogo && prefs.showDate) append(" · ")
                        if (prefs.showDate) append(dateLine)
                    },
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = colors.mutedTextColor,
                    maxLines = 1,
                )
                Text(
                    text = verse?.reference ?: "John 3:16",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    color = colors.mutedTextColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun WideHomeCardPreview(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    dateLine: String,
    colors: ComposeWidgetColors,
    onRefreshClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, colors.borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgBrush)
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (prefs.showLogo) {
                    Text(
                        text = "Daily Verse",
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        color = colors.textColor,
                    )
                } else {
                    Spacer(Modifier.width(4.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (prefs.showDate) {
                        Text(
                            text = dateLine,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = colors.mutedTextColor,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.textColor.copy(alpha = 0.14f))
                            .clickable(onClick = onRefreshClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Show another verse",
                            tint = colors.textColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Text(
                text = "\u201C${verse?.text ?: "Philippians 2:8"}\u201D",
                fontFamily = CormorantFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                color = colors.textColor,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = verse?.reference ?: "Philippians 2:8",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = colors.mutedTextColor,
            )
        }
    }
}
