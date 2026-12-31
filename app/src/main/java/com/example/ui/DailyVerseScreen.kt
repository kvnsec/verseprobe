package com.example.ui

import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.RefreshInterval
import com.example.data.VerseMode
import com.example.data.WidgetThemePreset
import com.example.ui.components.CustomThemeSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.HomeScreenPreviewCarousel
import com.example.ui.components.LockScreenPreview
import com.example.ui.components.PillOutlineButton
import com.example.ui.components.PinVerseSheet
import com.example.ui.components.SampleWallpapersSheet
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.SymbolGallerySheet
import com.example.ui.components.ThemeSwatchCircle
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NavyTop
import com.example.ui.theme.PillTrack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.widget.VerseHomeWidgetProvider
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DailyVerseScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showCustomThemeSheet by remember { mutableStateOf(false) }
    var showSamplesSheet by remember { mutableStateOf(false) }
    var showPinSheet by remember { mutableStateOf(false) }
    var showSymbolsSheet by remember { mutableStateOf(false) }

    // Zero-permission Photo Picker for preview background
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.saveCustomWallpaperFromUri(uri)
        }
    }

    // Zero-permission Document Picker supporting Bible-niv-master.zip / Bible-niv-main.zip / JSON
    val bibleImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importBibleFromUri(uri)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyTop, NavyMid, NavyDeep)))
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(10.dp))

                    // Minimalist serif wordmark header (no trial/subscription banner)
                    Text(
                        text = "Daily Verse",
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 31.sp,
                        letterSpacing = 0.6.sp,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(18.dp))

                    if (state.isInitializing) {
                        GlassCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = AccentBlue,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = state.statusBanner.ifBlank { "Preparing offline Bible…" },
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    // Lock Screen | Home Screen toggle
                    SegmentedPillToggle(
                        options = StudioTab.entries.map { it.label },
                        selectedIndex = state.activeTab.ordinal,
                        onSelect = { idx -> viewModel.selectTab(StudioTab.entries[idx]) },
                        testTagPrefix = "tab_toggle",
                    )
                    Spacer(Modifier.height(18.dp))

                    // Live Preview Stage
                    if (state.activeTab == StudioTab.LOCK_SCREEN) {
                        LockScreenPreview(
                            prefs = state.prefs,
                            verse = state.currentVerse,
                        )
                    } else {
                        HomeScreenPreviewCarousel(
                            prefs = state.prefs,
                            verse = state.currentVerse,
                            onPageChanged = { viewModel.setHomePreviewPage(it) },
                            onRefreshClick = { viewModel.showAnotherVerse() },
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Sample images | Choose background photo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PillOutlineButton(
                            text = "Sample images",
                            onClick = { showSamplesSheet = true },
                            modifier = Modifier.weight(1f),
                            testTag = "sample_images_button",
                        )
                        PillOutlineButton(
                            text = "Choose background photo",
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "choose_background_button",
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Pick the photo you use as your wallpaper to see how it will look.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )

                    Spacer(Modifier.height(22.dp))

                    // Theme Glass Card (Midnight / Black / Paper / Custom + Show logo / Show date)
                    GlassCard {
                        Text(text = "Theme", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            val customColor = Color(state.prefs.customBgArgb.toInt())
                            WidgetThemePreset.entries.forEach { preset ->
                                ThemeSwatchCircle(
                                    preset = preset,
                                    selected = state.prefs.themePreset == preset,
                                    customBgColor = customColor,
                                    onClick = {
                                        if (preset == WidgetThemePreset.CUSTOM) {
                                            viewModel.selectThemePreset(WidgetThemePreset.CUSTOM)
                                            showCustomThemeSheet = true
                                        } else {
                                            viewModel.selectThemePreset(preset)
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        if (state.prefs.themePreset == WidgetThemePreset.CUSTOM) {
                            Spacer(Modifier.height(10.dp))
                            PillOutlineButton(
                                text = "Edit color & opacity (${(state.prefs.customOpacity * 100).toInt()}%)",
                                onClick = { showCustomThemeSheet = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "edit_custom_theme_button",
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = GlassDivider)
                        Spacer(Modifier.height(6.dp))

                        SwitchSettingRow(
                            label = "Show logo",
                            checked = state.prefs.showLogo,
                            onCheckedChange = { viewModel.setShowLogo(it) },
                            testTag = "switch_show_logo",
                        )
                        SwitchSettingRow(
                            label = "Show date",
                            checked = state.prefs.showDate,
                            onCheckedChange = { viewModel.setShowDate(it) },
                            testTag = "switch_show_date",
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    // Shuffle | Pin Toggle
                    SegmentedPillToggle(
                        options = VerseMode.entries.map { it.label },
                        selectedIndex = state.prefs.mode.ordinal,
                        onSelect = { idx -> viewModel.selectMode(VerseMode.entries[idx]) },
                        testTagPrefix = "mode_toggle",
                    )
                    Spacer(Modifier.height(16.dp))

                    if (state.prefs.mode == VerseMode.SHUFFLE) {
                        // How often to change card
                        GlassCard {
                            Text(
                                text = "How often to change",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(8.dp))
                            RefreshInterval.entries.forEachIndexed { idx, interval ->
                                val selected = state.prefs.refreshInterval == interval
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .testTag("interval_${interval.key}")
                                        .clickable { viewModel.selectInterval(interval) }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = interval.label,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = if (selected) TextPrimary else TextSecondary,
                                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected interval",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                if (idx < RefreshInterval.entries.lastIndex) {
                                    HorizontalDivider(color = GlassDivider)
                                }
                            }
                            if (state.prefs.nextTriggerMillis > System.currentTimeMillis()) {
                                val nextStr = remember(state.prefs.nextTriggerMillis) {
                                    SimpleDateFormat("EEE, h:mm a", Locale.getDefault())
                                        .format(Date(state.prefs.nextTriggerMillis))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Next scheduled change: $nextStr",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Show another verse pill button
                        PillOutlineButton(
                            text = "Show another verse",
                            onClick = { viewModel.showAnotherVerse() },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            testTag = "show_another_verse_button",
                        )
                    } else {
                        // Pinned verse card
                        GlassCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Pinned verse",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "\u201C${state.currentVerse?.text ?: ""}\u201D",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = state.currentVerse?.reference ?: "",
                                style = MaterialTheme.typography.labelMedium.copy(color = AccentBlue),
                            )
                            Spacer(Modifier.height(14.dp))
                            PillOutlineButton(
                                text = "Choose a verse to pin",
                                onClick = { showPinSheet = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "choose_pinned_verse_button",
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Lock Screen / Home Screen Setup Instructions Card
                    if (state.activeTab == StudioTab.LOCK_SCREEN) {
                        GlassCard {
                            Text(
                                text = "Add to your Galaxy Lock screen",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(14.dp))
                            StepLine(1, "Touch and hold the Lock screen, then tap Edit.")
                            Spacer(Modifier.height(10.dp))
                            StepLine(2, "Tap the widget area below the clock and choose Daily Verse.")
                            Spacer(Modifier.height(14.dp))
                            PillOutlineButton(
                                text = "Preview 61 Lock Screen widgets",
                                onClick = { showSymbolsSheet = true },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                testTag = "preview_symbols_button",
                            )
                        }
                    } else {
                        GlassCard {
                            Text(
                                text = "Touch and hold an empty area of the Home screen, then tap Widgets → Daily Verse.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            )
                            Spacer(Modifier.height(14.dp))
                            PillOutlineButton(
                                text = "Add to Home screen",
                                onClick = {
                                    val pinned = requestPinHomeWidget(context)
                                    if (!pinned) {
                                        viewModel.showMessage(
                                            "Touch and hold your Home screen → Widgets → Daily Verse."
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "add_to_home_screen_button",
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Exact Updates & Battery Optimization Card
                    GlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                tint = if (state.batteryUnrestricted) AccentEmerald else TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Reliable midnight & hourly updates",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Set Daily Verse to Unrestricted battery so Samsung One UI never delays scheduled verse refreshes.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PillOutlineButton(
                                text = if (state.batteryUnrestricted) "Battery: Unrestricted" else "Unrestricted battery",
                                onClick = { openBatterySettings(context) },
                                modifier = Modifier.weight(1f),
                                testTag = "unrestricted_battery_button",
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !state.exactAlarmGranted) {
                                PillOutlineButton(
                                    text = "Allow exact alarms",
                                    onClick = { openExactAlarmSettings(context) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = TextPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "exact_alarm_button",
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Offline Bible & Non-Repeating Deck Card
                    GlassCard {
                        val fmt = remember { NumberFormat.getIntegerInstance() }
                        val shown = state.prefs.deckCursor.coerceAtMost(state.verseCount)
                        val progress = if (state.verseCount > 0) {
                            (shown.toFloat() / state.verseCount.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        Text(
                            text = "Offline Bible & shuffle deck",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${state.prefs.bibleSourceLabel} · ${state.bookCount} books · ${fmt.format(state.verseCount)} verses",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = AccentBlue,
                            trackColor = PillTrack,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${fmt.format(shown)} of ${fmt.format(state.verseCount)} shown without repeating · Cycle ${state.prefs.deckCycleCount}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        AnimatedVisibility(
                            visible = state.isImporting,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Row(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = AccentBlue,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = state.statusBanner,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PillOutlineButton(
                                text = "Reset deck",
                                onClick = { viewModel.resetShuffleDeck() },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "reset_deck_button",
                            )
                            PillOutlineButton(
                                text = "Import ZIP/JSON",
                                onClick = {
                                    bibleImportLauncher.launch(
                                        arrayOf("application/zip", "application/json", "*/*")
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.FileUpload,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "import_bible_button",
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "100% Free · 100% Offline · No Internet Permission",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "created by kvnsec.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }

    if (showCustomThemeSheet) {
        CustomThemeSheet(
            prefs = state.prefs,
            verse = state.currentVerse,
            onDismiss = { showCustomThemeSheet = false },
            onApply = { bg, txt, alpha -> viewModel.updateCustomTheme(bg, txt, alpha) },
        )
    }

    if (showSamplesSheet) {
        SampleWallpapersSheet(
            selected = state.prefs.wallpaperOption,
            onSelect = { viewModel.selectSampleWallpaper(it) },
            onDismiss = { showSamplesSheet = false },
        )
    }

    if (showPinSheet) {
        PinVerseSheet(
            books = state.books,
            onSearch = { q -> viewModel.searchVerses(q) },
            onGetChapters = { idx -> viewModel.getChaptersForBook(idx) },
            onGetVerses = { b, c -> viewModel.getVersesForChapter(b, c) },
            onPinVerse = { v -> viewModel.pinVerse(v) },
            onDismiss = { showPinSheet = false },
        )
    }

    if (showSymbolsSheet) {
        SymbolGallerySheet(onDismiss = { showSymbolsSheet = false })
    }
}

@Composable
private fun SwitchSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentBlue,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = PillTrack,
                uncheckedBorderColor = GlassBorder,
            ),
        )
    }
}

@Composable
private fun StepLine(number: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(PillTrack),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            modifier = Modifier.weight(1f),
        )
    }
}

private fun requestPinHomeWidget(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, VerseHomeWidgetProvider::class.java)
            manager.requestPinAppWidget(provider, null, null)
        } else {
            false
        }
    } else {
        false
    }
}

@SuppressLint("BatteryLife")
private fun openBatterySettings(context: Context) {
    val pkgUri = Uri.parse("package:${context.packageName}")
    val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri)
    val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
    val list = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    for (intent in listOf(direct, appDetails, list)) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
        } catch (_: Exception) {
            // Try next fallback
        }
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openBatterySettings(context)
        }
    }
}
