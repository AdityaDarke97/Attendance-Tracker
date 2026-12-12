package com.mdwc.attendancetracker.helpers

import com.mdwc.attendancetracker.R

class SubjectColors {
}

private val subjectColors = listOf(
    R.color.subject_blue, R.color.subject_purple, R.color.subject_orange,
    R.color.subject_pink, R.color.subject_cyan, R.color.subject_yellow
)

fun subjectColorRes(index: Int) = subjectColors.getOrElse(index) { subjectColors[0] }