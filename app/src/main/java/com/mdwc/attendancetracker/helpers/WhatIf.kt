package com.mdwc.attendancetracker.helpers

data class WhatIfRow(
    val attendCount: Int,
    val missCount: Int,
    val percent: Float,
    val meetsTarget: Boolean
)

fun whatIf(attended: Int, total: Int, target: Int, next: Int): List<WhatIfRow> {
    val t = target.coerceIn(1, 100)
    val newTotal = total + next

    fun row(k: Int) = WhatIfRow(
        attendCount = k,
        missCount = next - k,
        percent = 100f * (attended + k) / newTotal,
        meetsTarget = 100 * (attended + k) >= t * newTotal
    )

    return listOf(next, next - 1, next / 2, 0)
        .filter { it in 0..next }
        .distinct()
        .sortedDescending()
        .map { row(it) }

}

fun minToAttend(attended: Int, total: Int, target: Int, next: Int): Int? {
    val t = target.coerceIn(1, 100)
    val d= t*(total + next)-100*attended

    return if(d<=0){
        0
    }
    else if((d+99)/100<=next){
        (d+99)/100
    }
    else{
        null
    }
}