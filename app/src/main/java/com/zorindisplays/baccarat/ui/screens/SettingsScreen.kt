package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.model.ColorScheme
import com.zorindisplays.baccarat.model.Currency
import com.zorindisplays.baccarat.model.CurrencyPosition
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.InputType
import com.zorindisplays.baccarat.model.Language
import com.zorindisplays.baccarat.model.Settings
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

private enum class FieldId {
    TABLE_NUMBER,

    MIN_BP, MAX_BP,
    MIN_TIE, MAX_TIE,
    MIN_PAIR, MAX_PAIR,
    MAX_DIFF,

    CURRENCY, CURRENCY_POS,

    SHOW_DIFF, SHOW_DISC,
    LANGUAGE, CHINESE_SYMBOLS,
    COLOR_SCHEME, LAYOUT,

    SHOW_NATURAL,
    SHOE_FROM_ZERO, HAND_FROM_ZERO,
    INPUT_TYPE,

    SAVE, RESTORE, EXIT
}

private data class NumField(
    val label: String,
    val hint: String? = null,
    val get: (Settings) -> Int,
    val set: (Settings, Int) -> Settings,
    val clamp: ((Int) -> Int)? = null
)

private data class EnumField<T : Enum<T>>(
    val label: String,
    val hint: String? = null,
    val values: Array<T>,
    val get: (Settings) -> T,
    val set: (Settings, T) -> Settings,
    val format: (T) -> String = { it.name }
)

private data class BoolField(
    val label: String,
    val hint: String? = null,
    val get: (Settings) -> Boolean,
    val set: (Settings, Boolean) -> Settings
)

