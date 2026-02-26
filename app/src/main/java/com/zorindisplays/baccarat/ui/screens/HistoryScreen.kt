package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.model.ShoeHistoryRepository
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@Composable
fun HistoryScreen(
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember { ShoeHistoryRepository(context) }
    var entries by remember { mutableStateOf(repo.getAll()) }
    var focusedIndex by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    fun focusTo(idx: Int) {
        focusedIndex = idx.coerceIn(0, entries.lastIndex)
        coroutineScope.launch {
            scrollState.animateScrollTo(focusedIndex * 48)
        }
    }
    fun next() = focusTo(focusedIndex + 1)
    fun prev() = focusTo(focusedIndex - 1)

    LaunchedEffect(Unit) {
        KeyBus.events.collect { key ->
            when (key) {
                AndroidKeyEvent.KEYCODE_PLUS, AndroidKeyEvent.KEYCODE_EQUALS, AndroidKeyEvent.KEYCODE_NUMPAD_ADD, AndroidKeyEvent.KEYCODE_DPAD_DOWN -> next()
                AndroidKeyEvent.KEYCODE_MINUS, AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT, AndroidKeyEvent.KEYCODE_DPAD_UP -> prev()
                AndroidKeyEvent.KEYCODE_ESCAPE, AndroidKeyEvent.KEYCODE_BACK, AndroidKeyEvent.KEYCODE_0 -> onExit()
            }
        }
    }

    val columns = listOf(
        "SHOE #", "START", "END", "HANDS", "BANKER", "PLAYER", "TIE", "B PAIR", "P PAIR", "NATURAL"
    )

    val cellStyleHeader = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
    val cellStyle = TextStyle(fontSize = 18.sp, color = Color.White)
    val cellStyleFocused = TextStyle(fontSize = 18.sp, color = Color(0xFF1FA7FF), fontWeight = FontWeight.Bold)
    val borderColor = Color(0xFF3A4A5A)

    Box(
        Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground)
            .padding(0.dp)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Data rows
            entries.forEachIndexed { idx, entry ->
                val isFocused = idx == focusedIndex
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(if (isFocused) Color(0x441FA7FF) else Color.Transparent)
                ) {
                    TableCell(entry.shoeNumber.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(formatDate(entry.startDateTime), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(formatDate(entry.endDateTime), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.hands.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.bankerWins.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.playerWins.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.ties.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.bankerPairs.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.playerPairs.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                    TableCell(entry.naturals.toString(), isFocused, cellStyle, cellStyleFocused, borderColor, modifier = Modifier.weight(1f))
                }
            }
        }
        // Fixed header row
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xFF222C3A))
                .align(Alignment.TopCenter)
        ) {
            columns.forEach { label ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .border(1.dp, borderColor),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.text.BasicText(label, style = cellStyleHeader)
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    focused: Boolean,
    style: TextStyle,
    styleFocused: TextStyle,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxHeight()
            .border(1.dp, borderColor),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.text.BasicText(text, style = if (focused) styleFocused else style)
    }
}

fun formatDate(millis: Long): String {
    if (millis == 0L) return "-"
    val date = java.util.Date(millis)
    val fmt = java.text.SimpleDateFormat("dd.MM.yy HH:mm")
    return fmt.format(date)
}
