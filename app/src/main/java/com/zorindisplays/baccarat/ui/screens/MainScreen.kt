package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.R
import com.zorindisplays.baccarat.emulator.DemoEvent
import com.zorindisplays.baccarat.emulator.Emulator
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.ShoeHistory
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
import com.zorindisplays.baccarat.ui.components.sections.PredictionSection
import com.zorindisplays.baccarat.ui.components.sections.ResultSection
import com.zorindisplays.baccarat.ui.components.sections.TableShoeHandSection
import com.zorindisplays.baccarat.ui.components.roads.GameResult as UiGameResult
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

private enum class OverlayMode { NONE, RESET, NEW_SHOE, UNDO }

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
fun MainScreen() {
    var inputResult by remember { mutableStateOf(InputGameResult()) }
    var shoeHistory by remember { mutableStateOf(ShoeHistory(1, 1)) }
    var overlayMode by remember { mutableStateOf(OverlayMode.NONE) }

    var uiShoeNumber by remember { mutableIntStateOf(1) }
    var uiHandNumber by remember { mutableIntStateOf(0) } // последняя сыгранная (0 если нет)

    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    val emulator = remember { Emulator() }
    var demoMode by remember { mutableStateOf(false) }

    // --- BeadRoad params ---
    val beadCenterX = 477f
    val beadTopY = 562f
    val beadCell = 73f
    val beadCols = 12
    val beadRows = 6
    val beadOverflow = OverflowShift.COLUMN

    // --- Big geometry ---
    val bigOrigin = Offset(695f, 200f)
    val bigSize = Size(716f, 724f)

    // --- Fly state ---
    var flyActive by remember { mutableStateOf(false) }
    var flyPreview by remember { mutableStateOf<InputGameResult?>(null) }
    var flyCommitResult by remember { mutableStateOf<GameResult?>(null) }

    val flyX = remember { Animatable(0f) }
    val flyY = remember { Animatable(0f) }
    val flyScale = remember { Animatable(1f) }
    val flyAlpha = remember { Animatable(0f) }

    // --- Manual preview pop-in ---
    val previewY = remember { Animatable(140f) }
    val previewA = remember { Animatable(0f) }
    var lastPreview by remember { mutableStateOf(InputGameResult()) }
    val showPreview = inputResult.winner != null && !flyActive

    val scope = rememberCoroutineScope()
    val demoQueue = remember { Channel<DemoEvent>(capacity = Channel.UNLIMITED) }

    fun snapFrom(gr: GameResult): InputGameResult =
        InputGameResult(
            winner = gr.winner,
            natural = gr.natural,
            pair = gr.pair,
            playerScore = gr.playerScore,
            bankerScore = gr.bankerScore
        )

    // load once
    LaunchedEffect(Unit) {
        storage.loadShoeHistory()?.let { loaded ->
            shoeHistory = loaded
            uiShoeNumber = loaded.shoeNumber
            uiHandNumber = loaded.results.size
        }
    }

    // autosave + sync numbers
    LaunchedEffect(shoeHistory) {
        storage.saveShoeHistory(shoeHistory)
        uiShoeNumber = shoeHistory.shoeNumber
        uiHandNumber = shoeHistory.results.size
    }

    fun clearForNewHistory(newShoeNumber: Int) {
        shoeHistory = shoeHistory.copy(shoeNumber = newShoeNumber, results = emptyList())
        inputResult = InputGameResult()
        uiShoeNumber = newShoeNumber
        uiHandNumber = 0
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
            OverlayMode.NONE -> Unit
        }
        overlayMode = OverlayMode.NONE
    }

    fun cancelOverlay() {
        overlayMode = OverlayMode.NONE
    }

    // keep lastPreview synced while user toggles pairs/natural
    LaunchedEffect(inputResult) {
        if (inputResult.winner != null && !flyActive) {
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
                            animationSpec = spring(stiffness = StiffnessMediumLow, dampingRatio = 0.82f)
                        )
                    },
                    async { previewA.animateTo(1f, animationSpec = tween(90)) }
                )
            }
        } else {
            previewA.animateTo(0f, animationSpec = tween(80))
        }
    }

    /**
     * ✅ demo: появление снизу -> hold -> fly
     * ✅ manual: можно без hold, но появление/hold не нужно (ручной preview уже есть)
     */
    suspend fun showHoldThenFly(commit: GameResult, snap: InputGameResult, holdMs: Long, animateAppear: Boolean) {
        val newAllCount = shoeHistory.results.size + 1
        val targetTopLeft = beadTargetForNewResult(
            centerX = beadCenterX,
            topY = beadTopY,
            cellSize = beadCell,
            colCount = beadCols,
            rows = beadRows,
            overflowShift = beadOverflow,
            allResultsCount = newAllCount
        ).let { Offset(it.x.roundToInt().toFloat(), it.y.roundToInt().toFloat()) }

        val targetScale = beadCell / bigSize.width

        flyPreview = snap
        flyCommitResult = commit
        flyActive = true

        // обновляем счетчики сразу “после каждой раздачи”
        uiHandNumber = commit.handNumber
        uiShoeNumber = shoeHistory.shoeNumber

        // стартовая поза
        flyX.snapTo(bigOrigin.x)
        flyScale.snapTo(1f)

        if (animateAppear) {
            // ✅ вылет снизу как у ручного
            flyY.snapTo(bigOrigin.y + 420f)
            flyAlpha.snapTo(0f)

            coroutineScope {
                awaitAll(
                    async {
                        flyY.animateTo(
                            bigOrigin.y,
                            animationSpec = spring(stiffness = StiffnessMediumLow, dampingRatio = 0.82f)
                        )
                    },
                    async { flyAlpha.animateTo(1f, animationSpec = tween(90)) }
                )
            }
        } else {
            flyY.snapTo(bigOrigin.y)
            flyAlpha.snapTo(1f)
        }

        if (holdMs > 0) delay(holdMs)

        // полёт
        coroutineScope {
            awaitAll(
                async { flyX.animateTo(targetTopLeft.x, animationSpec = tween(220)) },
                async {
                    flyY.animateTo(
                        targetTopLeft.y,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.82f)
                    )
                },
                async {
                    flyScale.animateTo(
                        targetScale * 0.96f,
                        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.80f)
                    )
                    flyScale.animateTo(
                        targetScale,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.95f)
                    )
                },
                async { flyAlpha.animateTo(1.98f, animationSpec = tween(140)) }
            )
        }

        flyCommitResult?.let { shoeHistory = shoeHistory.addResult(it) }

        flyAlpha.animateTo(0f, animationSpec = tween(90))

        flyCommitResult = null
        flyPreview = null
        flyActive = false
    }

    // очередь событий (Hand/NewShoe)
    LaunchedEffect(Unit) {
        demoQueue.consumeEach { ev ->
            when (ev) {
                is DemoEvent.Hand -> {
                    while (flyActive) delay(10)

                    val committed = ev.result.copy(handNumber = shoeHistory.results.size + 1)

                    val hold = if (demoMode) 1000L else 0L
                    val appear = demoMode // ✅ только в demo анимируем появление (ручной preview уже есть)

                    showHoldThenFly(
                        commit = committed,
                        snap = snapFrom(committed),
                        holdMs = hold,
                        animateAppear = appear
                    )
                }

                is DemoEvent.NewShoe -> {
                    while (flyActive) delay(10)
                    shoeHistory = shoeHistory.copy(shoeNumber = ev.shoeNumber, results = emptyList())
                    uiShoeNumber = ev.shoeNumber
                    uiHandNumber = 0
                }
            }
        }
    }

    // ✅ demo start/stop + init от текущей раздачи
    LaunchedEffect(demoMode) {
        emulator.stop()
        if (demoMode) {
            val startShoe = shoeHistory.shoeNumber
            val startHand = (shoeHistory.results.size + 1).coerceAtLeast(1)

            emulator.start(
                scope = this,
                startShoeNumber = startShoe,
                startHandNumber = startHand
            )

            emulator.events.collect { ev ->
                demoQueue.send(ev)
            }
        }
    }

    fun applyGameKey(keyCode: Int) {
        if (flyActive) return

        when (keyCode) {
            AndroidKeyEvent.KEYCODE_1 -> inputResult = inputResult.copy(winner = Winner.BANKER, natural = false)
            AndroidKeyEvent.KEYCODE_2 -> inputResult = inputResult.copy(winner = Winner.TIE, natural = false)
            AndroidKeyEvent.KEYCODE_3 -> inputResult = inputResult.copy(winner = Winner.PLAYER, natural = false)
            AndroidKeyEvent.KEYCODE_4 -> inputResult = inputResult.copy(winner = Winner.BANKER, natural = true)
            AndroidKeyEvent.KEYCODE_5 -> inputResult = inputResult.copy(winner = Winner.TIE, natural = true)
            AndroidKeyEvent.KEYCODE_6 -> inputResult = inputResult.copy(winner = Winner.PLAYER, natural = true)

            AndroidKeyEvent.KEYCODE_7 ->
                inputResult = inputResult.copy(pair = inputResult.pair.copy(banker = !inputResult.pair.banker))

            AndroidKeyEvent.KEYCODE_8 ->
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(
                        banker = !inputResult.pair.banker,
                        player = !inputResult.pair.player
                    )
                )

            AndroidKeyEvent.KEYCODE_9 ->
                inputResult = inputResult.copy(pair = inputResult.pair.copy(player = !inputResult.pair.player))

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
                scope.launch { demoQueue.send(DemoEvent.Hand(committed)) }
            }
        }
    }

    fun handleKey(keyCode: Int) {
        if (overlayMode != OverlayMode.NONE) {
            if (keyCode == AndroidKeyEvent.KEYCODE_ENTER || keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER) {
                confirmOverlay()
            } else {
                cancelOverlay()
            }
            return
        }

        if (flyActive) return

        // ✅ D toggle demo
        if (keyCode == AndroidKeyEvent.KEYCODE_D) {
            demoMode = !demoMode
            return
        }

        when (keyCode) {
            AndroidKeyEvent.KEYCODE_R -> { overlayMode = OverlayMode.RESET; return }
            AndroidKeyEvent.KEYCODE_N -> { overlayMode = OverlayMode.NEW_SHOE; return }
            AndroidKeyEvent.KEYCODE_U -> {
                if (hasActiveInput()) inputResult = InputGameResult()
                else overlayMode = OverlayMode.UNDO
                return
            }
        }

        applyGameKey(keyCode)
    }

    LaunchedEffect(Unit) {
        KeyBus.events.collect { handleKey(it) }
    }

    // counters from history
    val winsAndPairs by remember(shoeHistory) {
        derivedStateOf {
            val r = shoeHistory.results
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

    Box(Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .desaturate(overlayActive)
        ) {

            LogoSection(logoResId = R.drawable.logo_princess)

            BigRoad(
                centerX = 960f,
                topY = 185f,
                cellSize = 46f,
                colCount = 40,
                results = shoeHistory.results
            )

            BeadRoad(
                centerX = beadCenterX,
                topY = beadTopY,
                cellSize = beadCell,
                colCount = beadCols,
                rows = beadRows,
                overflowShift = beadOverflow,
                results = shoeHistory.results
            )

            BigEyeBoyRoad(centerX = 1534f, topY = 562f, cellSize = 23f, colCount = 30, results = shoeHistory.results)
            SmallRoadRoad(centerX = 1534f, topY = 712f, cellSize = 23f, colCount = 30, results = shoeHistory.results)
            CockroachRoad(centerX = 1534f, topY = 862f, cellSize = 23f, colCount = 30, results = shoeHistory.results)

            MinMaxSection()

            TableShoeHandSection(
                tableValue = shoeHistory.tableNumber.toString(),
                shoeValue = uiShoeNumber.toString(),
                handValue = uiHandNumber.toString()
            )

            ResultSection(
                bankerScore = wins.first,
                tieScore = wins.second,
                playerScore = wins.third
            )

            PairSection(
                bankerPairCount = pairs.first,
                naturalCount = pairs.second,
                playerPairCount = pairs.third
            )

            PredictionSection(results = shoeHistory.results)

            DisclaimerSection()
            DifferentialSection(amountText = "100000€")

            // manual preview while typing
            if (lastPreview.winner != null && previewA.value > 0.01f && !flyActive) {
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
                    resultScore = when (lastPreview.winner!!) {
                        Winner.BANKER -> lastPreview.bankerScore
                        Winner.PLAYER -> lastPreview.playerScore
                        Winner.TIE -> null
                    }
                )
            }
        }

        // fly overlay (используется и для demo “появился/повис”, и для полёта)
        if (flyActive && flyPreview?.winner != null) {
            val density = LocalDensity.current
            fun pxToDp(px: Float) = with(density) { px.toDp() }

            Box(
                modifier = Modifier
                    .requiredSize(pxToDp(bigSize.width), pxToDp(bigSize.height))
                    .graphicsLayer {
                        translationX = flyX.value
                        translationY = flyY.value
                        scaleX = flyScale.value
                        scaleY = flyScale.value
                        alpha = flyAlpha.value
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                GameResultItem(
                    modifier = Modifier.fillMaxSize(),
                    origin = Offset.Zero,
                    itemSize = bigSize,
                    result = when (flyPreview!!.winner!!) {
                        Winner.BANKER -> UiGameResult.BANKER
                        Winner.PLAYER -> UiGameResult.PLAYER
                        Winner.TIE -> UiGameResult.TIE
                    },
                    isBankerPair = flyPreview!!.pair.banker,
                    isPlayerPair = flyPreview!!.pair.player,
                    isNatural = flyPreview!!.natural,
                    resultScore = when (flyPreview!!.winner!!) {
                        Winner.BANKER -> flyPreview!!.bankerScore
                        Winner.PLAYER -> flyPreview!!.playerScore
                        Winner.TIE -> null
                    }
                )
            }
        }

        if (overlayActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }

        if (overlayActive) {
            val title = when (overlayMode) {
                OverlayMode.RESET -> "RESET"
                OverlayMode.NEW_SHOE -> "NEW SHOE"
                OverlayMode.UNDO -> "UNDO"
                OverlayMode.NONE -> ""
            }
            val subtitle = when (overlayMode) {
                OverlayMode.RESET -> "PRESS ENTER TO CONFIRM RESET OR ANY OTHER KEY TO CANCEL"
                OverlayMode.NEW_SHOE -> "PRESS ENTER TO CONFIRM NEW SHOE OR ANY OTHER KEY TO CANCEL"
                OverlayMode.UNDO -> "PRESS ENTER TO CONFIRM UNDO OR ANY OTHER KEY TO CANCEL"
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