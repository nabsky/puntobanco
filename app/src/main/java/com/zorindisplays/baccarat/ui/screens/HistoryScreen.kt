package com.zorindisplays.baccarat.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance as colorLuminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.model.ShoeHistoryRepository
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale as JLocale
import kotlin.math.max
import kotlin.math.min

@Composable
fun HistoryScreen(
    onExit: () -> Unit,
    onPlayback: (com.zorindisplays.baccarat.model.ShoeHistoryEntry) -> Unit = {}
) {
    val context = LocalContext.current
    val repo = remember { ShoeHistoryRepository(context) }

    var entries by remember { mutableStateOf(repo.getAll()) }

    // Selection/focus
    var focusedIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Filters (admin-friendly quick toggles)
    var showOnlyAnomalies by remember { mutableStateOf(false) }
    var minHands by remember { mutableIntStateOf(1) }
    var biasMode by remember { mutableStateOf(BiasMode.ANY) } // ANY / BANKER / PLAYER
    var tieWarnThresholdPct by remember { mutableIntStateOf(20) } // tie% threshold for anomalies

    // Theme colors
    val isLight = BaccaratTheme.colors.screenBackground.colorLuminance() > 0.5f
    val textColor = if (isLight) Color(0xFF1B2430) else Color(0xFFEAF0F7)
    val mutedText = if (isLight) Color(0xFF5A6B7C) else Color(0xFFB6C2CE)

    val headerBg = if (isLight) Color(0xFFEAF0F7) else Color(0xFF1B2430)
    val panelBg = if (isLight) Color(0xFFF6F8FB) else Color(0xFF121821)

    val borderColor = if (isLight) Color(0xFFCAD6E3) else Color(0xFF2A3644)

    val zebra = if (isLight) Color(0xFFF9FBFD) else Color(0xFF141C26)
    val focusBg = if (isLight) Color(0x221FA7FF) else Color(0x331FA7FF)

    // Subtle analytical tints (flat, not gradients)
    val bankerTint = if (isLight) Color(0x14D84B4B) else Color(0x22D84B4B)
    val playerTint = if (isLight) Color(0x141F7BFF) else Color(0x221F7BFF)
    val warnTint = if (isLight) Color(0x16F0B429) else Color(0x22F0B429)

    // Table schema
    val columns = listOf(
        "SHOE #", "START", "END", "HANDS", "BANKER", "PLAYER", "TIE", "B PAIR", "P PAIR", "NATURAL"
    )
    val weights = listOf(0.75f, 1.55f, 1.55f, 0.85f, 1f, 1f, 0.9f, 0.95f, 0.95f, 1.0f)

    // Typography: tabular numbers for clean scanning
    val base = TextStyle(
        fontSize = 17.sp,
        color = textColor,
        // Compose supports fontFeatureSettings for tabular numbers in many fonts
        fontFeatureSettings = "tnum"
    )
    val headerStyle = base.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp)
    val focusedStyle = base.copy(color = Color(0xFF1FA7FF), fontWeight = FontWeight.Bold)
    val metaStyle = base.copy(color = mutedText, fontSize = 13.sp)

    // Derived list based on filters
    val filteredEntries = remember(entries, showOnlyAnomalies, minHands, biasMode, tieWarnThresholdPct) {
        entries.filter { e ->
            val hands = e.hands
            if (hands < minHands) return@filter false

            val banker = e.bankerWins
            val player = e.playerWins
            val ties = e.ties
            val tiePct = if (hands > 0) (ties * 100) / hands else 0

            val biasOk = when (biasMode) {
                BiasMode.ANY -> true
                BiasMode.BANKER -> banker > player
                BiasMode.PLAYER -> player > banker
            }
            if (!biasOk) return@filter false

            if (!showOnlyAnomalies) return@filter true

            // "Anomaly" = high tie% OR extreme bias OR lots of pairs/naturals vs hands
            val biasDeltaPct = if (hands > 0) (kotlin.math.abs(banker - player) * 100) / hands else 0
            val pairs = e.bankerPairs + e.playerPairs
            val pairsPct = if (hands > 0) (pairs * 100) / hands else 0
            val naturalsPct = if (hands > 0) (e.naturals * 100) / hands else 0

            (tiePct >= tieWarnThresholdPct) ||
                    (biasDeltaPct >= 25) ||
                    (pairsPct >= 15) ||
                    (naturalsPct >= 35)
        }
    }

    // Keep focus valid when filters change
    LaunchedEffect(filteredEntries.size) {
        focusedIndex = focusedIndex.coerceIn(0, max(0, filteredEntries.lastIndex))
    }

    fun focusTo(idx: Int) {
        if (filteredEntries.isEmpty()) return
        focusedIndex = idx.coerceIn(0, filteredEntries.lastIndex)
        coroutineScope.launch {
            // Keep focused row visible
            listState.animateScrollToItem(index = focusedIndex)
        }
    }
    fun next() = focusTo(focusedIndex + 1)
    fun prev() = focusTo(focusedIndex - 1)

    // Summary for visible list
    val summary = remember(filteredEntries) { buildSummary(filteredEntries) }

    // Key handling: navigation + admin toggles
    LaunchedEffect(Unit) {
        KeyBus.events.collect { key ->
            when (key) {
                AndroidKeyEvent.KEYCODE_PLUS,
                AndroidKeyEvent.KEYCODE_EQUALS,
                AndroidKeyEvent.KEYCODE_NUMPAD_ADD,
                AndroidKeyEvent.KEYCODE_DPAD_DOWN -> next()

                AndroidKeyEvent.KEYCODE_MINUS,
                AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT,
                AndroidKeyEvent.KEYCODE_DPAD_UP -> prev()

                AndroidKeyEvent.KEYCODE_ESCAPE,
                AndroidKeyEvent.KEYCODE_BACK,
                AndroidKeyEvent.KEYCODE_0 -> onExit()

                // Quick toggles
                AndroidKeyEvent.KEYCODE_1 -> showOnlyAnomalies = !showOnlyAnomalies
                AndroidKeyEvent.KEYCODE_2 -> biasMode = biasMode.next()
                AndroidKeyEvent.KEYCODE_3 -> minHands = clampInt(minHands + 1, 1, 9999)
                AndroidKeyEvent.KEYCODE_4 -> minHands = clampInt(minHands - 1, 1, 9999)
                AndroidKeyEvent.KEYCODE_5 -> tieWarnThresholdPct = clampInt(tieWarnThresholdPct + 5, 5, 60)
                AndroidKeyEvent.KEYCODE_6 -> tieWarnThresholdPct = clampInt(tieWarnThresholdPct - 5, 5, 60)

                // Refresh (optional)
                AndroidKeyEvent.KEYCODE_R -> entries = repo.getAll()

                AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    if (filteredEntries.isNotEmpty()) {
                        onPlayback(filteredEntries[focusedIndex])
                    }
                }

                else -> Unit
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground)
    ) {
        Column(Modifier.fillMaxSize()) {

            // Top admin bar (summary + current filter state + key hints)
            TopAdminBar(
                panelBg = panelBg,
                borderColor = borderColor,
                titleColor = textColor,
                metaStyle = metaStyle,
                summary = summary,
                showOnlyAnomalies = showOnlyAnomalies,
                biasMode = biasMode,
                minHands = minHands,
                tieWarnThresholdPct = tieWarnThresholdPct
            )

            // Data table with sticky header
            Table(
                listState = listState,
                entries = filteredEntries,
                focusedIndex = focusedIndex,
                onFocus = ::focusTo,
                columns = columns,
                weights = weights,
                headerBg = headerBg,
                borderColor = borderColor,
                zebra = zebra,
                focusBg = focusBg,
                baseStyle = base,
                focusedStyle = focusedStyle,
                headerStyle = headerStyle,
                bankerTint = bankerTint,
                playerTint = playerTint,
                warnTint = warnTint,
                tieWarnThresholdPct = tieWarnThresholdPct,
            )
        }
    }
}

