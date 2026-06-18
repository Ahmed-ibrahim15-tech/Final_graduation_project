package com.example.openfin.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Egyptian Pound formatter mirroring the design's EGP() helper.
 * Uses U+2212 minus for negatives. `sign` forces a leading +/−.
 */
fun egp(amount: Double, sign: Boolean = false, dec: Boolean = false): String {
    val neg = amount < 0
    val a = abs(amount)
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = if (dec) 2 else 0
        maximumFractionDigits = if (dec) 2 else 0
    }
    val core = "E£" + nf.format(if (dec) a else a.roundToLong())
    return when {
        sign -> (if (neg) "−" else "+") + core
        neg -> "−$core"
        else -> core
    }
}

fun egp(amount: Int, sign: Boolean = false, dec: Boolean = false): String =
    egp(amount.toDouble(), sign, dec)
