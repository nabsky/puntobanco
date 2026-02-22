package com.zorindisplays.baccarat.ui.i18n

import com.zorindisplays.baccarat.ui.components.roads.BeadResult
import com.zorindisplays.baccarat.ui.components.roads.GameResult

internal fun firstGlyph(text: String, fallback: String): String {
    val t = text.trim()
    return if (t.isNotEmpty()) t.take(1) else fallback
}

fun Strings.bankerGlyph(useChineseSymbols: Boolean): String =
    if (useChineseSymbols) "庄" else firstGlyph(banker, "B")

fun Strings.playerGlyph(useChineseSymbols: Boolean): String =
    if (useChineseSymbols) "闲" else firstGlyph(player, "P")

/** Символ для bead road */
fun Strings.symbolFor(result: BeadResult, useChineseSymbols: Boolean): String =
    when (result) {
        BeadResult.BANKER ->
            if (useChineseSymbols) "庄" else firstGlyph(banker, "B")

        BeadResult.PLAYER ->
            if (useChineseSymbols) "闲" else firstGlyph(player, "P")

        BeadResult.TIE ->
            if (useChineseSymbols) "和" else firstGlyph(tie, "T")
    }

/** Символ для big result */
fun Strings.symbolFor(result: GameResult, useChineseSymbols: Boolean): String =
    when (result) {
        GameResult.BANKER ->
            if (useChineseSymbols) "庄" else firstGlyph(banker, "B")

        GameResult.PLAYER ->
            if (useChineseSymbols) "闲" else firstGlyph(player, "P")

        GameResult.TIE ->
            if (useChineseSymbols) "和" else firstGlyph(tie, "T")
    }