@Composable
private fun TopAdminBar(
    panelBg: Color,
    borderColor: Color,
    titleColor: Color,
    metaStyle: TextStyle,
    summary: Summary,
    showOnlyAnomalies: Boolean,
    biasMode: BiasMode,
    minHands: Int,
    tieWarnThresholdPct: Int
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(panelBg)
            .border(1.dp, borderColor)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText("SHOE LOG", style = metaStyle.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, color = titleColor))
            Spacer(Modifier.weight(1f))
            BasicText(
                "Keys: ↑/↓ focus • 1 anomalies • 2 bias • 3/4 minHands • 5/6 tie% • R refresh • 0/back exit",
                style = metaStyle
            )
        }

        Spacer(Modifier.height(8.dp))

        // Summary line (compact, admin-friendly)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SummaryChip("Rows", summary.rows.toString(), metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("Hands", summary.hands.toString(), metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("B", "${summary.banker} (${summary.bankerPct}%)", metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("P", "${summary.player} (${summary.playerPct}%)", metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("T", "${summary.ties} (${summary.tiePct}%)", metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("Pairs", "${summary.pairs} (${summary.pairsPct}%)", metaStyle)
            Spacer(Modifier.width(10.dp))
            SummaryChip("Naturals", "${summary.naturals} (${summary.naturalsPct}%)", metaStyle)
            Spacer(Modifier.weight(1f))
            SummaryChip(
                "Filters",
                "${if (showOnlyAnomalies) "ANOM" else "ALL"} • ${biasMode.label} • min=$minHands • tie≥$tieWarnThresholdPct%",
                metaStyle
            )
        }
    }
}

