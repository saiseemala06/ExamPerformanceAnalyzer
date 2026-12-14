package s3562935.saiseemala.examperformanceanalyzer.data

import s3562935.saiseemala.examperformanceanalyzer.ExamDraft



import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import s3562935.saiseemala.examperformanceanalyzer.GoalDraft

class ExamViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        ExamRepository(ExamDatabase.getInstance(application).examDao())

    val exams: StateFlow<List<ExamWithSubjects>> =
        repository.observeExams().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val goal: StateFlow<StudyGoalEntity?> =
        repository.observeGoal().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun saveExam(draft: ExamDraft) {
        viewModelScope.launch {
            repository.saveExam(draft)
        }
    }

    fun deleteExam(examId: Long) {
        viewModelScope.launch {
            repository.deleteExam(examId)
        }
    }

    fun saveGoal(draft: GoalDraft) {
        viewModelScope.launch {
            repository.saveGoal(draft)
        }
    }
}
