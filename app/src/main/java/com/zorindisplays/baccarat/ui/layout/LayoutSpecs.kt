package com.zorindisplays.baccarat.ui.layout

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.zorindisplays.baccarat.ui.components.roads.OverflowShift

fun layoutSpec(layout: UiLayout): ScreenLayoutSpec = when (layout) {
    UiLayout.MODERN -> modernSpec()
    UiLayout.CLASSIC -> classicSpec()
    UiLayout.RETRO -> retroSpec()
}

private fun modernSpec(): ScreenLayoutSpec {
    // Взято из твоего MainScreen (текущие значения)
    val beadCenterX = 477f
    val beadTopY = 562f
    val beadCell = 73f
    val beadCols = 12
    val beadRows = 6
    val beadOverflow = OverflowShift.COLUMN

    val bigOrigin = Offset(695f, 200f)
    val bigSize = Size(716f, 724f)

    return ScreenLayoutSpec(
        layout = UiLayout.MODERN,
        roads = RoadsSpec(
            bigRoad = BigRoadSpec(
                centerX = 960f,
                topY = 185f,
                cellSize = 46f,
                colCount = 40
            ),
            beadRoad = BeadRoadSpec(
                centerX = beadCenterX,
                topY = beadTopY,
                cellSize = beadCell,
                colCount = beadCols,
                rows = beadRows,
                overflowShift = beadOverflow
            ),
            bigEyeBoy = DerivedRoadSpec(
                centerX = 1534f,
                topY = 562f,
                cellSize = 23f,
                colCount = 30
            ),
            smallRoad = DerivedRoadSpec(
                centerX = 1534f,
                topY = 712f,
                cellSize = 23f,
                colCount = 30
            ),
            cockroach = DerivedRoadSpec(
                centerX = 1534f,
                topY = 862f,
                cellSize = 23f,
                colCount = 30
            )
        ),
        fly = FlySpec(
            bigOrigin = bigOrigin,
            bigSize = bigSize,
            beadTarget = BeadTargetSpec(
                centerX = beadCenterX,
                topY = beadTopY,
                cellSize = beadCell,
                colCount = beadCols,
                rows = beadRows,
                overflowShift = beadOverflow
            ),
            bigCircleDiameter = 690f,
            bigCircleStrokeWidth = 25f,
            appearFromBelowPx = 420f
        ),
        slots = SlotsSpec(
            logo = Rect(Offset(916f, 0f), Size(274f, 185f)),
            tableShoeHand = Rect(Offset(1262f, 12f), Size(618f, 161f)),
            minMax = Rect(Offset(40f, 12f), Size(804f, 161f)),
            result = Rect(Offset(40f, 461f), Size(876f, 101f)),
            pair = Rect(Offset(1190f, 461f), Size(690f, 101f)),
            prediction = Rect(Offset(916f, 461f), Size(274f, 619f)),
            disclaimer = Rect(Offset(40f, 1000f), Size(876f, 68f)),
            differential = Rect(Offset(1190f, 1000f), Size(690f, 68f)),
        ),
        predictionDerivedTopYsAbs = listOf(562f, 712f, 862f),
        styles = StylesSpec(
            minMaxColumns = 2
        )
    )
}

