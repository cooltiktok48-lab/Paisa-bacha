package com.example.util

object InrFormatter {
    fun format(amount: Long): String {
        if (amount < 0L) return "-${format(-amount)}"
        val str = amount.toString()
        if (str.length <= 3) return "₹$str"

        val lastThree = str.substring(str.length - 3)
        val remaining = str.substring(0, str.length - 3)
        val grouped = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            grouped.append(remaining[i])
            count++
            if (count % 2 == 0 && i != 0) {
                grouped.append(',')
            }
        }
        return "₹${grouped.reverse()},$lastThree"
    }

    fun format(amount: Int): String = format(amount.toLong())
}