@Composable
fun SettingsScreen(
    initialSettings: Settings,
    onSave: (Settings) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    var draft by remember(initialSettings) { mutableStateOf(initialSettings) }

    // numeric edit state
    var editText by remember { mutableStateOf("") } // может быть пусто -> потом станет 0
    var replaceOnNextDigit by remember { mutableStateOf(true) }

    var focusedIndex by remember { mutableIntStateOf(0) }

    val focusedBg = Color(0xFF1FA7FF).copy(alpha = 0.28f)
    val gap = 8.dp

    val order = remember {
        listOf(
            FieldId.TABLE_NUMBER,

            FieldId.MIN_BP, FieldId.MAX_BP,
            FieldId.MIN_TIE, FieldId.MAX_TIE,
            FieldId.MIN_PAIR, FieldId.MAX_PAIR,
            FieldId.MAX_DIFF,

            FieldId.CURRENCY, FieldId.CURRENCY_POS,

            FieldId.SHOW_DIFF, FieldId.SHOW_DISC,
            FieldId.LANGUAGE, FieldId.CHINESE_SYMBOLS,
            FieldId.COLOR_SCHEME, FieldId.LAYOUT,

            FieldId.SHOW_NATURAL,
            FieldId.SHOE_FROM_ZERO, FieldId.HAND_FROM_ZERO,
            FieldId.INPUT_TYPE,

            FieldId.SAVE, FieldId.RESTORE, FieldId.EXIT
        )
    }

    fun currentField(): FieldId = order[focusedIndex]

    val numFields = remember {
        mapOf(
            FieldId.TABLE_NUMBER to NumField(
                label = "TABLE NUMBER",
                hint = "1..99",
                get = { it.tableNumber },
                set = { s, v -> s.copy(tableNumber = v) },
                clamp = { v -> v.coerceIn(1, 99) }
            ),

            FieldId.MIN_BP to NumField("MIN BANKER / PLAYER", get = { it.minBankerPlayerBet }, set = { s, v -> s.copy(minBankerPlayerBet = v) }),
            FieldId.MAX_BP to NumField("MAX BANKER / PLAYER", get = { it.maxBankerPlayerBet }, set = { s, v -> s.copy(maxBankerPlayerBet = v) }),

            FieldId.MIN_TIE to NumField("MIN TIE", get = { it.minTieBet }, set = { s, v -> s.copy(minTieBet = v) }),
            FieldId.MAX_TIE to NumField("MAX TIE", get = { it.maxTieBet }, set = { s, v -> s.copy(maxTieBet = v) }),

            FieldId.MIN_PAIR to NumField("MIN PAIR", get = { it.minPairBet }, set = { s, v -> s.copy(minPairBet = v) }),
            FieldId.MAX_PAIR to NumField("MAX PAIR", get = { it.maxPairBet }, set = { s, v -> s.copy(maxPairBet = v) }),

            FieldId.MAX_DIFF to NumField("MAX TABLE DIFFERENTIAL", get = { it.maxTableDifferential }, set = { s, v -> s.copy(maxTableDifferential = v) }),
        )
    }

    val boolFields = remember {
        mapOf(
            FieldId.SHOW_DIFF to BoolField("SHOW DIFFERENTIAL", get = { it.showTableDifferential }, set = { s, v -> s.copy(showTableDifferential = v) }),
            FieldId.SHOW_DISC to BoolField("SHOW DISCLAIMER", get = { it.showDisclaimer }, set = { s, v -> s.copy(showDisclaimer = v) }),
            FieldId.CHINESE_SYMBOLS to BoolField("CHINESE SYMBOLS", hint = "天 地 和", get = { it.useChineseSymbols }, set = { s, v -> s.copy(useChineseSymbols = v) }),
            FieldId.SHOW_NATURAL to BoolField("SHOW NATURAL", get = { it.showNatural }, set = { s, v -> s.copy(showNatural = v) }),
            FieldId.SHOE_FROM_ZERO to BoolField("SHOE FROM ZERO", get = { it.shoeFromZero }, set = { s, v -> s.copy(shoeFromZero = v) }),
            FieldId.HAND_FROM_ZERO to BoolField("HAND FROM ZERO", get = { it.handFromZero }, set = { s, v -> s.copy(handFromZero = v) }),
        )
    }

    val enumCurrency = remember {
        EnumField(
            label = "CURRENCY",
            values = Currency.values(),
            get = { it.currency },
            set = { s, v -> s.copy(currency = v) },
            format = { c -> "${c.name} (${c.symbol()})" }
        )
    }
    val enumCurrencyPos = remember {
        EnumField(
            label = "CURRENCY POSITION",
            values = CurrencyPosition.values(),
            get = { it.currencyPosition },
            set = { s, v -> s.copy(currencyPosition = v) }
        )
    }
    val enumLanguage = remember {
        EnumField(
            label = "LANGUAGE",
            values = Language.values(),
            get = { it.language },
            set = { s, v -> s.copy(language = v) }
        )
    }
    val enumScheme = remember {
        EnumField(
            label = "COLOR SCHEME",
            values = ColorScheme.values(),
            get = { it.colorScheme },
            set = { s, v -> s.copy(colorScheme = v) }
        )
    }
    val enumLayout = remember {
        EnumField(
            label = "LAYOUT",
            values = UiLayout.values(),
            get = { it.layout },
            set = { s, v -> s.copy(layout = v) }
        )
    }
    val enumInput = remember {
        EnumField(
            label = "INPUT TYPE",
            values = InputType.values(),
            get = { it.inputType },
            set = { s, v -> s.copy(inputType = v) }
        )
    }

    fun isNumeric(id: FieldId) = numFields.containsKey(id)
    fun isBool(id: FieldId) = boolFields.containsKey(id)
    fun isEnum(id: FieldId) = id == FieldId.CURRENCY ||
            id == FieldId.CURRENCY_POS ||
            id == FieldId.LANGUAGE ||
            id == FieldId.COLOR_SCHEME ||
            id == FieldId.LAYOUT ||
            id == FieldId.INPUT_TYPE

    fun applyEditTextToDraftIfNumeric(id: FieldId) {
        val nf = numFields[id] ?: return
        val parsed = editText.toIntOrNull() ?: 0
        val clamped = nf.clamp?.invoke(parsed) ?: parsed
        draft = nf.set(draft, clamped)
    }

    fun focusTo(id: FieldId) {
        val cur = currentField()
        if (isNumeric(cur)) applyEditTextToDraftIfNumeric(cur)

        val i = order.indexOf(id)
        if (i >= 0) focusedIndex = i

        if (isNumeric(id)) {
            val nf = numFields.getValue(id)
            editText = nf.get(draft).toString()
            replaceOnNextDigit = true
        }
    }

    fun nextFocus() = focusTo(order[(focusedIndex + 1) % order.size])
    fun prevFocus() = focusTo(order[(focusedIndex - 1 + order.size) % order.size])

    fun toggleBool(id: FieldId) {
        val bf = boolFields[id] ?: return
        draft = bf.set(draft, !bf.get(draft))
    }

    fun <T : Enum<T>> cycleEnum(field: EnumField<T>) {
        val cur = field.get(draft)
        val idx = field.values.indexOf(cur).coerceAtLeast(0)
        val next = field.values[(idx + 1) % field.values.size]
        draft = field.set(draft, next)
    }

    fun cycleEnumById(id: FieldId) {
        when (id) {
            FieldId.CURRENCY -> cycleEnum(enumCurrency)
            FieldId.CURRENCY_POS -> cycleEnum(enumCurrencyPos)
            FieldId.LANGUAGE -> cycleEnum(enumLanguage)
            FieldId.COLOR_SCHEME -> cycleEnum(enumScheme)
            FieldId.LAYOUT -> cycleEnum(enumLayout)
            FieldId.INPUT_TYPE -> cycleEnum(enumInput)
            else -> Unit
        }
    }

    fun numericDigit(d: Char) {
        if (!isNumeric(currentField())) return
        editText = if (replaceOnNextDigit) d.toString() else (editText + d)
        replaceOnNextDigit = false
    }

    fun numericBackspace() {
        if (!isNumeric(currentField())) return
        editText = if (editText.isNotEmpty()) editText.dropLast(1) else ""
        replaceOnNextDigit = false
    }

    fun numericClear() {
        if (!isNumeric(currentField())) return
        editText = ""
        replaceOnNextDigit = true
    }

    fun doSave() {
        val cur = currentField()
        if (isNumeric(cur)) applyEditTextToDraftIfNumeric(cur)
        draft = draft.copy(tableNumber = draft.tableNumber.coerceIn(1, 99))
        storage.saveSettings(draft)
        onSave(draft)
    }

    fun doRestoreDraft() {
        draft = Settings()
        val cur = currentField()
        if (isNumeric(cur)) {
            val nf = numFields.getValue(cur)
            editText = nf.get(draft).toString()
            replaceOnNextDigit = true
        }
    }

    fun handleKey(keyCode: Int) {
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_PLUS,
            AndroidKeyEvent.KEYCODE_EQUALS,
            AndroidKeyEvent.KEYCODE_NUMPAD_ADD,
            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> nextFocus()

            AndroidKeyEvent.KEYCODE_MINUS,
            AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT,
            AndroidKeyEvent.KEYCODE_DPAD_UP -> prevFocus()

            AndroidKeyEvent.KEYCODE_ESCAPE,
            AndroidKeyEvent.KEYCODE_BACK -> {
                val cur = currentField()
                if (isNumeric(cur)) applyEditTextToDraftIfNumeric(cur)
                onExit()
            }

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                val cur = currentField()
                when {
                    cur == FieldId.SAVE -> doSave()
                    cur == FieldId.RESTORE -> doRestoreDraft()
                    cur == FieldId.EXIT -> onExit()
                    isBool(cur) -> toggleBool(cur)
                    isEnum(cur) -> cycleEnumById(cur)
                    isNumeric(cur) -> nextFocus()
                }
            }

            AndroidKeyEvent.KEYCODE_DEL,
            AndroidKeyEvent.KEYCODE_FORWARD_DEL,
            AndroidKeyEvent.KEYCODE_U -> numericBackspace()

            AndroidKeyEvent.KEYCODE_N -> numericClear()

            AndroidKeyEvent.KEYCODE_0 -> numericDigit('0')
            AndroidKeyEvent.KEYCODE_1 -> numericDigit('1')
            AndroidKeyEvent.KEYCODE_2 -> numericDigit('2')
            AndroidKeyEvent.KEYCODE_3 -> numericDigit('3')
            AndroidKeyEvent.KEYCODE_4 -> numericDigit('4')
            AndroidKeyEvent.KEYCODE_5 -> numericDigit('5')
            AndroidKeyEvent.KEYCODE_6 -> numericDigit('6')
            AndroidKeyEvent.KEYCODE_7 -> numericDigit('7')
            AndroidKeyEvent.KEYCODE_8 -> numericDigit('8')
            AndroidKeyEvent.KEYCODE_9 -> numericDigit('9')
        }
    }

    LaunchedEffect(Unit) {
        focusedIndex = order.indexOf(FieldId.EXIT).coerceAtLeast(0)
        KeyBus.events.collect { handleKey(it) }
    }

    fun valueTextFor(id: FieldId): String {
        return when {
            isNumeric(id) -> if (currentField() == id) (editText.ifEmpty { "0" }) else numFields.getValue(id).get(draft).toString()
            isBool(id) -> if (boolFields.getValue(id).get(draft)) "ON" else "OFF"
            id == FieldId.CURRENCY -> enumCurrency.format(enumCurrency.get(draft))
            id == FieldId.CURRENCY_POS -> enumCurrencyPos.format(enumCurrencyPos.get(draft))
            id == FieldId.LANGUAGE -> enumLanguage.format(enumLanguage.get(draft))
            id == FieldId.COLOR_SCHEME -> enumScheme.format(enumScheme.get(draft))
            id == FieldId.LAYOUT -> enumLayout.format(enumLayout.get(draft))
            id == FieldId.INPUT_TYPE -> enumInput.format(enumInput.get(draft))
            id == FieldId.SAVE -> "ENTER"
            id == FieldId.RESTORE -> "ENTER"
            id == FieldId.EXIT -> "ENTER"
            else -> ""
        }
    }

    fun hintFor(id: FieldId): String? {
        return when {
            isNumeric(id) -> numFields[id]?.hint
            isBool(id) -> boolFields[id]?.hint

            // ✅ enum: подсказка = список вариантов
            id == FieldId.CURRENCY ->
                enumCurrency.values.joinToString(" / ") { enumCurrency.format(it) }

            id == FieldId.CURRENCY_POS ->
                enumCurrencyPos.values.joinToString(" / ") { enumCurrencyPos.format(it) }

            id == FieldId.LANGUAGE ->
                enumLanguage.values.joinToString(" / ") { enumLanguage.format(it) }

            id == FieldId.COLOR_SCHEME ->
                enumScheme.values.joinToString(" / ") { enumScheme.format(it) }

            id == FieldId.LAYOUT ->
                enumLayout.values.joinToString(" / ") { enumLayout.format(it) }

            id == FieldId.INPUT_TYPE ->
                enumInput.values.joinToString(" / ") { enumInput.format(it) }

            else -> null
        }
    }

    fun rowTitle(id: FieldId): String {
        return when {
            isNumeric(id) -> numFields.getValue(id).label
            isBool(id) -> boolFields.getValue(id).label
            id == FieldId.CURRENCY -> enumCurrency.label
            id == FieldId.CURRENCY_POS -> enumCurrencyPos.label
            id == FieldId.LANGUAGE -> enumLanguage.label
            id == FieldId.COLOR_SCHEME -> enumScheme.label
            id == FieldId.LAYOUT -> enumLayout.label
            id == FieldId.INPUT_TYPE -> enumInput.label
            id == FieldId.SAVE -> "SAVE"
            id == FieldId.RESTORE -> "RESTORE"
            id == FieldId.EXIT -> "EXIT"
            else -> id.name
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground)
            .padding(horizontal = 52.dp, vertical = 44.dp)
    ) {
        Column(Modifier.fillMaxSize()) {

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val colGap = 16.dp
                val colW = (maxWidth - colGap) / 2

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(colGap)
                ) {
                    Column(
                        modifier = Modifier.requiredWidth(colW),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        SettingRowCompact(colW, rowTitle(FieldId.TABLE_NUMBER), valueTextFor(FieldId.TABLE_NUMBER), hintFor(FieldId.TABLE_NUMBER),
                            focused = currentField() == FieldId.TABLE_NUMBER, focusedBg = focusedBg) { focusTo(FieldId.TABLE_NUMBER) }

                        SettingRowCompact(colW, rowTitle(FieldId.MIN_BP), valueTextFor(FieldId.MIN_BP), hintFor(FieldId.MIN_BP),
                            focused = currentField() == FieldId.MIN_BP, focusedBg = focusedBg) { focusTo(FieldId.MIN_BP) }
                        SettingRowCompact(colW, rowTitle(FieldId.MAX_BP), valueTextFor(FieldId.MAX_BP), hintFor(FieldId.MAX_BP),
                            focused = currentField() == FieldId.MAX_BP, focusedBg = focusedBg) { focusTo(FieldId.MAX_BP) }

                        SettingRowCompact(colW, rowTitle(FieldId.MIN_TIE), valueTextFor(FieldId.MIN_TIE), hintFor(FieldId.MIN_TIE),
                            focused = currentField() == FieldId.MIN_TIE, focusedBg = focusedBg) { focusTo(FieldId.MIN_TIE) }
                        SettingRowCompact(colW, rowTitle(FieldId.MAX_TIE), valueTextFor(FieldId.MAX_TIE), hintFor(FieldId.MAX_TIE),
                            focused = currentField() == FieldId.MAX_TIE, focusedBg = focusedBg) { focusTo(FieldId.MAX_TIE) }

                        SettingRowCompact(colW, rowTitle(FieldId.MIN_PAIR), valueTextFor(FieldId.MIN_PAIR), hintFor(FieldId.MIN_PAIR),
                            focused = currentField() == FieldId.MIN_PAIR, focusedBg = focusedBg) { focusTo(FieldId.MIN_PAIR) }
                        SettingRowCompact(colW, rowTitle(FieldId.MAX_PAIR), valueTextFor(FieldId.MAX_PAIR), hintFor(FieldId.MAX_PAIR),
                            focused = currentField() == FieldId.MAX_PAIR, focusedBg = focusedBg) { focusTo(FieldId.MAX_PAIR) }

                        SettingRowCompact(colW, rowTitle(FieldId.MAX_DIFF), valueTextFor(FieldId.MAX_DIFF), hintFor(FieldId.MAX_DIFF),
                            focused = currentField() == FieldId.MAX_DIFF, focusedBg = focusedBg) { focusTo(FieldId.MAX_DIFF) }
                        SettingRowCompact(colW, rowTitle(FieldId.CURRENCY), valueTextFor(FieldId.CURRENCY),
                            hintFor(FieldId.CURRENCY),
                            focused = currentField() == FieldId.CURRENCY, focusedBg = focusedBg) { focusTo(FieldId.CURRENCY) }
                        SettingRowCompact(colW, rowTitle(FieldId.CURRENCY_POS), valueTextFor(FieldId.CURRENCY_POS),
                            hintFor(FieldId.CURRENCY_POS),
                            focused = currentField() == FieldId.CURRENCY_POS, focusedBg = focusedBg) { focusTo(FieldId.CURRENCY_POS) }

                        SettingRowCompact(colW, rowTitle(FieldId.SHOW_DIFF), valueTextFor(FieldId.SHOW_DIFF), hintFor(FieldId.SHOW_DIFF),
                            focused = currentField() == FieldId.SHOW_DIFF, focusedBg = focusedBg) { focusTo(FieldId.SHOW_DIFF) }
                        SettingRowCompact(colW, rowTitle(FieldId.SHOW_DISC), valueTextFor(FieldId.SHOW_DISC), hintFor(FieldId.SHOW_DISC),
                            focused = currentField() == FieldId.SHOW_DISC, focusedBg = focusedBg) { focusTo(FieldId.SHOW_DISC) }
                    }

                    Column(
                        modifier = Modifier.requiredWidth(colW),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        SettingRowCompact(colW, rowTitle(FieldId.LANGUAGE), valueTextFor(FieldId.LANGUAGE),
                            hintFor(FieldId.LANGUAGE),
                            focused = currentField() == FieldId.LANGUAGE, focusedBg = focusedBg) { focusTo(FieldId.LANGUAGE) }
                        SettingRowCompact(colW, rowTitle(FieldId.CHINESE_SYMBOLS), valueTextFor(FieldId.CHINESE_SYMBOLS), hintFor(FieldId.CHINESE_SYMBOLS),
                            focused = currentField() == FieldId.CHINESE_SYMBOLS, focusedBg = focusedBg) { focusTo(FieldId.CHINESE_SYMBOLS) }

                        SettingRowCompact(colW, rowTitle(FieldId.COLOR_SCHEME), valueTextFor(FieldId.COLOR_SCHEME),
                            hintFor(FieldId.COLOR_SCHEME),
                            focused = currentField() == FieldId.COLOR_SCHEME, focusedBg = focusedBg) { focusTo(FieldId.COLOR_SCHEME) }
                        SettingRowCompact(colW, rowTitle(FieldId.LAYOUT), valueTextFor(FieldId.LAYOUT),
                            hintFor(FieldId.LAYOUT),
                            focused = currentField() == FieldId.LAYOUT, focusedBg = focusedBg) { focusTo(FieldId.LAYOUT) }

                        SettingRowCompact(colW, rowTitle(FieldId.SHOW_NATURAL), valueTextFor(FieldId.SHOW_NATURAL), hintFor(FieldId.SHOW_NATURAL),
                            focused = currentField() == FieldId.SHOW_NATURAL, focusedBg = focusedBg) { focusTo(FieldId.SHOW_NATURAL) }
                        SettingRowCompact(colW, rowTitle(FieldId.SHOE_FROM_ZERO), valueTextFor(FieldId.SHOE_FROM_ZERO), hintFor(FieldId.SHOE_FROM_ZERO),
                            focused = currentField() == FieldId.SHOE_FROM_ZERO, focusedBg = focusedBg) { focusTo(FieldId.SHOE_FROM_ZERO) }
                        SettingRowCompact(colW, rowTitle(FieldId.HAND_FROM_ZERO), valueTextFor(FieldId.HAND_FROM_ZERO), hintFor(FieldId.HAND_FROM_ZERO),
                            focused = currentField() == FieldId.HAND_FROM_ZERO, focusedBg = focusedBg) { focusTo(FieldId.HAND_FROM_ZERO) }

                        SettingRowCompact(colW, rowTitle(FieldId.INPUT_TYPE), valueTextFor(FieldId.INPUT_TYPE),
                            hintFor(FieldId.INPUT_TYPE),
                            focused = currentField() == FieldId.INPUT_TYPE, focusedBg = focusedBg) { focusTo(FieldId.INPUT_TYPE) }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Spacer(Modifier.weight(1f))

            // buttons, compact, no border
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val btnGap = 14.dp
                val w = (maxWidth - btnGap * 2) / 3

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(btnGap)) {
                    BottomButtonCompact(w, "SAVE", "ENTER", focused = currentField() == FieldId.SAVE, focusedBg = focusedBg) {
                        focusTo(FieldId.SAVE)
                        doSave()
                    }
                    BottomButtonCompact(w, "RESTORE", "ENTER", focused = currentField() == FieldId.RESTORE, focusedBg = focusedBg) {
                        focusTo(FieldId.RESTORE)
                        doRestoreDraft()
                    }
                    BottomButtonCompact(w, "EXIT", "ESC / ENTER", focused = currentField() == FieldId.EXIT, focusedBg = focusedBg) {
                        focusTo(FieldId.EXIT)
                        onExit()
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRowCompact(
    width: Dp,
    title: String,
    value: String,
    hint: String?,
    focused: Boolean,
    focusedBg: Color,
    onTap: () -> Unit
) {
    Box(
        modifier = Modifier
            .requiredWidth(width)
            .height(40.dp)
            .background(if (focused) focusedBg else Color.Transparent)
            .pointerInput(Unit) { detectTapGestures(onTap = { onTap() }) }
            .padding(horizontal = 14.dp, vertical = 0.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                BasicText(
                    text = title,
                    style = TextStyle(
                        color = BaccaratTheme.colors.textPrimaryColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (!hint.isNullOrEmpty()) {
                    BasicText(
                        modifier = Modifier.fillMaxWidth(),
                        text = hint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    )
                }
            }

            BasicText(
                text = value,
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun BottomButtonCompact(
    width: Dp,
    title: String,
    subtitle: String,
    focused: Boolean,
    focusedBg: Color,
    onTap: () -> Unit
) {
    Box(
        modifier = Modifier
            .requiredWidth(width)
            .height(110.dp)
            .background(if (focused) focusedBg else Color.Transparent)
            .pointerInput(Unit) { detectTapGestures(onTap = { onTap() }) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BasicText(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                style = TextStyle(
                    textAlign = TextAlign.Center,
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(6.dp))
            BasicText(
                modifier = Modifier.fillMaxWidth(),
                text = subtitle,
                style = TextStyle(
                    textAlign = TextAlign.Center,
                    color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.85f),
                    fontSize = 14.sp
                )
            )
        }
    }
}