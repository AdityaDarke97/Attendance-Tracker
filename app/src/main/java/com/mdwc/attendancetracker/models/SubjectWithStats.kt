    package com.mdwc.attendancetracker.models

    import androidx.room3.Dao
    import androidx.room3.Delete
    import androidx.room3.Insert
    import androidx.room3.OnConflictStrategy
    import androidx.room3.Query
    import kotlinx.coroutines.flow.Flow

    data class SubjectWithStats(
        val id: Long,
        val name: String,
        val attended: Int,
        val total: Int,
        val target: Int,
        val colorIndex: Int = 0,
        val startAttended: Int = 0,
        val startTotal: Int = 0

    )

    @Dao
    interface AttendanceDao {

        @Insert
        suspend fun insertSubject(subject: SubjectAttendance): Long

        @Query("DELETE FROM subjects WHERE id = :id")
        suspend fun deleteSubjectById(id: Long)

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun upsertAttendance(record: Attendance)

        @Query("SELECT * FROM attendance WHERE subjectId = :subjectId")
        fun getRecordsForSubject(subjectId: Long): Flow<List<Attendance>>

        @Query("DELETE FROM attendance WHERE subjectId = :subjectId AND date = :date")
        suspend fun deleteAttendance(subjectId: Long, date: Long)

        @Query(
            """
                SELECT s.id AS id,
                       s.name AS name,
                       s.target AS target,
                       s.colorIndex AS colorIndex,
                       s.startAttended AS startAttended,
                       s.startTotal AS startTotal,
                       s.startAttended + COALESCE(SUM(CASE WHEN a.isPresent = 1 THEN a.lectureCount END), 0) AS attended,
                       s.startTotal + COALESCE(SUM(a.lectureCount), 0) AS total
                FROM subjects s
                LEFT JOIN attendance a ON a.subjectId = s.id
                GROUP BY s.id
            """
        )
        fun getSubjectsWithStats(): Flow<List<SubjectWithStats>>

        @Query(
            """
        SELECT s.id AS id,
               s.name AS name,
               s.target AS target,
               s.colorIndex AS colorIndex,
               s.startAttended AS startAttended,
               s.startTotal AS startTotal,
               s.startAttended + COALESCE(SUM(CASE WHEN a.isPresent = 1 THEN a.lectureCount END), 0) AS attended,
               s.startTotal + COALESCE(SUM(a.lectureCount), 0) AS total
        FROM subjects s
        LEFT JOIN attendance a ON a.subjectId = s.id
        WHERE s.id = :subjectId
        GROUP BY s.id
    """
        )
        fun getSubjectStats(subjectId: Long): Flow<SubjectWithStats?>

        @Query("""
            UPDATE subjects SET name = :name, target = :target,
                startAttended = :startAttended, startTotal = :startTotal,
                colorIndex = :colorIndex
                WHERE id = :id
                """)
        suspend fun updateSubject(id: Long, name: String, target: Int,
                                  startAttended: Int, startTotal: Int, colorIndex: Int)

    }