// MainScreen.kt
package com.zorindisplays.baccarat.ui.screens

import android.util.Log
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.R
import com.zorindisplays.baccarat.emulator.DemoEvent
import com.zorindisplays.baccarat.emulator.Emulator
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.Settings
import com.zorindisplays.baccarat.model.ShoeHistory
import com.zorindisplays.baccarat.model.ShoeHistoryEntry
import com.zorindisplays.baccarat.model.ShoeHistoryRepository
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.InputGameResult
import com.zorindisplays.baccarat.ui.components.MessageOverlay
import com.zorindisplays.baccarat.ui.components.roads.BeadRoad
import com.zorindisplays.baccarat.ui.components.roads.BigEyeBoyRoad
import com.zorindisplays.baccarat.ui.components.roads.BigRoad
import com.zorindisplays.baccarat.ui.components.roads.CockroachRoad
import com.zorindisplays.baccarat.ui.components.roads.GameResultItem
import com.zorindisplays.baccarat.ui.components.roads.OverflowShift
import com.zorindisplays.baccarat.ui.components.roads.SmallRoadRoad
import com.zorindisplays.baccarat.ui.components.sections.DifferentialSection
import com.zorindisplays.baccarat.ui.components.sections.DisclaimerSection
import com.zorindisplays.baccarat.ui.components.sections.LogoSection
import com.zorindisplays.baccarat.ui.components.sections.MinMaxSection
import com.zorindisplays.baccarat.ui.components.sections.PairSection
import com.zorindisplays.baccarat.ui.components.sections.PredictionPanelColors
import com.zorindisplays.baccarat.ui.components.sections.PredictionSection
import com.zorindisplays.baccarat.ui.components.sections.PredictionSectionStyle
import com.zorindisplays.baccarat.ui.components.sections.ResultSection
import com.zorindisplays.baccarat.ui.components.sections.TableShoeHandSection
import com.zorindisplays.baccarat.ui.format.formatMoneyInt
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.layout.layoutSpec
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.ceil
import kotlin.math.roundToInt
import com.zorindisplays.baccarat.ui.components.roads.GameResult as UiGameResult

private enum class OverlayMode { NONE, RESET, NEW_SHOE, UNDO, DEMO }

private fun Modifier.desaturate(enabled: Boolean): Modifier {
    if (!enabled) return this
    return this.drawWithContent {
        val matrix = ColorMatrix().apply { setToSaturation(0f) }
        val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(matrix) }
        drawIntoCanvas { canvas ->
            val layerRect = Rect(Offset.Zero, size)
            canvas.saveLayer(layerRect, paint)
            drawContent()
            canvas.restore()
        }
    }
}

private fun beadTargetForNewResult(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    rows: Int,
    overflowShift: OverflowShift,
    allResultsCount: Int
): Offset {
    val width = colCount * cellSize
    val left = centerX - width / 2f
    val capacity = rows * colCount

    val visibleCount = if (allResultsCount <= capacity) {
        allResultsCount
    } else {
        when (overflowShift) {
            OverflowShift.CELL -> capacity
            OverflowShift.COLUMN -> {
                val overflowCells = allResultsCount - capacity
                val overflowCols = ceil(overflowCells / rows.toDouble()).toInt()
                val dropCells = overflowCols * rows
                (allResultsCount - dropCells).coerceAtMost(capacity)
            }
        }
    }

    val index = (visibleCount - 1).coerceAtLeast(0)
    val col = index / rows
    val row = index % rows
    return Offset(left + col * cellSize, topY + row * cellSize)
}