@Composable
private fun SummaryChip(label: String, value: String, style: TextStyle) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText("$label:", style = style)
        Spacer(Modifier.width(6.dp))
        BasicText(value, style = style.copy(fontWeight = FontWeight.SemiBold))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Table(
    listState: LazyListState,
    entries: List<AnyShoeEntry>, // typealias below to keep file standalone-ish
    focusedIndex: Int,
    onFocus: (Int) -> Unit,
    columns: List<String>,
    weights: List<Float>,
    headerBg: Color,
    borderColor: Color,
    zebra: Color,
    focusBg: Color,
    baseStyle: TextStyle,
    focusedStyle: TextStyle,
    headerStyle: TextStyle,
    bankerTint: Color,
    playerTint: Color,
    warnTint: Color,
    tieWarnThresholdPct: Int,
) {
    // Empty state
    if (entries.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BasicText("No rows for current filters.", style = baseStyle)
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        stickyHeader {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(headerBg)
            ) {
                columns.forEachIndexed { i, label ->
                    HeaderCell(
                        text = label,
                        style = headerStyle,
                        borderColor = borderColor,
                        modifier = Modifier.weight(weights[i]),
                        align = headerAlignFor(i)
                    )
                }
            }
        }

        itemsIndexed(entries) { idx, entry ->
            val isFocused = idx == focusedIndex

            val rowBg = when {
                isFocused -> focusBg
                idx % 2 == 1 -> zebra
                else -> Color.Transparent
            }

            val hands = entry.hands
            val tiePct = if (hands > 0) (entry.ties * 100) / hands else 0

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(rowBg)
            ) {
                columns.forEachIndexed { i, _ ->
                    val text = when (i) {
                        0 -> entry.shoeNumber.toString()
                        1 -> formatDate(entry.startDateTime)
                        2 -> formatDate(entry.endDateTime)
                        3 -> entry.hands.toString()
                        4 -> entry.bankerWins.toString()
                        5 -> entry.playerWins.toString()
                        6 -> entry.ties.toString()
                        7 -> entry.bankerPairs.toString()
                        8 -> entry.playerPairs.toString()
                        9 -> entry.naturals.toString()
                        else -> ""
                    }

                    val cellBg = when (i) {
                        // Banker / Player: subtle bias tint
                        4 -> if (entry.bankerWins > entry.playerWins) bankerTint else Color.Transparent
                        5 -> if (entry.playerWins > entry.bankerWins) playerTint else Color.Transparent

                        // Tie: warn if above threshold
                        6 -> if (tiePct >= tieWarnThresholdPct) warnTint else Color.Transparent
                        else -> Color.Transparent
                    }

                    DataCell(
                        text = text,
                        focused = isFocused,
                        style = baseStyle,
                        styleFocused = focusedStyle,
                        borderColor = borderColor,
                        modifier = Modifier.weight(weights[i]),
                        align = dataAlignFor(i),
                        background = cellBg
                    )
                }
            }

            // Make focus follow scroll “selection” if you want click/touch later:
            // (keeping it keyboard-driven for now)
            if (isFocused) {
                // no-op
            }
        }
    }
}

