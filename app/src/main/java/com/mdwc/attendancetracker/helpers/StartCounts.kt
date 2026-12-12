package com.mdwc.attendancetracker.helpers

private const val MAX_COUNT = 9999

enum class StartField { ATTENDED, TOTAL }

sealed interface StartCountResult {
    data class Valid(val attended: Int, val total: Int) : StartCountResult
    data class Invalid(val field: StartField, val message: String) : StartCountResult
}

fun parseStartCounts(attended: String, total: String): StartCountResult {
    val a = attended.trim()
    val t = total.trim()

    if (a.isEmpty() && t.isEmpty()) return StartCountResult.Valid(0, 0)
    if (a.isEmpty()) return StartCountResult.Invalid(StartField.ATTENDED, "Fill both or neither")
    if (t.isEmpty()) return StartCountResult.Invalid(StartField.TOTAL, "Fill both or neither")

    val attendedCount = a.toIntOrNull()?.takeIf { it in 0..MAX_COUNT }
        ?: return StartCountResult.Invalid(StartField.ATTENDED, "Enter 0 to $MAX_COUNT")
    val totalCount = t.toIntOrNull()?.takeIf { it in 0..MAX_COUNT }
        ?: return StartCountResult.Invalid(StartField.TOTAL, "Enter 0 to $MAX_COUNT")

    if (attendedCount > totalCount) {
        return StartCountResult.Invalid(StartField.ATTENDED, "Can't exceed total")
    }
    return StartCountResult.Valid(attendedCount, totalCount)
}