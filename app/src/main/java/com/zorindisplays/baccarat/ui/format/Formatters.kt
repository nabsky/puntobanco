package com.zorindisplays.baccarat.ui.format

import com.zorindisplays.baccarat.model.Currency
import com.zorindisplays.baccarat.model.CurrencyPosition

fun formatMoneyInt(
    value: Int,
    currency: Currency,
    position: CurrencyPosition,
    thousandSeparator: Char = ' '
): String {
    val num = value
        .toString()
        .reversed()
        .chunked(3)
        .joinToString(thousandSeparator.toString())
        .reversed()

    val sym = currency.symbol()

    return when (position) {
        CurrencyPosition.BEFORE -> "$sym$num"
        CurrencyPosition.AFTER -> "$num$sym"
        CurrencyPosition.TITLE -> num
    }
}