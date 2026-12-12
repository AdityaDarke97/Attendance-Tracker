package com.mdwc.attendancetracker.activities

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.children
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.MonthDayBinder
import com.mdwc.attendancetracker.R
import com.mdwc.attendancetracker.databinding.ActivityCalendarBinding
import com.mdwc.attendancetracker.databinding.AttendanceInputLayoutBinding
import com.mdwc.attendancetracker.databinding.ItemWhatifRowBinding
import com.mdwc.attendancetracker.databinding.WhatifSheetBinding
import com.mdwc.attendancetracker.helpers.DayViewContainer
import com.mdwc.attendancetracker.helpers.SummaryStatus
import com.mdwc.attendancetracker.helpers.SummaryUiState
import com.mdwc.attendancetracker.helpers.colorRes
import com.mdwc.attendancetracker.helpers.iconRes
import com.mdwc.attendancetracker.helpers.minToAttend
import com.mdwc.attendancetracker.helpers.percentText
import com.mdwc.attendancetracker.helpers.whatIf
import com.mdwc.attendancetracker.models.Attendance
import com.mdwc.attendancetracker.models.CalendarViewModel
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

class CalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalendarBinding
    private var records: Map<Long, Attendance> = emptyMap()
    private var currentMonth: YearMonth = YearMonth.now()
    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //incoming data from LandingActivity
        val subjectId = intent.getLongExtra("subjectId", -1L)
        val subjectName = intent.getStringExtra("subjectName")

        //check invalid id
        if (subjectId == -1L) { finish(); return }

        //call main functions
        setupHeader(subjectName)
        observeRecords()
        observeSummary()
        setupCalendar()

    }

    private fun setupCalendar() {
        //calendar view logic
        binding.summaryWhatif.setOnClickListener { showWhatIfSheet() }
        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {

            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                val text = container.binding.tvDayNumber
                text.text = data.date.dayOfMonth.toString()

                val isToday = data.date == LocalDate.now()

                container.binding.dayRoot.foreground = if (isToday) {
                    ContextCompat.getDrawable(this@CalendarActivity, R.drawable.bg_today)
                } else {
                    null
                }

                if (data.position != DayPosition.MonthDate) {
                    container.binding.tvDayNumber.visibility = View.INVISIBLE
                    container.binding.tvLectureCount.visibility = View.GONE
                    container.binding.dayRoot.setBackgroundResource(R.drawable.day_border_none)
                    container.binding.dayRoot.foreground = null
                    container.binding.dayRoot.setOnClickListener(null)
                    return
                }

                text.visibility = View.VISIBLE


                //bottomsheetdialog
                container.binding.dayRoot.setOnClickListener {
                    showAttendanceSheet(data.date)
                }

                bindAttendanceState(container, data.date)
            }
        }

        val firstDayOfWeek = firstDayOfWeekFromLocale()

        setupWeekdayRow(firstDayOfWeek)

        setupMonthNavigation()

        binding.calendarView.setup(
            currentMonth.minusMonths(100), currentMonth.plusMonths(100), firstDayOfWeek
        )
        binding.calendarView.scrollToMonth(currentMonth)

    }

    private fun setupHeader(name: String?) {
        //top text view
        binding.subjectTv.text = name
        binding.back.setOnClickListener {
            finish()
        }
    }

    // TODO: block double-open
    private fun showAttendanceSheet(date: LocalDate) {
        val dialog = BottomSheetDialog(this@CalendarActivity)
        val sheetBinding = AttendanceInputLayoutBinding.inflate(layoutInflater)

        val formatter = DateTimeFormatter.ofPattern("d MMMM, yyyy", Locale.getDefault())

        val attendanceRecord = records[date.toEpochDay()]
        var count = attendanceRecord?.lectureCount ?: 1

        sheetBinding.lecCount.text = count.toString()

        sheetBinding.toggleButtonGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                sheetBinding.lecturesLabel.text = getString(
                    if (checkedId == R.id.present_btn) R.string.lectures else R.string.lectures_missed
                )
            }
        }

        sheetBinding.toggleButtonGroup.check(
            when (attendanceRecord?.isPresent) {
                false -> R.id.absent_btn
                else -> R.id.present_btn
            }
        )

        if (attendanceRecord == null) {
            sheetBinding.clearButton.visibility = View.GONE
        }
        fun updateCountUi() {
            sheetBinding.lecCount.text = count.toString()

            val canDecrement = count > 1
            val canIncrement = count < 10

            sheetBinding.decrementLecCount.isEnabled = canDecrement
            sheetBinding.decrementLecCount.alpha = if (canDecrement) 1f else 0.35f

            sheetBinding.incrementLecCount.isEnabled = canIncrement
            sheetBinding.incrementLecCount.alpha = if (canIncrement) 1f else 0.35f
        }

        sheetBinding.incrementLecCount.setOnClickListener {
            if (count < 10) {
                count++
                updateCountUi()
            }
        }

        sheetBinding.decrementLecCount.setOnClickListener {
            if (count > 1) {
                count--
                updateCountUi()
            }
        }
        updateCountUi()

        sheetBinding.selectedDate.text = date.format(formatter)

        sheetBinding.saveButton.setOnClickListener {
            viewModel.saveAttendance(
                date,
                sheetBinding.toggleButtonGroup.checkedButtonId == R.id.present_btn,
                count
            )
            dialog.dismiss()
        }
        sheetBinding.clearButton.setOnClickListener {
            viewModel.clearAttendance(date)
            dialog.dismiss()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()


    }

    private fun bindAttendanceState(container: DayViewContainer, date: LocalDate) {
        val record = records[date.toEpochDay()]
        if (record == null) {
            container.binding.tvLectureCount.visibility = View.GONE
        } else {
            container.binding.tvLectureCount.visibility = View.VISIBLE
            container.binding.tvLectureCount.text = record.lectureCount.toString()
        }
        container.binding.dayRoot.setBackgroundResource(
            when {
                record == null -> {
                    R.drawable.day_border_none
                }

                record.isPresent -> {
                    R.drawable.bg_present
                }

                else -> {
                    R.drawable.bg_absent
                }
            }
        )

        container.binding.tvLectureCount.setBackgroundResource(
            when {
                record == null -> {
                    R.drawable.day_border_none
                }

                record.isPresent -> {
                    R.drawable.bg_attendance_badge
                }

                else -> {
                    R.drawable.bg_attendance_badge_absent
                }
            }
        )
    }

    private fun setupWeekdayRow(firstDayOfWeek: DayOfWeek) {
        binding.weekdaysRow.children.forEachIndexed { i, view ->
            (view as TextView).text =
                daysOfWeek(firstDayOfWeek)[i].getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }
    }

    private fun observeRecords() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recordsByDate.collect { newMap ->
                    records = newMap
                    binding.calendarView.notifyCalendarChanged()
                }
            }
        }
    }

    private fun setupMonthNavigation(){

        // next/prev month onclick listeners
        binding.btnPrevMonth.setOnClickListener {
            binding.calendarView.smoothScrollToMonth(currentMonth.minusMonths(1))
        }
        binding.btnNextMonth.setOnClickListener {
            binding.calendarView.smoothScrollToMonth(currentMonth.plusMonths(1))
        }

        binding.calendarView.monthScrollListener = { month ->
            currentMonth = month.yearMonth
            binding.monthTv.text = month.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        }
    }

    private fun observeSummary() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.summary.collect { renderSummary(it) }
            }
        }
    }

    private fun renderSummary(state: SummaryUiState?) {
        if (state == null) {
            binding.summaryCard.visibility = View.GONE
            return
        }
        binding.summaryCard.visibility = View.VISIBLE

        val (_, chipText) = when (state.status) {
            SummaryStatus.NO_DATA      -> R.color.status_neutral to "No data"
            SummaryStatus.ON_TRACK     -> R.color.status_on_track to "On track"
            SummaryStatus.BELOW_TARGET -> R.color.status_below to "Below target"
        }

        val color = ContextCompat.getColor(this, state.status.colorRes())
        val chipIcon = state.status.iconRes()?.let { resId -> ContextCompat.getDrawable(this, resId) }
        binding.summaryRing.progressBarColor = color
        binding.summaryRing.progress = state.percent ?: 0f
        binding.summaryPercent.text = state.percentText()

        binding.summaryStatus.text = chipText
        binding.summaryStatus.backgroundTintList = ColorStateList.valueOf(color)
        binding.summaryStatus.setCompoundDrawablesWithIntrinsicBounds(chipIcon,null,null,null)

        binding.summaryStats.text =
            "Attended ${state.attended}/${state.total} · Target ${state.target}%"

        val message: String? = when {
            state.status == SummaryStatus.NO_DATA -> null
            state.canSkip != null && state.canSkip > 0 ->
                "You can skip ${state.canSkip} more ${lectures(state.canSkip)}"
            state.canSkip != null ->
                "Right on target. Don't miss the next lecture"
            state.targetUnreachable ->
                "Target can't be reached any more"
            state.mustAttend != null ->
                "Attend the next ${state.mustAttend} ${lectures(state.mustAttend)} to reach ${state.target}%"
            else -> null
        }
        binding.summaryMessage.text = message
        binding.summaryMessage.visibility = if (message == null) View.GONE else View.VISIBLE
    }

    private fun lectures(n: Int) = if (n == 1) "lecture" else "lectures"
    private fun showWhatIfSheet() {
        val state = viewModel.summary.value ?: return
        val dialog = BottomSheetDialog(this)
        val sheet = WhatifSheetBinding.inflate(layoutInflater)
        var next = 5 // default, range 1..30

        fun render() {
            sheet.whatifCount.text = next.toString()
            sheet.whatifDecrement.isEnabled = next > 1
            sheet.whatifDecrement.alpha = if (next > 1) 1f else 0.35f
            sheet.whatifIncrement.isEnabled = next < 30
            sheet.whatifIncrement.alpha = if (next < 30) 1f else 0.35f

            sheet.whatifRows.removeAllViews()

            val rows = whatIf(state.attended, state.total, state.target, next)
            for (row in rows) {
                val rowBinding = ItemWhatifRowBinding.inflate(layoutInflater, sheet.whatifRows, false)

                val baseLabel = when {
                    next == 1 && row.attendCount == 1 -> "Attend next lecture"
                    next == 1 && row.attendCount == 0 -> "Miss next lecture"
                    row.missCount == 0                -> "Attend all $next"
                    row.attendCount == 0              -> "Miss all $next"
                    else                              -> "Attend ${row.attendCount}, miss ${row.missCount}"
                }
                rowBinding.rowLabel.text = baseLabel
                rowBinding.rowPercent.text = "${row.percent.roundToInt()}%"

                val color = ContextCompat.getColor(
                    this,
                    if (row.meetsTarget) R.color.status_on_track else R.color.status_below
                )

                rowBinding.root.backgroundTintList =
                    ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 51)) // ~20% opacity

                rowBinding.rowPercent.setTextColor(color)

                rowBinding.rowPercent.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    if (row.meetsTarget) R.drawable.on_track else R.drawable.warning, 0, 0, 0
                )
                sheet.whatifRows.addView(rowBinding.root)
            }

            val min = minToAttend(state.attended, state.total, state.target, next)
            val verb = if (state.status == SummaryStatus.ON_TRACK) "stay at" else "reach"

            sheet.whatifSummary.text = when (min) {
                null -> "Target of ${state.target}% can't be reached in the next $next ${lectures(next)}."
                0    -> if (next == 1) {
                    "You can skip the next lecture and still stay at or above ${state.target}%."
                } else {
                    "You can skip all $next lectures and still stay at or above ${state.target}%."
                }
                next -> if (next == 1) {
                    "To $verb ${state.target}%, attend the next lecture."
                } else {
                    "To $verb ${state.target}%, attend all $next lectures."
                }
                else -> "To $verb ${state.target}%, attend at least $min of the next $next ${lectures(next)}."
            }
        }

        sheet.whatifIncrement.setOnClickListener { if (next < 30) { next++; render() } }
        sheet.whatifDecrement.setOnClickListener { if (next > 1)  { next--; render() } }

        render()
        dialog.setContentView(sheet.root)
        dialog.show()
    }
}