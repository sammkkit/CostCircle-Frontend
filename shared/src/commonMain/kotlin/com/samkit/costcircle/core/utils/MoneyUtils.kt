package com.samkit.costcircle.core.utils

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow

object MoneyUtils {

    fun round(amount: Double): Double =
        kotlin.math.round(amount * 100) / 100

    fun isZero(amount: Double): Boolean =
        abs(amount) < 0.01
}

/** Multiplatform replacement for String.format("%.Nf", x) (rounds half-up like java.util.Formatter). */
fun Double.toFixed(decimals: Int): String {
    val factor = 10.0.pow(decimals).toLong()
    val scaled = floor(abs(this) * factor + 0.5).toLong()
    val sign = if (this < 0 && scaled != 0L) "-" else ""
    val whole = scaled / factor
    if (decimals == 0) return "$sign$whole"
    return "$sign$whole.${(scaled % factor).toString().padStart(decimals, '0')}"
}

fun Float.toFixed(decimals: Int): String = toDouble().toFixed(decimals)
