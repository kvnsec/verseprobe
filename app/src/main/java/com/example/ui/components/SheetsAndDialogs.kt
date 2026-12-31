package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookSummary
import com.example.data.DailyVersePreferences
import com.example.data.VerseEntity
import com.example.data.WallpaperOption
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NavyTop
import com.example.ui.theme.PillTrack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val customBgSwatches = listOf(
    Color(0xFF0E1D33),
    Color(0xFF0B0C10),
    Color(0xFF1F2A38),
    Color(0xFF281C2D),
    Color(0xFF183029),
    Color(0xFF3A261A),
    Color(0xFFF5F1E8),
    Color(0xFFE5ECF4),
)

private val customTextSwatches = listOf(
    Color(0xFFF4F7FB),
    Color(0xFFE7D8B9),
    Color(0xFFB8CCE6),
    Color(0xFFCEE3D7),
    Color(0xFF1E1D1A),
    Color(0xFF0F2035),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomThemeSheet(
    prefs: DailyVersePreferences,
    verse: VerseEntity?,
    onDismiss: () -> Unit,
    onApply: (bgArgb: Long, textArgb: Long, opacity: Float) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var bgColor by remember { mutableStateOf(Color(prefs.customBgArgb.toInt())) }
    var textColor by remember { mutableStateOf(Color(prefs.customTextArgb.toInt())) }
    var opacity by remember { mutableFloatStateOf(prefs.customOpacity) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F1B2B),
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Custom widget theme",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(14.dp))

            // Live miniature preview over subtle navy backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF26496E), Color(0xFF152940)))),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(248.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgColor.copy(alpha = opacity))
                        .border(1.dp, textColor.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = verse?.text ?: "Be still, and know that I am God.",
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.5.sp,
                            color = textColor,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = verse?.reference ?: "Psalm 46:10",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End,
                            fontFamily = InterFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor.copy(alpha = 0.78f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(text = "Background color", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(customBgSwatches) { color ->
                    val selected = color.toArgb() == bgColor.toArgb()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) TextPrimary else GlassBorder,
                                shape = CircleShape,
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                bgColor = color
                                onApply(bgColor.toArgb().toLong() and 0xFFFFFFFFL, textColor.toArgb().toLong() and 0xFFFFFFFFL, opacity)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected background color",
                                tint = if (color.luminanceApprox() > 0.55f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(text = "Text color", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(customTextSwatches) { color ->
                    val selected = color.toArgb() == textColor.toArgb()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) AccentBlue else GlassBorder,
                                shape = CircleShape,
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                textColor = color
                                onApply(bgColor.toArgb().toLong() and 0xFFFFFFFFL, textColor.toArgb().toLong() and 0xFFFFFFFFL, opacity)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected text color",
                                tint = if (color.luminanceApprox() > 0.55f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Opacity", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${(opacity * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Slider(
                value = opacity,
                onValueChange = {
                    opacity = it
                    onApply(bgColor.toArgb().toLong() and 0xFFFFFFFFL, textColor.toArgb().toLong() and 0xFFFFFFFFL, it)
                },
                valueRange = 0.15f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = TextPrimary,
                    activeTrackColor = AccentBlue,
                    inactiveTrackColor = PillTrack,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(26.dp),
                color = AccentBlue,
                onClick = onDismiss,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleWallpapersSheet(
    selected: WallpaperOption,
    onSelect: (WallpaperOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val options = listOf(
        WallpaperOption.BLUE to R.drawable.sample_wallpaper_blue,
        WallpaperOption.NIGHT to R.drawable.sample_wallpaper_night,
        WallpaperOption.DAWN to R.drawable.sample_wallpaper_dawn,
        WallpaperOption.NONE to null,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F1B2B),
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(text = "Sample wallpapers", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Used only for previewing inside the app.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                options.forEach { (option, drawableRes) ->
                    val isSelected = option == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelect(option)
                                onDismiss()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) TextPrimary else GlassBorder,
                                    shape = RoundedCornerShape(16.dp),
                                ),
                        ) {
                            if (drawableRes != null) {
                                Image(
                                    painter = painterResource(drawableRes),
                                    contentDescription = option.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(NavyTop, NavyMid, NavyDeep))),
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(AccentBlue),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinVerseSheet(
    books: List<BookSummary>,
    onSearch: suspend (String) -> List<VerseEntity>,
    onGetChapters: suspend (Int) -> List<Int>,
    onGetVerses: suspend (Int, Int) -> List<VerseEntity>,
    onPinVerse: (VerseEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<VerseEntity>>(emptyList()) }
    var selectedBook by remember { mutableStateOf<BookSummary?>(null) }
    var chapters by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedChapter by remember { mutableStateOf<Int?>(null) }
    var chapterVerses by remember { mutableStateOf<List<VerseEntity>>(emptyList()) }

    LaunchedEffect(query) {
        if (query.trim().length >= 2) {
            delay(200)
            searchResults = onSearch(query)
        } else {
            searchResults = emptyList()
        }
    }

    LaunchedEffect(selectedBook) {
        val book = selectedBook
        if (book != null) {
            chapters = onGetChapters(book.bookIndex)
            selectedChapter = chapters.firstOrNull()
        }
    }

    LaunchedEffect(selectedBook, selectedChapter) {
        val book = selectedBook
        val ch = selectedChapter
        if (book != null && ch != null) {
            chapterVerses = onGetVerses(book.bookIndex, ch)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F1B2B),
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selectedBook != null && query.isBlank()) {
                    IconButton(onClick = {
                        selectedBook = null
                        selectedChapter = null
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to books",
                        )
                    }
                }
                Text(
                    text = if (selectedBook != null && query.isBlank()) {
                        selectedBook!!.book
                    } else {
                        "Pin a verse"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search book, reference, or phrase…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = GlassBorder,
                    focusedContainerColor = PillTrack,
                    unfocusedContainerColor = PillTrack,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
            )
            Spacer(Modifier.height(12.dp))

            when {
                query.trim().length >= 2 -> {
                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("No matching verses found.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                        ) {
                            items(searchResults, key = { it.id }) { v ->
                                VersePickRow(verse = v, onClick = {
                                    onPinVerse(v)
                                    onDismiss()
                                })
                            }
                        }
                    }
                }

                selectedBook != null -> {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(chapters) { ch ->
                            FilterChip(
                                selected = ch == selectedChapter,
                                onClick = { selectedChapter = ch },
                                label = { Text("Ch $ch") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = PillTrack,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(chapterVerses, key = { it.id }) { v ->
                            VersePickRow(verse = v, onClick = {
                                onPinVerse(v)
                                onDismiss()
                            })
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(books, key = { it.bookIndex }) { book ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = GlassSurfaceElevated,
                                border = BorderStroke(1.dp, GlassBorder),
                                onClick = { selectedBook = book },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = book.book,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "${book.chapterCount} ch · ${book.verseCount} v",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersePickRow(verse: VerseEntity, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = GlassSurfaceElevated,
        border = BorderStroke(1.dp, GlassBorder),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = verse.reference,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AccentBlue,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = verse.text,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            )
        }
    }
}

private data class SymbolPreviewItem(val name: String, val iconRes: Int)

private val allSymbolItems = listOf(
    SymbolPreviewItem("Alpha and Omega", R.drawable.ic_sym_alpha_omega),
    SymbolPreviewItem("Bible", R.drawable.ic_sym_bible),
    SymbolPreviewItem("Blank", R.drawable.ic_sym_blank),
    SymbolPreviewItem("Celtic Cross", R.drawable.ic_sym_celtic_cross),
    SymbolPreviewItem("Chi-Rho", R.drawable.ic_sym_chi_rho),
    SymbolPreviewItem("Communion Cup", R.drawable.ic_sym_communion_cup),
    SymbolPreviewItem("Cross", R.drawable.ic_sym_cross),
    SymbolPreviewItem("Crown of Life", R.drawable.ic_sym_crown_of_life),
    SymbolPreviewItem("Crown of Thorns", R.drawable.ic_sym_crown_of_thorns),
    SymbolPreviewItem("Dove", R.drawable.ic_sym_dove),
    SymbolPreviewItem("Draped Cross", R.drawable.ic_sym_draped_cross),
    SymbolPreviewItem("Empty Tomb", R.drawable.ic_sym_empty_tomb),
    SymbolPreviewItem("Fish", R.drawable.ic_sym_fish),
    SymbolPreviewItem("Flame", R.drawable.ic_sym_flame),
    SymbolPreviewItem("Grapes", R.drawable.ic_sym_grapes),
    SymbolPreviewItem("Heart and Cross", R.drawable.ic_sym_heart_cross),
    SymbolPreviewItem("Ichthys", R.drawable.ic_sym_ichthys),
    SymbolPreviewItem("Lamb", R.drawable.ic_sym_lamb),
    SymbolPreviewItem("Mountain", R.drawable.ic_sym_mountain),
    SymbolPreviewItem("Noah's Ark", R.drawable.ic_sym_noahs_ark),
    SymbolPreviewItem("Olive Branch", R.drawable.ic_sym_olive_branch),
    SymbolPreviewItem("Open Cross", R.drawable.ic_sym_open_cross),
    SymbolPreviewItem("Rainbow", R.drawable.ic_sym_rainbow),
    SymbolPreviewItem("Shepherd's Staff", R.drawable.ic_sym_shepherds_staff),
    SymbolPreviewItem("Star of Bethlehem", R.drawable.ic_sym_star_of_bethlehem),
    SymbolPreviewItem("Stone Tablets", R.drawable.ic_sym_stone_tablets),
    SymbolPreviewItem("Sunrise", R.drawable.ic_sym_sunrise),
    SymbolPreviewItem("Three Crosses", R.drawable.ic_sym_three_crosses),
    SymbolPreviewItem("Three Nails", R.drawable.ic_sym_three_nails),
    SymbolPreviewItem("Wheat", R.drawable.ic_sym_wheat),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymbolGallerySheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSizeIndex by remember { mutableStateOf(0) } // 0 = 1x1 (30), 1 = 2x1 (30)
    val isWide = selectedSizeIndex == 1

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F1B2B),
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text("61 Lock Screen widgets", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "1 Bible Verse widget (2×1, tap to open app) + 30 symbols in 1×1 + 30 symbols in 2×1 (purely decorative, no tap action).",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
            // Featured 2x1 Bible Verse widget card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x452A384A))
                    .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Verse · Bible Verse",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = "2×1 · Auto-fits full verse · Opens app on tap",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .width(112.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC0D1B2E))
                        .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(12.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "And being found in appearance as a man…\nPhilippians 2:8",
                        fontFamily = InterFontFamily,
                        fontSize = 6.5.sp,
                        lineHeight = 8.sp,
                        color = TextPrimary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SegmentedPillToggle(
                options = listOf("1×1 (30)", "2×1 (30)"),
                selectedIndex = selectedSizeIndex,
                onSelect = { selectedSizeIndex = it },
                testTagPrefix = "symbol_size_toggle",
            )
            Spacer(Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isWide) 2 else 3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(allSymbolItems, key = { "${selectedSizeIndex}_${it.name}" }) { item ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (isWide) {
                                        Modifier
                                            .fillMaxWidth()
                                            .height(58.dp)
                                    } else {
                                        Modifier.size(62.dp)
                                    }
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0x452A384A))
                                .border(1.dp, GlassBorder, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (item.name != "Blank") {
                                Image(
                                    painter = painterResource(item.iconRes),
                                    contentDescription = item.name,
                                    modifier = Modifier.size(if (isWide) 32.dp else 30.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Daily Verse · ${item.name}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium,
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isWide) "2×1" else "1×1",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        )
                    }
                }
            }
        }
    }
}

private fun Color.luminanceApprox(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
