package com.Navbuso2.Guzsol.core.util

fun formatGrouped(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    var taken = 0
    for (index in digits.lastIndex downTo 0) {
        builder.append(digits[index])
        taken++
        if (taken % 3 == 0 && index > 0) builder.append(',')
    }
    return builder.reverse().toString()
}

fun formatChain(multiplier: Float): String {
    val whole = multiplier.toInt()
    return if (multiplier - whole < 0.01f) whole.toString() else multiplier.toString()
}