private fun classicSpec(): ScreenLayoutSpec {
    // Classic из SVG:
    // bead=14, bigRoad=37, smallRoad=74.
    //
    // Derived-пара (bigEye + cockroach) в SVG визуально одинаковой ширины,
    // но по факту ты перераспределил общую ширину 1850 так:
    // bigEyeBoy = 38 колонок (38*25=950)
    // cockroach = 36 колонок (36*25=900)
    // Итого 950+900=1850 (то есть "big eye стал больше за счёт cockroach").

    val beadRect = Rect(Offset(35f, 20f), Size(910f, 390f))
    val bigRoadRect = Rect(Offset(35f, 430f), Size(1850f, 300f))
    val smallRoadRect = Rect(Offset(35f, 740f), Size(1850f, 150f))
    val bigEyeRect = Rect(Offset(35f, 900f), Size(925f, 150f))
    val cockroachRect = Rect(Offset(960f, 900f), Size(925f, 150f))

    val bigItemRect = Rect(Offset(640f, 220f), Size(640f, 640f))

    // Bead
    val beadSpec = BeadRoadSpec(
        centerX = beadRect.left + beadRect.width / 2f, // 490
        topY = beadRect.top,                           // 20
        cellSize = 65f,
        colCount = 14,
        rows = 6,
        overflowShift = OverflowShift.COLUMN
    )

    // Derived pair (bigEye + cockroach) — считаем центры от общего левого края группы
    val derivedCell = 25f
    val bigEyeCols = 38
    val cockroachCols = 36

    val derivedGroupLeft = bigEyeRect.left // общий левый край пары (как в SVG)
    val bigEyeGridW = bigEyeCols * derivedCell          // 950
    val cockroachGridW = cockroachCols * derivedCell    // 900

    val bigEyeCenterX = derivedGroupLeft + bigEyeGridW / 2f
    val cockroachCenterX = derivedGroupLeft + bigEyeGridW + cockroachGridW / 2f

    return ScreenLayoutSpec(
        layout = UiLayout.CLASSIC,
        roads = RoadsSpec(
            bigRoad = BigRoadSpec(
                centerX = bigRoadRect.left + bigRoadRect.width / 2f, // 960
                topY = bigRoadRect.top,                              // 430
                cellSize = 50f,
                colCount = 37
            ),
            beadRoad = beadSpec,
            bigEyeBoy = DerivedRoadSpec(
                centerX = bigEyeCenterX,
                topY = bigEyeRect.top, // 900
                cellSize = derivedCell,
                colCount = bigEyeCols
            ),
            smallRoad = DerivedRoadSpec(
                centerX = smallRoadRect.left + smallRoadRect.width / 2f, // 960
                topY = smallRoadRect.top,                                 // 740
                cellSize = 25f,
                colCount = 74
            ),
            cockroach = DerivedRoadSpec(
                centerX = cockroachCenterX,
                topY = cockroachRect.top, // 900
                cellSize = derivedCell,
                colCount = cockroachCols
            )
        ),
        fly = FlySpec(
            bigOrigin = bigItemRect.topLeft,
            bigSize = bigItemRect.size,
            beadTarget = BeadTargetSpec(
                centerX = beadSpec.centerX,
                topY = beadSpec.topY,
                cellSize = beadSpec.cellSize,
                colCount = beadSpec.colCount,
                rows = beadSpec.rows,
                overflowShift = beadSpec.overflowShift
            ),
            bigCircleDiameter = 612f,
            bigCircleStrokeWidth = 22f,
            appearFromBelowPx = 420f
        ),
        slots = SlotsSpec(
            result = Rect(Offset(975f, 20f), Size(380f, 190f)),
            pair = Rect(Offset(975f, 210f), Size(380f, 190f)),
            logo = Rect(Offset(1355f, 20f), Size(150f, 100f)),
            prediction = Rect(Offset(1355f, 120f), Size(150f, 290f)),
            minMax = Rect(Offset(1505f, 120f), Size(380f, 260f)),
            tableShoeHand = Rect(Offset(1505f, 20f), Size(380f, 100f)),
            differential = Rect(Offset(1505f, 380f), Size(380f, 30f)),
            disclaimer = Rect(Offset(35f, 1050f), Size(1850f, 30f)),
        ),
        styles = StylesSpec(
            minMaxColumns = 1
        ),
        predictionDerivedTopYsAbs = listOf(240f, 390f, 540f)
    )
}

