package com.mdwc.attendancetracker.models

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mdwc.attendancetracker.helpers.OverallUiState
import com.mdwc.attendancetracker.helpers.SubjectRepository
import com.mdwc.attendancetracker.helpers.summarizeOverall
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repository =
        SubjectRepository(AppDatabase.getInstance(app).attendanceDao())

    val subjects: StateFlow<List<SubjectWithStats>> =
        repository.subjectsWithStats
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val overall: StateFlow<OverallUiState?> =
        repository.subjectsWithStats
            .map { summarizeOverall(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun addSubject(name: String, target: Int, startAttended: Int, startTotal: Int, colorIndex:Int) {
        if (name.isBlank()) return        // ignore empty names
        viewModelScope.launch { repository.addSubject(name, target, startAttended, startTotal, colorIndex) }
    }

    fun deleteSubject(subjectId: Long) {
        viewModelScope.launch { repository.deleteSubject(subjectId) }
    }
    fun updateSubject(subjectId: Long, subjectName: String, target: Int, startAttended: Int, startTotal: Int,colorIndex:Int) {
        viewModelScope.launch { repository.updateSubject(subjectId, subjectName, target, startAttended, startTotal, colorIndex) }
    }

}