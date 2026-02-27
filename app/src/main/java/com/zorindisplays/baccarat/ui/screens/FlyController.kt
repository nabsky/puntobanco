package com.zorindisplays.baccarat.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.zorindisplays.baccarat.ui.components.roads.OverflowShift
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

data class FlyGeometry(
    val bigOrigin: Offset,
    val bigSize: Size,
    val bead: BeadTarget,
    val appearFromBelowPx: Float
)

data class BeadTarget(
    val centerX: Float,
    val topY: Float,
    val cellSize: Float,
    val colCount: Int,
    val rows: Int,
    val overflowShift: OverflowShift,
    val itemScale: Float = 1f // ✅ ДОБАВЬ
)

private fun beadTargetForNewResult(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    rows: Int,
    overflowShift: OverflowShift,
    allResultsCountAfterCommit: Int
): Offset {
    val width = colCount * cellSize
    val left = centerX - width / 2f
    val capacity = rows * colCount

    val visibleCount = if (allResultsCountAfterCommit <= capacity) {
        allResultsCountAfterCommit
    } else {
        when (overflowShift) {
            OverflowShift.CELL -> capacity
            OverflowShift.COLUMN -> {
                val overflowCells = allResultsCountAfterCommit - capacity
                val overflowCols = ceil(overflowCells / rows.toDouble()).toInt()
                val dropCells = overflowCols * rows
                (allResultsCountAfterCommit - dropCells).coerceAtMost(capacity)
            }
        }
    }

    val index = (visibleCount - 1).coerceAtLeast(0)
    val col = index / rows
    val row = index % rows
    return Offset(left + col * cellSize, topY + row * cellSize)
}

class FlyController {
    var active by mutableStateOf(false)
        private set

    var hideLastVisible by mutableStateOf(false)
        private set

    var preview by mutableStateOf<Any?>(null)
        private set

    val x = Animatable(0f)
    val y = Animatable(0f)
    val scale = Animatable(1f)
    val alpha = Animatable(0f)

    fun updatePreview(obj: Any?) {
        preview = obj
    }

    suspend fun cancelAndReset() {
        active = false
        hideLastVisible = false
        preview = null

        x.stop(); y.stop(); scale.stop(); alpha.stop()
        alpha.snapTo(0f)
        scale.snapTo(1f)
    }

    suspend fun play(
        holdMs: Long,
        animateAppear: Boolean,
        allResultsCountAfterCommit: Int,
        getGeometry: () -> FlyGeometry,
        onCommitBeforeFlight: () -> Unit
    ) {
        hideLastVisible = false

        val geomNow = getGeometry()
        val bigOrigin = geomNow.bigOrigin
        val bigSize = geomNow.bigSize
        val bead = geomNow.bead

        val targetCellTopLeft = beadTargetForNewResult(
            centerX = bead.centerX,
            topY = bead.topY,
            cellSize = bead.cellSize,
            colCount = bead.colCount,
            rows = bead.rows,
            overflowShift = bead.overflowShift,
            allResultsCountAfterCommit = allResultsCountAfterCommit
        ).let { Offset(it.x.roundToInt().toFloat(), it.y.roundToInt().toFloat()) }

// ✅ учитываем уменьшенный item внутри клетки (RETRO)
        val itemSize = bead.cellSize * bead.itemScale
        val inset = (bead.cellSize - itemSize) / 2f

        val targetTopLeft = Offset(
            targetCellTopLeft.x + inset,
            targetCellTopLeft.y + inset
        )

// ✅ финальный scale должен соответствовать itemSize, а не cellSize
        val targetScale = itemSize / min(bigSize.width, bigSize.height)

        active = true
        currentCoroutineContext().ensureActive()

        x.snapTo(bigOrigin.x)
        scale.snapTo(1f)

        if (animateAppear) {
            val appear = geomNow.appearFromBelowPx
            y.snapTo(bigOrigin.y + appear)
            alpha.snapTo(0f)
            coroutineScope {
                awaitAll(
                    async {
                        y.animateTo(
                            bigOrigin.y,
                            animationSpec = spring(
                                stiffness = StiffnessMediumLow,
                                dampingRatio = 0.82f
                            )
                        )
                    },
                    async { alpha.animateTo(1f, animationSpec = tween(90)) }
                )
            }
        } else {
            y.snapTo(bigOrigin.y)
            alpha.snapTo(1f)
        }

        currentCoroutineContext().ensureActive()

        if (holdMs > 0) delay(holdMs)
        currentCoroutineContext().ensureActive()

        onCommitBeforeFlight()
        hideLastVisible = true

        coroutineScope {
            awaitAll(
                async { x.animateTo(targetTopLeft.x, animationSpec = tween(220)) },
                async {
                    y.animateTo(
                        targetTopLeft.y,
                        animationSpec = spring(
                            stiffness = StiffnessMediumLow,
                            dampingRatio = 0.82f
                        )
                    )
                },
                async {
                    scale.animateTo(
                        targetScale,
                        animationSpec = spring(
                            stiffness = StiffnessMediumLow,
                            dampingRatio = 1f
                        )
                    )
                }
            )
        }

        hideLastVisible = false
        alpha.animateTo(0f, animationSpec = tween(10))

        preview = null
        active = false
    }
}

@Composable
fun rememberFlyController(): FlyController = remember { FlyController() }