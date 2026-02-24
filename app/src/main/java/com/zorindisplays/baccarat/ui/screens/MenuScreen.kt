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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus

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
) {
    // визуальная сетка 3x2: (левая, правая)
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

    // порядок обхода по кругу: 1-2-3-4-5-0
    val cycle = remember {
        listOf(
            MenuItem.CloseTable, // 1
            MenuItem.Demo,       // 2
            MenuItem.History,    // 3
            MenuItem.Settings,   // 4
            MenuItem.Upgrade,    // 5
            MenuItem.Exit        // 0
        )
    }

    var focusedItem by remember { mutableStateOf(MenuItem.CloseTable) }

    fun cycleIndex(): Int = cycle.indexOf(focusedItem).coerceAtLeast(0)

    fun next() {
        val i = cycleIndex()
        focusedItem = cycle[(i + 1) % cycle.size]
    }

    fun prev() {
        val i = cycleIndex()
        focusedItem = cycle[(i - 1 + cycle.size) % cycle.size]
    }

    fun activate(item: MenuItem) {
        if (item == MenuItem.Exit) onExit() else onOpen(item)
    }

    fun handleKey(keyCode: Int) {
        when (keyCode) {
            // "+" = вперед по циклу
            AndroidKeyEvent.KEYCODE_PLUS,
            AndroidKeyEvent.KEYCODE_EQUALS,
            AndroidKeyEvent.KEYCODE_NUMPAD_ADD,
            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> next()

            // "-" = назад по циклу
            AndroidKeyEvent.KEYCODE_MINUS,
            AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT,
            AndroidKeyEvent.KEYCODE_DPAD_UP -> prev()

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> activate(focusedItem)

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

    val border = Color.White.copy(alpha = 0.65f)
    val focusedBg = Color(0xFF1FA7FF).copy(alpha = 0.35f)

    val gap = 22.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 56.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // 3 строки, 2 столбца — одинаковые размеры через weight
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(
                item = grid[0],
                focused = focusedItem == grid[0],
                border = border,
                focusedBg = focusedBg,
                modifier = Modifier.weight(1f)
            )
            MenuButton(
                item = grid[1],
                focused = focusedItem == grid[1],
                border = border,
                focusedBg = focusedBg,
                modifier = Modifier.weight(1f)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(grid[2], focusedItem == grid[2], border, focusedBg, Modifier.weight(1f))
            MenuButton(grid[3], focusedItem == grid[3], border, focusedBg, Modifier.weight(1f))
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            MenuButton(grid[4], focusedItem == grid[4], border, focusedBg, Modifier.weight(1f))
            MenuButton(grid[5], focusedItem == grid[5], border, focusedBg, Modifier.weight(1f))
        }
    }
}
@Composable
private fun MenuButton(
    item: MenuItem,
    focused: Boolean,
    border: Color,
    focusedBg: Color,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .height(150.dp)
            .border(2.dp, border)
            .background(if (focused) focusedBg else Color.Transparent)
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
                    color = Color.White,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.width(18.dp))

            Column(Modifier.fillMaxWidth()) {
                BasicText(
                    text = item.title,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = item.subtitle,
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 16.sp
                    )
                )
            }
        }
    }
}