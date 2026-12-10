package com.mdwc.attendancetracker.helpers

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.mdwc.attendancetracker.R
import com.mdwc.attendancetracker.models.SubjectWithStats
import kotlin.math.roundToInt

enum class OverallStatus { NO_DATA, ALL_ON_TRACK, SOME_BELOW }

data class OverallUiState(
    val subjectCount: Int,        // all subjects, including ones with no records
    val subjectsWithData: Int,    // subjects with total > 0
    val onTrackCount: Int,
    val belowCount: Int,
    val attended: Int,            // pooled
    val total: Int,               // pooled
    val percent: Float?,          // null when total == 0
    val status: OverallStatus
)

fun summarizeOverall(subjects: List<SubjectWithStats>): OverallUiState {

    val attended = subjects.sumOf { it.attended }
    val total = subjects.sumOf { it.total }

    val withData = subjects.filter { it.total > 0 }

    val statuses = withData.map { summarize(it.attended, it.total, it.target).status }
    val onTrack = statuses.count { it == SummaryStatus.ON_TRACK }
    val below = statuses.count { it == SummaryStatus.BELOW_TARGET }

    val status = when {
        withData.isEmpty() -> OverallStatus.NO_DATA
        below > 0 -> OverallStatus.SOME_BELOW
        else -> OverallStatus.ALL_ON_TRACK
    }

    val averagePercent = if (withData.isEmpty()) null
    else withData
        .map { (it.attended * 100f / it.total).roundToInt() }
        .average()
        .toFloat()

    return OverallUiState(
        subjectCount = subjects.size,
        subjectsWithData = withData.size,
        onTrackCount = onTrack,
        belowCount = below,
        attended = attended,
        total = total,
        percent = averagePercent,
        status = status
    )
}

@ColorRes
fun OverallStatus.colorRes(): Int = when (this) {
    OverallStatus.NO_DATA      -> R.color.status_neutral
    OverallStatus.ALL_ON_TRACK -> R.color.status_on_track
    OverallStatus.SOME_BELOW   -> R.color.status_below
}

@DrawableRes
fun OverallStatus.iconRes(): Int? = when (this) {
    OverallStatus.ALL_ON_TRACK -> R.drawable.on_track
    OverallStatus.SOME_BELOW -> R.drawable.warning
    OverallStatus.NO_DATA -> null
}