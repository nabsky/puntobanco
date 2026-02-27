package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

enum class MenuItem(val digit: Int, val title: String, val subtitle: String) {
    CloseTable(1, "CLOSE TABLE", "Show table closed status on display"),
    Demo     (2, "DEMO",        "Run demo mode (clears current results)"),
    History  (3, "HISTORY",     "Show history since last reset"),
    Settings (4, "SETTINGS",    "Table limits, layout and preferences"),
    Upgrade  (5, "UPGRADE",     "Authorized updates and maintenance"),
    Exit     (0, "EXIT",        "Exit menu"),
}

@Composable
fun MenuScreen(
    onExit: () -> Unit,
    onOpen: (MenuItem) -> Unit,
    showHistoryScreen: Boolean = false,
    onCloseHistory: () -> Unit = {},
    onPlayback: (com.zorindisplays.baccarat.model.ShoeHistoryEntry) -> Unit = {}
) {
    var showHistory by remember { mutableStateOf(showHistoryScreen) }
    if (showHistory) {
        HistoryScreen(
            onExit = {
                showHistory = false
                onCloseHistory()
            },
            onPlayback = { entry ->
                showHistory = false
                onCloseHistory()
                onPlayback(entry)
            }
        )
        return
    }

    // 1 4
    // 2 5
    // 3 0
    val grid = remember {
        listOf(
            MenuItem.CloseTable, MenuItem.Settings,
            MenuItem.Demo,       MenuItem.Upgrade,
            MenuItem.History,    MenuItem.Exit
        )
    }

    // 1-2-3-4-5-0
    val cycle = remember {
        listOf(
            MenuItem.CloseTable,
            MenuItem.Demo,
            MenuItem.History,
            MenuItem.Settings,
            MenuItem.Upgrade,
            MenuItem.Exit
        )
    }

    var focusedIndex by remember { mutableIntStateOf(0) }

    fun next() { focusedIndex = (focusedIndex + 1) % cycle.size }
    fun prev() { focusedIndex = (focusedIndex - 1 + cycle.size) % cycle.size }

    fun activate(item: MenuItem) {
        if (item == MenuItem.Exit) onExit()
        else if (item == MenuItem.History) showHistory = true
        else onOpen(item)
    }

    fun focusTo(item: MenuItem) {
        val i = cycle.indexOf(item)
        if (i >= 0) focusedIndex = i
    }

    fun handleKey(keyCode: Int) {
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_PLUS,
            AndroidKeyEvent.KEYCODE_EQUALS,
            AndroidKeyEvent.KEYCODE_NUMPAD_ADD,
            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> next()

            AndroidKeyEvent.KEYCODE_MINUS,
            AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT,
            AndroidKeyEvent.KEYCODE_DPAD_UP -> prev()

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> activate(cycle[focusedIndex]) // ✅

            AndroidKeyEvent.KEYCODE_ESCAPE,
            AndroidKeyEvent.KEYCODE_BACK -> onExit()

            AndroidKeyEvent.KEYCODE_0 -> activate(MenuItem.Exit)
            AndroidKeyEvent.KEYCODE_1 -> activate(MenuItem.CloseTable)
            AndroidKeyEvent.KEYCODE_2 -> activate(MenuItem.Demo)
            AndroidKeyEvent.KEYCODE_3 -> activate(MenuItem.History)
            AndroidKeyEvent.KEYCODE_4 -> activate(MenuItem.Settings)
            AndroidKeyEvent.KEYCODE_5 -> activate(MenuItem.Upgrade)
        }
    }

    LaunchedEffect(Unit) {
        KeyBus.events.collect { handleKey(it) }
    }

    val focusedNow = cycle[focusedIndex]

    val border = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.65f)
    val focusedBg = Color(0xFF1FA7FF).copy(alpha = 0.35f)
    val gap = 22.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 56.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(grid[0], focusedNow == grid[0], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[0]); activate(grid[0])
            }
            MenuButton(grid[1], focusedNow == grid[1], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[1]); activate(grid[1])
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(grid[2], focusedNow == grid[2], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[2]); activate(grid[2])
            }
            MenuButton(grid[3], focusedNow == grid[3], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[3]); activate(grid[3])
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(grid[4], focusedNow == grid[4], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[4]); activate(grid[4])
            }
            MenuButton(grid[5], focusedNow == grid[5], border, focusedBg, Modifier.weight(1f)) {
                focusTo(grid[5]); activate(grid[5])
            }
        }
    }
}

@Composable
private fun MenuButton(
    item: MenuItem,
    focused: Boolean,
    border: Color,
    focusedBg: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(150.dp)
            .border(2.dp, border)
            .background(if (focused) focusedBg else Color.Transparent)
            // ✅ только мышь/тач, НЕ реагирует на Enter
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onClick() })
            }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = item.digit.toString(),
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.width(18.dp))

            Column(Modifier.fillMaxWidth()) {
                BasicText(
                    text = item.title,
                    style = TextStyle(
                        color = BaccaratTheme.colors.textPrimaryColor,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = item.subtitle,
                    style = TextStyle(
                        color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.85f),
                        fontSize = 16.sp
                    )
                )
            }
        }
    }
}