@Composable
private fun HeaderCell(
    text: String,
    style: TextStyle,
    borderColor: Color,
    modifier: Modifier = Modifier,
    align: TextAlign
) {
    Box(
        modifier
            .fillMaxHeight()
            .border(1.dp, borderColor)
            .padding(horizontal = 10.dp),
        contentAlignment = alignToAlignment(align)
    ) {
        BasicText(text, style = style, maxLines = 1)
    }
}

@Composable
private fun DataCell(
    text: String,
    focused: Boolean,
    style: TextStyle,
    styleFocused: TextStyle,
    borderColor: Color,
    modifier: Modifier = Modifier,
    align: TextAlign,
    background: Color
) {
    Box(
        modifier
            .fillMaxHeight()
            .background(background)
            .border(1.dp, borderColor)
            .padding(horizontal = 10.dp),
        contentAlignment = alignToAlignment(align)
    ) {
        BasicText(
            text,
            style = (if (focused) styleFocused else style).copy(textAlign = align),
            maxLines = 1
        )
    }
}

private fun alignToAlignment(align: TextAlign): Alignment = when (align) {
    TextAlign.Start -> Alignment.CenterStart
    TextAlign.End -> Alignment.CenterEnd
    else -> Alignment.Center
}

// Column alignment rules (admin table scanning)
private fun headerAlignFor(columnIndex: Int): TextAlign = when (columnIndex) {
    0 -> TextAlign.Center
    1, 2 -> TextAlign.Start
    else -> TextAlign.End
}
private fun dataAlignFor(columnIndex: Int): TextAlign = when (columnIndex) {
    0 -> TextAlign.Center
    1, 2 -> TextAlign.Start
    else -> TextAlign.End
}

enum class BiasMode(val label: String) {
    ANY("ANY"),
    BANKER("BANKER>PLAYER"),
    PLAYER("PLAYER>BANKER");

    fun next(): BiasMode = when (this) {
        ANY -> BANKER
        BANKER -> PLAYER
        PLAYER -> ANY
    }
}

/**
 * Your real model type comes from ShoeHistoryRepository.
 * I’m using a typealias to keep the file self-contained around field usage.
 *
 * Replace `AnyShoeEntry` with your actual entry type if it differs.
 */
private typealias AnyShoeEntry = com.zorindisplays.baccarat.model.ShoeHistoryEntry

data class Summary(
    val rows: Int,
    val hands: Int,
    val banker: Int,
    val player: Int,
    val ties: Int,
    val bankerPct: Int,
    val playerPct: Int,
    val tiePct: Int,
    val pairs: Int,
    val pairsPct: Int,
    val naturals: Int,
    val naturalsPct: Int
)

private fun buildSummary(entries: List<AnyShoeEntry>): Summary {
    val rows = entries.size
    var hands = 0
    var banker = 0
    var player = 0
    var ties = 0
    var pairs = 0
    var naturals = 0

    for (e in entries) {
        hands += e.hands
        banker += e.bankerWins
        player += e.playerWins
        ties += e.ties
        pairs += (e.bankerPairs + e.playerPairs)
        naturals += e.naturals
    }

    fun pct(x: Int): Int = if (hands > 0) (x * 100) / hands else 0

    return Summary(
        rows = rows,
        hands = hands,
        banker = banker,
        player = player,
        ties = ties,
        bankerPct = pct(banker),
        playerPct = pct(player),
        tiePct = pct(ties),
        pairs = pairs,
        pairsPct = pct(pairs),
        naturals = naturals,
        naturalsPct = pct(naturals)
    )
}

fun formatDate(millis: Long): String {
    if (millis == 0L) return "-"
    val date = Date(millis)
    // More compact + admin-friendly (less noise than dd.MM.yy)
    val fmt = SimpleDateFormat("dd MMM HH:mm", JLocale.getDefault())
    return fmt.format(date)
}

private fun clampInt(value: Int, minV: Int, maxV: Int): Int = min(maxV, max(minV, value))