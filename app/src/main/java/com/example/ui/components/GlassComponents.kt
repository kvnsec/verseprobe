package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyVersePreferences
import com.example.data.WallpaperOption
import com.example.data.WidgetThemePreset
import com.example.ui.theme.BlackBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NavyTop
import com.example.ui.theme.PaperBg
import com.example.ui.theme.PillActive
import com.example.ui.theme.PillButtonFill
import com.example.ui.theme.PillTrack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = GlassSurface,
        border = BorderStroke(1.dp, GlassBorder),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment",
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(28.dp),
        color = PillTrack,
        border = BorderStroke(1.dp, GlassBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) PillActive else Color.Transparent,
                    animationSpec = spring(stiffness = 500f),
                    label = "segment_bg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) TextPrimary else TextSecondary,
                    animationSpec = spring(stiffness = 500f),
                    label = "segment_fg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .testTag("${testTagPrefix}_$index")
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = fg,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PillOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    testTag: String? = null,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 50.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(28.dp),
        color = PillButtonFill,
        border = BorderStroke(1.dp, GlassBorder),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
fun PreviewBadge(
    label: String = "Preview",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0x451D2D42),
        border = BorderStroke(1.dp, Color(0x28FFFFFF)),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
        )
    }
}

@Composable
fun ThemeSwatchCircle(
    preset: WidgetThemePreset,
    selected: Boolean,
    customBgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brush = remember(preset, customBgColor) {
        when (preset) {
            WidgetThemePreset.MIDNIGHT -> Brush.linearGradient(
                listOf(Color(0xFF1F385C), Color(0xFF0A1421)),
            )
            WidgetThemePreset.BLACK -> Brush.linearGradient(
                listOf(Color(0xFF1B1B1F), BlackBg),
            )
            WidgetThemePreset.PAPER -> Brush.linearGradient(
                listOf(Color(0xFFF9F6EE), PaperBg),
            )
            WidgetThemePreset.CUSTOM -> Brush.linearGradient(
                listOf(customBgColor.copy(alpha = 0.95f), Color(0xFF0B111A)),
            )
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .testTag("theme_swatch_${preset.name.lowercase()}")
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .then(
                    if (selected) {
                        Modifier
                            .border(2.dp, TextPrimary, CircleShape)
                            .padding(3.dp)
                    } else {
                        Modifier.border(1.dp, GlassBorder, CircleShape)
                    }
                )
                .clip(CircleShape)
                .background(brush),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun WallpaperStageBackdrop(
    prefs: DailyVersePreferences,
    modifier: Modifier = Modifier,
    darkScrimAlpha: Float = 0.14f,
) {
    val customBitmap = remember(prefs.wallpaperOption, prefs.customWallpaperPath) {
        if (prefs.wallpaperOption == WallpaperOption.CUSTOM_URI && prefs.customWallpaperPath.isNotEmpty()) {
            val f = File(prefs.customWallpaperPath)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() }.getOrNull()
            else null
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        when {
            customBitmap != null -> {
                Image(
                    bitmap = customBitmap,
                    contentDescription = "Selected preview wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            prefs.wallpaperOption == WallpaperOption.BLUE -> {
                Image(
                    painter = painterResource(R.drawable.sample_wallpaper_blue),
                    contentDescription = "Sky Mist sample wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            prefs.wallpaperOption == WallpaperOption.NIGHT -> {
                Image(
                    painter = painterResource(R.drawable.sample_wallpaper_night),
                    contentDescription = "Starlit Lake sample wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            prefs.wallpaperOption == WallpaperOption.DAWN -> {
                Image(
                    painter = painterResource(R.drawable.sample_wallpaper_dawn),
                    contentDescription = "Mountain Dawn sample wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(NavyTop, NavyMid, NavyDeep))),
                )
            }
        }
        if (darkScrimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = darkScrimAlpha)),
            )
        }
    }
}
