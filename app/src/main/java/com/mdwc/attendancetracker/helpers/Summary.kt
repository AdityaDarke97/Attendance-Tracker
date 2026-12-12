    package com.mdwc.attendancetracker.helpers

    import androidx.annotation.ColorRes
    import androidx.annotation.DrawableRes
    import com.mdwc.attendancetracker.R
    import kotlin.math.roundToInt

    enum class SummaryStatus { NO_DATA, ON_TRACK, BELOW_TARGET }

    data class SummaryUiState(
        val status: SummaryStatus,
        val percent: Float?,
        val attended: Int,
        val total: Int,
        val target: Int,
        val canSkip: Int? = null,
        val mustAttend: Int? = null,
        val targetUnreachable: Boolean = false
    )
    fun summarize(attended: Int, total: Int, target: Int): SummaryUiState {
        val t = target.coerceIn(1, 100)

        if (total == 0) {
            return SummaryUiState(
                status = SummaryStatus.NO_DATA,
                percent = null,
                attended = attended,
                total = total,
                target = t
            )
        }

        val percent = attended * 100f / total

        val need = (2 * t - 1) * total
        val have = 200 * attended

        if (have >= need) {
            val canSkip = (have - need) / (2 * t - 1)

            return SummaryUiState(
                status = SummaryStatus.ON_TRACK,
                percent = percent,
                attended = attended,
                total = total,
                target = t,
                canSkip = canSkip
            )
        }



        val gap = 201 - 2 * t          // never 0 for t in 1..100
        val mustAttend = (need - have + gap - 1) / gap
        return SummaryUiState(
            status = SummaryStatus.BELOW_TARGET,
            percent = percent,
            attended = attended,
            total = total,
            target = t,
            mustAttend = mustAttend
        )
    }

    fun meetsTarget(attended: Int, total: Int, t: Int) = 200 * attended >= (2 * t - 1) * total

    @ColorRes
    fun SummaryStatus.colorRes(): Int = when (this) {
        SummaryStatus.NO_DATA      -> R.color.status_neutral
        SummaryStatus.ON_TRACK     -> R.color.status_on_track
        SummaryStatus.BELOW_TARGET -> R.color.status_below
    }

    @DrawableRes
    fun SummaryStatus.iconRes(): Int? = when (this) {
        SummaryStatus.ON_TRACK -> R.drawable.on_track
        SummaryStatus.BELOW_TARGET -> R.drawable.warning
        SummaryStatus.NO_DATA -> null
    }

    fun SummaryUiState.percentText(): String = percent?.let { "${it.roundToInt()}%" } ?: "--"