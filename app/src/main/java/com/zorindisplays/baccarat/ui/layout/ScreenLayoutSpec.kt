package com.zorindisplays.baccarat.ui.layout

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.zorindisplays.baccarat.ui.components.roads.OverflowShift

enum class UiLayout { MODERN, CLASSIC, RETRO }

data class ScreenLayoutSpec(
    val layout: UiLayout,
    val roads: RoadsSpec,
    val fly: FlySpec,
    val slots: SlotsSpec,
    val styles: StylesSpec,
    val predictionDerivedTopYsAbs: List<Float>,
)

data class RoadsSpec(
    val bigRoad: BigRoadSpec,
    val beadRoad: BeadRoadSpec,
    val bigEyeBoy: DerivedRoadSpec,
    val smallRoad: DerivedRoadSpec,
    val cockroach: DerivedRoadSpec,
)

data class BigRoadSpec(
    val centerX: Float,
    val topY: Float,
    val cellSize: Float,
    val colCount: Int,
)

data class BeadRoadSpec(
    val centerX: Float,
    val topY: Float,
    val cellSize: Float,
    val colCount: Int,
    val rows: Int,
    val overflowShift: OverflowShift,
)

data class DerivedRoadSpec(
    val centerX: Float,
    val topY: Float,
    val cellSize: Float,
    val colCount: Int,
)

data class FlySpec(
    val bigOrigin: Offset,
    val bigSize: Size,
    val beadTarget: BeadTargetSpec,
    val bigCircleDiameter: Float,
    val bigCircleStrokeWidth: Float = 25f,
    val appearFromBelowPx: Float = 420f
)

data class BeadTargetSpec(
    val centerX: Float,
    val topY: Float,
    val cellSize: Float,
    val colCount: Int,
    val rows: Int,
    val overflowShift: OverflowShift,
    val itemScale: Float = 1f,
)

/**
 * "Слоты" — где на экране должен стоять каждый блок.
 * Rect удобнее, потому что и позиция, и размер в одном.
 */
data class SlotsSpec(
    val logo: Rect,
    val tableShoeHand: Rect,
    val minMax: Rect,
    val result: Rect,
    val pair: Rect,
    val prediction: Rect,
    val disclaimer: Rect,
    val differential: Rect,
)

/**
 * Стили секций (не геометрия).
 * Сюда же потом можно вынести размеры шрифта/плотность и т.д.
 */
data class StylesSpec(
    val minMaxColumns: Int, // 1 (classic) / 2 (modern)
)