@Composable
fun MainScreen(
    settings: Settings,
    onOpenMenu: () -> Unit,
    demoRequestId: Int,
    onDemoRequestConsumed: () -> Unit,
    playbackMode: Boolean = false,
    playbackHistory: ShoeHistoryEntry? = null,
    onExitPlayback: () -> Unit = {}
) {
    val s = LocalStrings.current
    val density = LocalDensity.current

    // ✅ LayoutSpec (MODERN / CLASSIC)
    val spec = remember(settings.layout) { layoutSpec(settings.layout) }
    val roads = spec.roads
    val flySpec = spec.fly
    val bigMin = minOf(flySpec.bigSize.width, flySpec.bigSize.height)
    val markDiameterRatio = flySpec.bigCircleDiameter / bigMin
    val markStrokeRatio = flySpec.bigCircleStrokeWidth / flySpec.bigCircleDiameter
    val markTextRatio = with(density) { 240.sp.toPx() } / flySpec.bigCircleDiameter
    val markTextYOffsetRatio = 20f / flySpec.bigCircleDiameter

    var inputResult by remember { mutableStateOf(InputGameResult()) }
    var shoeHistory by remember { mutableStateOf(ShoeHistory(shoeNumber = 1, tableNumber = settings.tableNumber)) }
    var overlayMode by remember { mutableStateOf(OverlayMode.NONE) }

    // playback state
    var isPlayback by remember { mutableStateOf(playbackMode) }
    var playbackIndex by remember { mutableIntStateOf(0) }
    val playbackResults = playbackHistory?.results ?: emptyList()
    val playbackStart = playbackHistory?.startDateTime ?: 0L
    val playbackEnd = playbackHistory?.endDateTime ?: 0L
    var isPlaying by remember { mutableStateOf(false) }
    var playbackJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Открываем на последней игре
    LaunchedEffect(isPlayback, playbackResults) {
        if (isPlayback && playbackResults.isNotEmpty()) {
            playbackIndex = playbackResults.size
        }
    }

    // рисуемые значения
    var uiShoeNumber by remember { mutableIntStateOf(1) }
    var uiHandNumber by remember { mutableIntStateOf(0) } // последняя сыгранная (0 если нет)

    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }
    val historyRepo = remember { ShoeHistoryRepository(context) }
    var shoeStartTime by remember { mutableStateOf(System.currentTimeMillis()) }

    var emulator by remember { mutableStateOf(Emulator()) }
    var demoJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var demoMode by remember { mutableStateOf(false) }
    var demoAnimJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var demoRunId by remember { mutableIntStateOf(0) } // токен “поколения” демо

    // --- Fly geometry comes from spec ---
    val bigOrigin = flySpec.bigOrigin
    val bigSize = flySpec.bigSize

    val fly = rememberFlyController()

    // --- Manual preview pop-in ---
    val previewY = remember { Animatable(140f) }
    val previewA = remember { Animatable(0f) }
    var lastPreview by remember { mutableStateOf(InputGameResult()) }
    val showPreview = inputResult.winner != null && !fly.active

    val scope = rememberCoroutineScope()


    // единая очередь демо событий
    val demoQueue = remember { Channel<DemoEvent>(capacity = Channel.UNLIMITED) }

    fun uiShoeNumberValue(raw: Int): Int =
        if (settings.shoeFromZero) (raw - 1).coerceAtLeast(0) else raw

    fun uiHandNumberValue(resultsCount: Int): Int =
        resultsCount + if (settings.handFromZero) 0 else 1

    fun snapFrom(gr: GameResult): InputGameResult =
        InputGameResult(
            winner = gr.winner,
            natural = gr.natural,
            pair = gr.pair,
            playerScore = gr.playerScore,
            bankerScore = gr.bankerScore
        )

    fun clearDemoQueue() {
        while (true) {
            val r = demoQueue.tryReceive()
            if (r.isFailure) break
        }
    }

    fun stopDemoImmediately() {
        demoRunId++              // инвалидируем все текущие демо-операции
        demoAnimJob?.cancel()    // отменяем showHoldThenFly, если он сейчас крутится
        demoAnimJob = null

        demoMode = false

        demoJob?.cancel()
        demoJob = null

        emulator.stop()
        clearDemoQueue()

        inputResult = InputGameResult()
        lastPreview = InputGameResult()

        scope.launch { fly.cancelAndReset() }

        emulator = Emulator()
    }

    fun startDemoNow(startShoeNumber: Int, startHandNumber: Int) {
        demoJob?.cancel()
        demoJob = null

        emulator.stop()
        emulator = Emulator()

        clearDemoQueue()

        demoMode = true

        demoJob = scope.launch {
            emulator.start(
                scope = this,
                startShoeNumber = startShoeNumber,
                startHandNumber = startHandNumber
            )
            emulator.events.collect { ev ->
                demoQueue.send(ev)
            }
        }
    }

    fun startDemoNow() {
        val startShoe = shoeHistory.shoeNumber
        val startHand = (shoeHistory.results.size + 1).coerceAtLeast(1)
        startDemoNow(startShoe, startHand)
    }

    // load once
    LaunchedEffect(Unit) {
        storage.loadShoeHistory()?.let { loaded ->
            shoeHistory = loaded
            uiShoeNumber = uiShoeNumberValue(loaded.shoeNumber)
            uiHandNumber = uiHandNumberValue(loaded.results.size)
        }
    }

    // autosave + sync numbers
    LaunchedEffect(shoeHistory) {
        storage.saveShoeHistory(shoeHistory)
        uiShoeNumber = uiShoeNumberValue(shoeHistory.shoeNumber)
        uiHandNumber = uiHandNumberValue(shoeHistory.results.size)
    }

    LaunchedEffect(settings.shoeFromZero, settings.handFromZero) {
        uiShoeNumber = uiShoeNumberValue(shoeHistory.shoeNumber)
        uiHandNumber = uiHandNumberValue(shoeHistory.results.size)
    }

    LaunchedEffect(settings.tableNumber) {
        if (shoeHistory.tableNumber != settings.tableNumber) {
            shoeHistory = shoeHistory.copy(tableNumber = settings.tableNumber)
        }
    }

    // Флаг для записи демо башмаков в историю
    val writeDemoHistory = true // можно быстро отключить

    fun saveCurrentShoeToHistory(force: Boolean = false) {
        if (shoeHistory.results.isEmpty()) return
        // Не пишем демо башмаки если флаг выключен и demoMode активен
        if (demoMode && !force && !writeDemoHistory) return
        val now = System.currentTimeMillis()
        val entry = ShoeHistoryEntry(
            shoeNumber = shoeHistory.shoeNumber,
            startDateTime = shoeStartTime,
            endDateTime = now,
            bankerWins = shoeHistory.results.count { it.winner == Winner.BANKER },
            playerWins = shoeHistory.results.count { it.winner == Winner.PLAYER },
            ties = shoeHistory.results.count { it.winner == Winner.TIE },
            bankerPairs = shoeHistory.results.count { it.pair.banker },
            playerPairs = shoeHistory.results.count { it.pair.player },
            naturals = shoeHistory.results.count { it.natural },
            hands = shoeHistory.results.size,
            results = shoeHistory.results // сохраняем все раздачи
        )
        historyRepo.add(entry)
        shoeStartTime = now
    }

    fun clearForNewHistory(newShoeNumber: Int) {
        // При demoMode учитываем writeDemoHistory
        saveCurrentShoeToHistory(force = demoMode && writeDemoHistory)
        shoeHistory = shoeHistory.copy(
            shoeNumber = newShoeNumber,
            tableNumber = settings.tableNumber,
            results = emptyList()
        )
        inputResult = InputGameResult()
        lastPreview = InputGameResult()
        uiShoeNumber = uiShoeNumberValue(newShoeNumber)
        uiHandNumber = uiHandNumberValue(0)
        if (newShoeNumber == 1) historyRepo.clear()
        shoeStartTime = System.currentTimeMillis()
    }

    LaunchedEffect(demoRequestId) {
        if (demoRequestId == 0) return@LaunchedEffect

        // ✅ при старте демо делаем reset и создаём новый башмак
        stopDemoImmediately()
        clearForNewHistory(newShoeNumber = 1)
        startDemoNow(startShoeNumber = 1, startHandNumber = 1)

        // ✅ запускаем демо
        startDemoNow()

        // ✅ “съедаем” запрос, чтобы при повторном входе на Main не стартовало снова
        onDemoRequestConsumed()
    }

    fun hasActiveInput(): Boolean {
        return inputResult.winner != null ||
                inputResult.pair.banker ||
                inputResult.pair.player ||
                inputResult.natural
    }

    fun undoLastHand() {
        if (shoeHistory.results.isNotEmpty()) {
            shoeHistory = shoeHistory.copy(results = shoeHistory.results.dropLast(1))
        }
    }

    fun confirmOverlay() {
        when (overlayMode) {
            OverlayMode.RESET -> clearForNewHistory(newShoeNumber = 1)
            OverlayMode.NEW_SHOE -> clearForNewHistory(newShoeNumber = shoeHistory.shoeNumber + 1)
            OverlayMode.UNDO -> undoLastHand()
            OverlayMode.DEMO -> startDemoNow()
            OverlayMode.NONE -> Unit
        }
        overlayMode = OverlayMode.NONE
    }

    fun cancelOverlay() {
        overlayMode = OverlayMode.NONE
    }

    // keep lastPreview synced while user toggles pairs/natural
    LaunchedEffect(inputResult) {
        if (inputResult.winner != null && !fly.active) {
            lastPreview = inputResult
        }
    }

    // manual preview “pop from below”
    LaunchedEffect(showPreview) {
        if (showPreview) {
            previewY.snapTo(420f)
            previewA.snapTo(0f)
            coroutineScope {
                awaitAll(
                    async {
                        previewY.animateTo(
                            0f,
                            animationSpec = spring(
                                stiffness = StiffnessMediumLow,
                                dampingRatio = 0.82f
                            )
                        )
                    },
                    async { previewA.animateTo(1f, animationSpec = tween(90)) }
                )
            }
        } else {
            previewA.animateTo(0f, animationSpec = tween(80))
        }
    }

    // очередь событий (Hand/NewShoe)
    LaunchedEffect(Unit) {
        while (true) {
            try {
                val ev = demoQueue.receive()
                when (ev) {
                    is DemoEvent.Hand -> {
                        val myRun = demoRunId

                        while (fly.active) delay(10)
                        if (myRun != demoRunId) continue

                        val committed = ev.result.copy(handNumber = shoeHistory.results.size + 1)

                        demoAnimJob?.cancel()
                        demoAnimJob = launch {
                            val snap = snapFrom(committed)
                            fly.updatePreview(snap)

                            val newAllCount = shoeHistory.results.size + 1

                            // ✅ ВАЖНО: НЕ scope.launch — ждём полёт прямо тут
                            fly.play(
                                holdMs = 1000L,            // ✅ как раньше в демо
                                animateAppear = true,      // ✅ появление снизу
                                allResultsCountAfterCommit = newAllCount,
                                getGeometry = {
                                    val bead = roads.beadRoad
                                    FlyGeometry(
                                        bigOrigin = flySpec.bigOrigin,
                                        bigSize = flySpec.bigSize,
                                        bead = BeadTarget(
                                            centerX = bead.centerX,
                                            topY = bead.topY,
                                            cellSize = bead.cellSize,
                                            colCount = bead.colCount,
                                            rows = bead.rows,
                                            overflowShift = bead.overflowShift,
                                            itemScale = spec.fly.beadTarget.itemScale // ✅ ДОБАВЬ
                                        ),
                                        appearFromBelowPx = flySpec.appearFromBelowPx
                                    )
                                },
                                onCommitBeforeFlight = {
                                    shoeHistory = shoeHistory.addResult(committed)
                                }
                            )
                        }

                        try {
                            demoAnimJob?.join()
                        } finally {
                            if (demoAnimJob?.isCompleted == true || demoAnimJob?.isCancelled == true) {
                                demoAnimJob = null
                            }
                        }
                    }

                    is DemoEvent.NewShoe -> {
                        val myRun = demoRunId
                        while (fly.active) delay(10)
                        if (myRun != demoRunId) continue

                        // Записываем предыдущий демо башмак в историю
                        saveCurrentShoeToHistory(force = writeDemoHistory)

                        shoeHistory = shoeHistory.copy(
                            shoeNumber = ev.shoeNumber,
                            results = emptyList()
                        )
                        uiShoeNumber = uiShoeNumberValue(ev.shoeNumber)
                        uiHandNumber = uiHandNumberValue(0)
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("DEMO", "demoQueue processor error", t)
            }
        }
    }

    fun applyGameKey(keyCode: Int) {
        if (fly.active) return

        when (keyCode) {
            AndroidKeyEvent.KEYCODE_1 -> inputResult =
                inputResult.copy(winner = Winner.BANKER, natural = false)

            AndroidKeyEvent.KEYCODE_2 -> inputResult =
                inputResult.copy(winner = Winner.TIE, natural = false)

            AndroidKeyEvent.KEYCODE_3 -> inputResult =
                inputResult.copy(winner = Winner.PLAYER, natural = false)

            AndroidKeyEvent.KEYCODE_4 -> inputResult =
                inputResult.copy(winner = Winner.BANKER, natural = true)

            AndroidKeyEvent.KEYCODE_5 -> inputResult =
                inputResult.copy(winner = Winner.TIE, natural = true)

            AndroidKeyEvent.KEYCODE_6 -> inputResult =
                inputResult.copy(winner = Winner.PLAYER, natural = true)

            AndroidKeyEvent.KEYCODE_7 ->
                inputResult =
                    inputResult.copy(pair = inputResult.pair.copy(banker = !inputResult.pair.banker))

            AndroidKeyEvent.KEYCODE_8 ->
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(
                        banker = !inputResult.pair.banker,
                        player = !inputResult.pair.player
                    )
                )

            AndroidKeyEvent.KEYCODE_9 ->
                inputResult =
                    inputResult.copy(pair = inputResult.pair.copy(player = !inputResult.pair.player))

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                val w = inputResult.winner ?: return

                val committed = GameResult(
                    handNumber = shoeHistory.results.size + 1,
                    winner = w,
                    playerScore = inputResult.playerScore,
                    bankerScore = inputResult.bankerScore,
                    pair = inputResult.pair,
                    natural = inputResult.natural
                )

                inputResult = InputGameResult()
                lastPreview = InputGameResult()

                val snap = snapFrom(committed)
                fly.updatePreview(snap)
                scope.launch {
                    val newAllCount = shoeHistory.results.size + 1

                    fly.play(
                        holdMs = 0L,
                        animateAppear = false,
                        allResultsCountAfterCommit = newAllCount,
                        getGeometry = {
                            // ✅ берём актуальные значения из spec/roads (на момент запуска)
                            val bead = roads.beadRoad
                            FlyGeometry(
                                bigOrigin = flySpec.bigOrigin,
                                bigSize = flySpec.bigSize,
                                bead = BeadTarget(
                                    centerX = bead.centerX,
                                    topY = bead.topY,
                                    cellSize = bead.cellSize,
                                    colCount = bead.colCount,
                                    rows = bead.rows,
                                    overflowShift = bead.overflowShift,
                                    itemScale = spec.fly.beadTarget.itemScale // ✅ ДОБАВЬ
                                ),
                                appearFromBelowPx = flySpec.appearFromBelowPx
                            )
                        },
                        onCommitBeforeFlight = {
                            shoeHistory = shoeHistory.addResult(committed)
                            uiHandNumber = uiHandNumberValue(shoeHistory.results.size) // уже обновилось после addResult через LaunchedEffect(shoeHistory)
                        }
                    )
                }
            }
        }
    }

    fun isGameKey(keyCode: Int): Boolean = when (keyCode) {
        AndroidKeyEvent.KEYCODE_1,
        AndroidKeyEvent.KEYCODE_2,
        AndroidKeyEvent.KEYCODE_3,
        AndroidKeyEvent.KEYCODE_4,
        AndroidKeyEvent.KEYCODE_5,
        AndroidKeyEvent.KEYCODE_6,
        AndroidKeyEvent.KEYCODE_7,
        AndroidKeyEvent.KEYCODE_8,
        AndroidKeyEvent.KEYCODE_9,
        AndroidKeyEvent.KEYCODE_R,
        AndroidKeyEvent.KEYCODE_N,
        AndroidKeyEvent.KEYCODE_U,
        AndroidKeyEvent.KEYCODE_ENTER,
        AndroidKeyEvent.KEYCODE_NUMPAD_ENTER,
        AndroidKeyEvent.KEYCODE_D -> true
        else -> false
    }

    fun handleKey(keyCode: Int) {
        // если демо работает — любая кнопка мгновенно выключает демо и чистит всё, без оверлеев
        if (demoMode) {
            stopDemoImmediately()
            return
        }

        // overlay confirm/cancel
        if (overlayMode != OverlayMode.NONE) {
            if (keyCode == AndroidKeyEvent.KEYCODE_ENTER || keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER) {
                confirmOverlay()
            } else {
                cancelOverlay()
            }
            return
        }

        // если летит — блокируем
        if (fly.active) return

        // D (когда демо выключено) — убираем запуск демо по кнопке D
        // if (keyCode == AndroidKeyEvent.KEYCODE_D) {
        //     overlayMode = OverlayMode.DEMO
        //     return
        // }

        if (keyCode == AndroidKeyEvent.KEYCODE_M) {
            onOpenMenu()
            return
        }

        // global commands
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_R -> {
                overlayMode = OverlayMode.RESET; return
            }

            AndroidKeyEvent.KEYCODE_N -> {
                overlayMode = OverlayMode.NEW_SHOE; return
            }

            AndroidKeyEvent.KEYCODE_U -> {
                if (hasActiveInput()) inputResult = InputGameResult()
                else overlayMode = OverlayMode.UNDO
                return
            }
        }

        // game input
        applyGameKey(keyCode)
    }

    // Обработка клавиш управления в режиме воспроизведения
    fun handlePlaybackKey(keyCode: Int) {
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_0 -> {
                isPlaying = false
                playbackJob?.cancel()
                onExitPlayback()
            }
            AndroidKeyEvent.KEYCODE_1 -> playbackIndex = 0
            AndroidKeyEvent.KEYCODE_2 -> {
                isPlaying = !isPlaying
                if (isPlaying) {
                    playbackIndex = 0 // Плей всегда с начала
                    playbackJob = scope.launch {
                        while (playbackIndex < playbackResults.size) {
                            playbackIndex++
                            delay(700)
                        }
                        isPlaying = false
                    }
                } else {
                    playbackJob?.cancel()
                }
            }
            AndroidKeyEvent.KEYCODE_3 -> playbackIndex = playbackResults.size
            AndroidKeyEvent.KEYCODE_PLUS, AndroidKeyEvent.KEYCODE_EQUALS, AndroidKeyEvent.KEYCODE_NUMPAD_ADD -> playbackIndex = (playbackIndex + 1).coerceAtMost(playbackResults.size)
            AndroidKeyEvent.KEYCODE_MINUS, AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT -> playbackIndex = (playbackIndex - 1).coerceAtLeast(0)
            else -> {
                isPlaying = false
                playbackJob?.cancel()
                onExitPlayback()
            }
        }
    }

    LaunchedEffect(isPlayback) {
        if (isPlayback) {
            KeyBus.events.collect { key ->
                handlePlaybackKey(key)
            }
        } else {
            KeyBus.events.collect { handleKey(it) }
        }
    }

    // Если режим воспроизведения активен, отображаем историю выбранного башмака
    val results = if (isPlayback && playbackHistory != null) playbackResults.take(playbackIndex) else shoeHistory.results

    // counters from history
    val winsAndPairs by remember(results) {
        derivedStateOf {
            val r = results
            val bankerWins = r.count { it.winner == Winner.BANKER }
            val tieWins = r.count { it.winner == Winner.TIE }
            val playerWins = r.count { it.winner == Winner.PLAYER }

            val bankerPairs = r.count { it.pair.banker }
            val playerPairs = r.count { it.pair.player }
            val naturals = r.count { it.natural }

            Triple(
                Triple(bankerWins, tieWins, playerWins),
                Triple(bankerPairs, naturals, playerPairs),
                0
            )
        }
    }
    val wins = winsAndPairs.first
    val pairs = winsAndPairs.second

    val overlayActive = overlayMode != OverlayMode.NONE

    // Панель управления воспроизведением
    if (isPlayback && playbackHistory != null) {
        PlaybackControls(
            isPlaying = isPlaying,
            onPlayPause = {
                isPlaying = !isPlaying
                if (isPlaying) {
                    playbackJob = scope.launch {
                        while (playbackIndex < playbackResults.size) {
                            playbackIndex++
                            kotlinx.coroutines.delay(700)
                        }
                        isPlaying = false
                    }
                } else {
                    playbackJob?.cancel()
                }
            },
            onStepBack = { playbackIndex = (playbackIndex - 1).coerceAtLeast(0) },
            onStepForward = { playbackIndex = (playbackIndex + 1).coerceAtMost(playbackResults.size) },
            onToStart = { playbackIndex = 0 },
            onToEnd = { playbackIndex = playbackResults.size },
            onExit = {
                isPlaying = false
                playbackJob?.cancel()
                onExitPlayback()
            }
        )
    }

    Box(Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .desaturate(overlayActive)
        ) {
            val density = LocalDensity.current
            fun pxToDp(px: Float) = with(density) { px.toDp() }

            // Пока секции остаются как есть (внутренние координаты),
            // но дороги и fly уже полностью из spec.
            val rLogo = spec.slots.logo
            if (rLogo.width > 1f && rLogo.height > 1f) {
                LogoSection(
                    modifier = Modifier
                        .requiredSize(pxToDp(rLogo.width), pxToDp(rLogo.height))
                        .graphicsLayer {
                            translationX = rLogo.left
                            translationY = rLogo.top
                        },
                    layout = spec.layout,
                    logoResId = R.drawable.logo_princess
                )
            }

            BigRoad(
                centerX = roads.bigRoad.centerX,
                topY = roads.bigRoad.topY,
                cellSize = roads.bigRoad.cellSize,
                colCount = roads.bigRoad.colCount,
                showNatural = settings.showNatural,
                showGrid = settings.showGrid,
                results = results
            )

            BeadRoad(
                centerX = roads.beadRoad.centerX,
                topY = roads.beadRoad.topY,
                cellSize = roads.beadRoad.cellSize,
                colCount = roads.beadRoad.colCount,
                rows = roads.beadRoad.rows,
                overflowShift = roads.beadRoad.overflowShift,
                results = results,
                showGrid = settings.showGrid,
                showNatural = settings.showNatural,
                showScore = settings.showScore,
                hideLastVisible = fly.hideLastVisible,
                useChineseSymbols = settings.useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
                layout = spec.layout // <--- добавлено
            )

            BigEyeBoyRoad(
                centerX = roads.bigEyeBoy.centerX,
                topY = roads.bigEyeBoy.topY,
                cellSize = roads.bigEyeBoy.cellSize,
                colCount = roads.bigEyeBoy.colCount,
                showGrid = settings.showGrid,
                results = results
            )
            SmallRoadRoad(
                centerX = roads.smallRoad.centerX,
                topY = roads.smallRoad.topY,
                cellSize = roads.smallRoad.cellSize,
                colCount = roads.smallRoad.colCount,
                showGrid = settings.showGrid,
                results = results
            )
            CockroachRoad(
                centerX = roads.cockroach.centerX,
                topY = roads.cockroach.topY,
                cellSize = roads.cockroach.cellSize,
                colCount = roads.cockroach.colCount,
                showGrid = settings.showGrid,
                results = results
            )

            val rMinMax = spec.slots.minMax

            MinMaxSection(
                modifier = Modifier
                    .requiredSize(pxToDp(rMinMax.width), pxToDp(rMinMax.height))
                    .graphicsLayer { translationX = rMinMax.left; translationY = rMinMax.top },
                layout = spec.layout,
                minRowValues = listOf(
                    formatMoneyInt(settings.minBankerPlayerBet, settings.currency, settings.currencyPosition, settings.thousandSeparator),
                    formatMoneyInt(settings.minTieBet,          settings.currency, settings.currencyPosition, settings.thousandSeparator),
                    formatMoneyInt(settings.minPairBet,         settings.currency, settings.currencyPosition, settings.thousandSeparator),
                ),
                maxRowValues = listOf(
                    formatMoneyInt(settings.maxBankerPlayerBet, settings.currency, settings.currencyPosition, settings.thousandSeparator),
                    formatMoneyInt(settings.maxTieBet,          settings.currency, settings.currencyPosition, settings.thousandSeparator),
                    formatMoneyInt(settings.maxPairBet,         settings.currency, settings.currencyPosition, settings.thousandSeparator),
                )
            )

            val rTSH = spec.slots.tableShoeHand
            TableShoeHandSection(
                modifier = Modifier
                    .requiredSize(pxToDp(rTSH.width), pxToDp(rTSH.height))
                    .graphicsLayer { translationX = rTSH.left; translationY = rTSH.top },
                layout = spec.layout,
                tableValue = settings.tableNumber.toString(),
                shoeValue = uiShoeNumber.toString(),
                handValue = uiHandNumber.toString()
            )

            val r = spec.slots.result
            ResultSection(
                modifier = Modifier
                    .requiredSize(pxToDp(r.width), pxToDp(r.height))
                    .graphicsLayer { translationX = r.left; translationY = r.top },
                layout = spec.layout,
                bankerScore = wins.first,
                tieScore = wins.second,
                playerScore = wins.third,
                bankerTitle = s.banker,
                playerTitle = s.player,
                tieTitle = s.tie,
                useChineseSymbols = settings.useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            val rPair = spec.slots.pair
            PairSection(
                modifier = Modifier
                    .requiredSize(pxToDp(rPair.width), pxToDp(rPair.height))
                    .graphicsLayer { translationX = rPair.left; translationY = rPair.top },
                layout = spec.layout,
                bankerPairCount = pairs.first,
                naturalCount = pairs.second,
                playerPairCount = pairs.third,
                showNatural = settings.showNatural
            )

            val rPred = spec.slots.prediction
            PredictionSection(
                modifier = Modifier
                    .requiredSize(pxToDp(rPred.width), pxToDp(rPred.height))
                    .graphicsLayer { translationX = rPred.left; translationY = rPred.top },
                layout = spec.layout,
                results = shoeHistory.results,
                useChineseSymbols = settings.useChineseSymbols,
                sectionTopAbsPx = rPred.top,
                derivedTopYsAbs = spec.predictionDerivedTopYsAbs,
                forceLightPanels = true,
                panelColors = PredictionPanelColors(
                    tileBackground = Color(0xFFF1F3F6),
                    tileInner = Color(0xFFFFFFFF),
                    tileBorder = Color(0xFF0F172A).copy(alpha = 0.18f), // чуть темнее кант, чтобы не было “пластика”
                    tileShadow = Color.Black.copy(alpha = 0.34f),
                    badgeCircleBackground = Color(0xFFF8FAFC)
                ),
                style = PredictionSectionStyle(
                    ribbonWeaveAlpha = 0.035f,           // 👈 меньше “пыли” на тёмном
                    ribbonWeaveBlend = BlendMode.Softlight,
                    ribbonSweepAlpha = 0.07f
                )
            )

            // Надпись с датой вместо дисклеймера
            if (isPlayback && playbackHistory != null) {
                val rDisc = spec.slots.disclaimer
                DisclaimerSection(
                    modifier = Modifier
                        .requiredSize(pxToDp(rDisc.width), pxToDp(rDisc.height))
                        .graphicsLayer { translationX = rDisc.left; translationY = rDisc.top },
                    layout = spec.layout,
                    text = "${formatDate(playbackStart)} — ${formatDate(playbackEnd)}"
                )
            } else if (settings.showDisclaimer) {
                val rDisc = spec.slots.disclaimer
                DisclaimerSection(
                    modifier = Modifier
                        .requiredSize(pxToDp(rDisc.width), pxToDp(rDisc.height))
                        .graphicsLayer { translationX = rDisc.left; translationY = rDisc.top },
                    layout = spec.layout,
                    text = if (demoMode) s.disclaimerDemoMode else s.disclaimerMalfunctionsVoidAllResults
                )
            }

            if (settings.showTableDifferential) {
                val rDiff = spec.slots.differential
                DifferentialSection(
                    modifier = Modifier
                        .requiredSize(pxToDp(rDiff.width), pxToDp(rDiff.height))
                        .graphicsLayer { translationX = rDiff.left; translationY = rDiff.top },
                    layout = spec.layout,
                    amountText = formatMoneyInt(
                        settings.maxTableDifferential,
                        settings.currency,
                        settings.currencyPosition,
                        settings.thousandSeparator
                    ),
                    label = s.maximumTableDifferentialLabel
                )
            }

            // manual preview while typing
            if (lastPreview.winner != null && previewA.value > 0.01f && !fly.active) {
                GameResultItem(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = previewY.value }
                        .alpha(previewA.value),

                    origin = bigOrigin,
                    itemSize = bigSize,

                    result = when (lastPreview.winner!!) {
                        Winner.BANKER -> UiGameResult.BANKER
                        Winner.PLAYER -> UiGameResult.PLAYER
                        Winner.TIE -> UiGameResult.TIE
                    },
                    isBankerPair = lastPreview.pair.banker,
                    isPlayerPair = lastPreview.pair.player,
                    isNatural = lastPreview.natural,
                    showNatural = settings.showNatural,
                    showScore = settings.showScore,
                    useChineseSymbols = settings.useChineseSymbols,
                    resultScore = when (lastPreview.winner!!) {
                        Winner.BANKER -> lastPreview.bankerScore
                        Winner.PLAYER -> lastPreview.playerScore
                        Winner.TIE -> null
                    },
                    bigCircleDiameter = flySpec.bigCircleDiameter,
                    bigCircleStrokeWidth = flySpec.bigCircleStrokeWidth,
                )
            }
        }

        // fly overlay (demo appearance/hold + flight)
        if (fly.active && (fly.preview as? InputGameResult)?.winner != null) {
            val p = fly.preview as InputGameResult

            val density = LocalDensity.current
            fun pxToDp(px: Float) = with(density) { px.toDp() }

            Box(
                modifier = Modifier
                    .requiredSize(pxToDp(bigSize.width), pxToDp(bigSize.height))
                    .graphicsLayer {
                        translationX = fly.x.value
                        translationY = fly.y.value
                        scaleX = fly.scale.value
                        scaleY = fly.scale.value
                        alpha = fly.alpha.value
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                GameResultItem(
                    modifier = Modifier.fillMaxSize(),
                    origin = Offset.Zero,
                    itemSize = bigSize,
                    result = when (p.winner!!) {
                        Winner.BANKER -> UiGameResult.BANKER
                        Winner.PLAYER -> UiGameResult.PLAYER
                        Winner.TIE -> UiGameResult.TIE
                    },
                    isBankerPair = p.pair.banker,
                    isPlayerPair = p.pair.player,
                    isNatural = p.natural,
                    showNatural = settings.showNatural,
                    showScore = settings.showScore,
                    useChineseSymbols = settings.useChineseSymbols,
                    resultScore = when (p.winner!!) {
                        Winner.BANKER -> p.bankerScore
                        Winner.PLAYER -> p.playerScore
                        Winner.TIE -> null
                    },
                    bigCircleDiameter = flySpec.bigCircleDiameter,
                    bigCircleStrokeWidth = flySpec.bigCircleStrokeWidth,
                )
            }
        }

        // dim layer
        if (overlayActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }

        // overlay
        if (overlayActive) {
            val title = when (overlayMode) {
                OverlayMode.RESET -> s.reset
                OverlayMode.NEW_SHOE -> s.newShoe
                OverlayMode.UNDO -> s.undo
                OverlayMode.DEMO -> s.demoMode
                OverlayMode.NONE -> ""
            }
            val subtitle = when (overlayMode) {
                OverlayMode.RESET -> s.pressEnterConfirmReset
                OverlayMode.NEW_SHOE -> s.pressEnterConfirmNewShoe
                OverlayMode.UNDO -> s.pressEnterConfirmUndo
                OverlayMode.DEMO -> s.pressEnterStartDemo
                OverlayMode.NONE -> ""
            }

            MessageOverlay(
                title = title,
                subtitle = subtitle,
                titleStyle = TextStyle(
                    color = Color.White,
                    fontSize = 140.sp,
                    fontWeight = FontWeight.Bold
                ),
                subtitleStyle = TextStyle(
                    color = Color.White,
                    fontSize = 22.sp
                )
            )
        }
    }
}

@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onToStart: () -> Unit,
    onToEnd: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .zIndex(100f)
    ) {
        // Панель управления по центру
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
                .background(Color(0xCC222B3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlaybackButton("⏮", onToStart)
            Spacer(Modifier.width(8.dp))
            PlaybackButton("⏪\uFE0E", onStepBack)
            Spacer(Modifier.width(8.dp))
            PlaybackButton(if (isPlaying) "⏸\uFE0E" else "▶", onPlayPause)
            Spacer(Modifier.width(8.dp))
            PlaybackButton("⏩\uFE0E", onStepForward)
            Spacer(Modifier.width(8.dp))
            PlaybackButton("⏭", onToEnd)
            Spacer(Modifier.width(16.dp))
            PlaybackButton("✕", onExit)
        }
    }
}

@Composable
private fun PlaybackButton(text: String, onClick: () -> Unit) {
    val defaultColor = Color(0xFF1FA7FF)
    val pressedColor = Color(0xFFFF9800)
    var pressed by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(48.dp)
            .background(if (pressed) pressedColor else defaultColor, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            awaitRelease()
                        } finally {
                            pressed = false
                        }
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
