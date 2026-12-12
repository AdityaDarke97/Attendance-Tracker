package com.mdwc.attendancetracker.helpers

import com.mdwc.attendancetracker.models.Attendance
import com.mdwc.attendancetracker.models.AttendanceDao
import com.mdwc.attendancetracker.models.SubjectAttendance
import com.mdwc.attendancetracker.models.SubjectWithStats
import kotlinx.coroutines.flow.Flow

class SubjectRepository(private val dao: AttendanceDao) {

    // Live list for the home screen. Re-emits when data changes.
    val subjectsWithStats: Flow<List<SubjectWithStats>> = dao.getSubjectsWithStats()

    suspend fun addSubject(name: String, target: Int, startAttended: Int, startTotal: Int, colorIndex: Int): Long =
        dao.insertSubject(SubjectAttendance(
            name = name.trim(), target = target,
            startAttended = startAttended, startTotal = startTotal,
            colorIndex = colorIndex))

    suspend fun updateSubject(subjectId: Long, name: String, target: Int, startAttended: Int, startTotal: Int, colorIndex: Int) =
        dao.updateSubject(subjectId, name, target, startAttended, startTotal, colorIndex)
    suspend fun deleteSubject(subjectId: Long) = dao.deleteSubjectById(subjectId)

    fun recordsForSubject(subjectId: Long): Flow<List<Attendance>> =
        dao.getRecordsForSubject(subjectId)

    suspend fun saveAttendance(record: Attendance) = dao.upsertAttendance(record)

    fun subjectStats(subjectId: Long) = dao.getSubjectStats(subjectId)

    suspend fun clearAttendance(subjectId: Long, date: Long) = dao.deleteAttendance(subjectId, date)
}