private fun retroSpec(): ScreenLayoutSpec {
    // ----- TOP: TSH + MINMAX (swapped, уменьшены) -----
    val topY = 12f
    val topH = 105f          // ~107.333
    val tshW = 500f
    val minMaxW = 800f

    val contentLeft = 35f
    val contentWidth = 1850f

//    val minMaxLeft = contentLeft + contentWidth - minMaxW
    val minMaxRight = 1910f
    val minMaxLeft = minMaxRight - minMaxW
    val minMaxRect = Rect(Offset(minMaxLeft, topY), Size(minMaxW, topH + 30f))

    val tableShoeHandRect = Rect(Offset(40f, topY + 20f), Size(tshW, topH))

    // Content starts below top blocks
    val contentTop = minMaxRect.bottom + 10f

    // ----- Bottom disclaimer: classic thin full width -----
    val disclaimerTop = 1030f
    val disclaimerRect = Rect(Offset(contentLeft, disclaimerTop), Size(910f, 30f))

    // ----- Roads sizes -----
    val bigRoadH = 300f
    val derivedH = 150f
    val beadRowH = 390f

    // Вертикаль:
    // BigRoad -> (вплотную) Derived -> BeadRow -> Disclaimer
    // Считаем beadTop так, чтобы disclaimer НЕ налезал.
    val bigRoadTop = contentTop // поднимаем максимально (раз ты хочешь освободить низ)

    val bigRoadRect = Rect(Offset(contentLeft, bigRoadTop), Size(contentWidth, bigRoadH))

    val derivedTop = bigRoadRect.bottom - 1f // все DERIVED на 1px выше

    // Сколько места осталось до disclaimer под beadRow (с небольшим зазором)
    val bottomSafeGap = 20f
    val beadTop = (disclaimerTop - bottomSafeGap - beadRowH).coerceAtLeast(derivedTop + derivedH + 20f)

    // Bottom row blocks
    val blockW = 910f
    val midGap = 30f
    val infoBlockRect = Rect(Offset(contentLeft, beadTop - 20f), Size(blockW, beadRowH))
    val beadRect = Rect(Offset(contentLeft + blockW + midGap, beadTop), Size(blockW, beadRowH))

    val beadSpec = BeadRoadSpec(
        centerX = beadRect.left + beadRect.width / 2f,
        topY = beadRect.top,
        cellSize = 65f,
        colCount = 14,
        rows = 6,
        overflowShift = OverflowShift.COLUMN
    )

    // Differential: thin row under MINMAX
    val differentialRect = Rect(
        Offset(beadRect.left, disclaimerTop),
        Size(beadRect.width, 30f)
    )


    // ----- Derived row geometry (теперь асимметрично по просьбе) -----
    val derivedCell = 25f

    val bigEyeCols = 24
    val smallCols = 26          // ✅ +2
    val cockroachCols = 24      // ✅ не трогаем

    val bigEyeW = bigEyeCols * derivedCell      // 600
    val smallW = smallCols * derivedCell        // 650
    val cockroachW = cockroachCols * derivedCell// 600

    // Базовые позиции как раньше (выровненные по BigRoad):
    val baseBigEyeLeft = contentLeft + 25f
    val baseSmallLeft = contentLeft + 600f + 25f          // раньше: 600 + gap25
    val cockroachLeft = contentLeft + (600f + 25f) * 2f   // ✅ cockroach НЕ трогаем

    // BIGEYE: было +25 вправо, теперь -25 влево относительно текущего положения => просто -derivedCell
    val bigEyeLeft = baseBigEyeLeft // (или если у тебя осталось +derivedCell — убери)
    val bigEyeRect = Rect(
        Offset(bigEyeLeft - derivedCell, derivedTop), // BIGEYE на 1 столбец влево
        Size(bigEyeW, derivedH)
    )

    val smallRoadRect = Rect(
        Offset(baseSmallLeft - derivedCell, derivedTop), // SMALL на 1 столбец влево
        Size(smallW, derivedH)
    )

    // COCKROACH не трогаем
    val cockroachRect = Rect(
        Offset(cockroachLeft, derivedTop),
        Size(cockroachW, derivedH)
    )

    // Fly — оставляю как было
    val bigItemRect = Rect(Offset(640f, 220f), Size(640f, 640f))

    // Info block: Logo над Prediction, ниже строка Result/Prediction/Pair
    val logoRect = Rect(Offset(infoBlockRect.left, infoBlockRect.top + 10f), Size(900f, 100f))
    val rowTop = infoBlockRect.top + 110f
    val resultRect = Rect(Offset(infoBlockRect.left, rowTop), Size(375f, 190f))
    val predictionRect = Rect(Offset(infoBlockRect.left + 375f, rowTop), Size(150f, 290f))
    val pairRect = Rect(Offset(infoBlockRect.left + 375f + 150f, rowTop), Size(375f, 190f))

    return ScreenLayoutSpec(
        layout = UiLayout.RETRO,
        roads = RoadsSpec(
            bigRoad = BigRoadSpec(
                centerX = bigRoadRect.left + bigRoadRect.width / 2f,
                topY = bigRoadRect.top,
                cellSize = 50f,
                colCount = 37
            ),
            beadRoad = beadSpec,
            bigEyeBoy = DerivedRoadSpec(
                centerX = bigEyeRect.left + bigEyeRect.width / 2f,
                topY = bigEyeRect.top,
                cellSize = derivedCell,
                colCount = bigEyeCols
            ),
            smallRoad = DerivedRoadSpec(
                centerX = smallRoadRect.left + smallRoadRect.width / 2f,
                topY = smallRoadRect.top,
                cellSize = derivedCell,
                colCount = smallCols
            ),
            cockroach = DerivedRoadSpec(
                centerX = cockroachRect.left + cockroachRect.width / 2f,
                topY = cockroachRect.top,
                cellSize = derivedCell,
                colCount = cockroachCols
            )
        ),

        fly = FlySpec(
            bigOrigin = bigItemRect.topLeft,
            bigSize = bigItemRect.size,
            beadTarget = BeadTargetSpec(
                centerX = beadSpec.centerX,
                topY = beadSpec.topY,
                cellSize = beadSpec.cellSize,
                colCount = beadSpec.colCount,
                rows = beadSpec.rows,
                overflowShift = beadSpec.overflowShift,
                itemScale = 0.86f
            ),
            bigCircleDiameter = 612f,
            bigCircleStrokeWidth = 22f,
            appearFromBelowPx = 420f
        ),

        slots = SlotsSpec(
            tableShoeHand = tableShoeHandRect,
            minMax = minMaxRect,
            differential = differentialRect,

            logo = logoRect,
            result = resultRect,
            prediction = predictionRect,
            pair = pairRect,

            disclaimer = disclaimerRect
        ),

        styles = StylesSpec(minMaxColumns = 1),

        predictionDerivedTopYsAbs = listOf(
            predictionRect.top + 120f,
            predictionRect.top + 270f,
            predictionRect.top + 420f
        )
    )
}