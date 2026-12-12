package com.mdwc.attendancetracker.helpers

data class WhatIfRow(
    val attendCount: Int,
    val missCount: Int,
    val percent: Float,
    val meetsTarget: Boolean,
    val isThreshold: Boolean = false
)

fun whatIf(attended: Int, total: Int, target: Int, next: Int): List<WhatIfRow> {
    if (next <= 0) return emptyList()

    val t = target.coerceIn(1, 100)
    val newTotal = total + next
    val min = minToAttend(attended, total, t, next)

    fun row(k: Int) = WhatIfRow(
        attendCount = k,
        missCount = next - k,
        percent = 100f * (attended + k) / newTotal,
        meetsTarget = meetsTarget(attended + k, newTotal, t),
        isThreshold = (min != null && min > 0 && k == min)
    )

    val candidates = buildList {
        add(next)                   // 1. Best case
        add(0)                      // 2. Worst case
        if (min != null && min in 1..next) {
            add(min)                // 3. Lowest passing (threshold)
            add(min - 1)            // 4. Highest failing (the cliff)
        }
        add(next / 2)               // 5. Midpoint filler
        add(next - 1)               // 6. Near-best filler
    }

    return candidates
        .filter { it in 0..next }
        .distinct()
        .take(4)                    // change to 5 if you prefer showing an extra row
        .sortedDescending()
        .map(::row)
}

fun minToAttend(attended: Int, total: Int, target: Int, next: Int): Int? {
    if (next <= 0) return null
    val t = target.coerceIn(1, 100)

    val d = (2 * t - 1) * (total + next) - 200 * attended
    val k = (d + 199) / 200
    return when {
        d <= 0 -> 0
        k <= next -> k
        else -> null
    }
}