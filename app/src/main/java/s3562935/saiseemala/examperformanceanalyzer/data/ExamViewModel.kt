package s3562935.saiseemala.examperformanceanalyzer.data


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import s3562935.saiseemala.examperformanceanalyzer.ExamDraft

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExamRepository(ExamDatabase.getInstance(application).examDao())

    val exams: StateFlow<List<ExamWithSubjects>> = repository.observeExams().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun addExam(draft: ExamDraft) {
        viewModelScope.launch { repository.addExam(draft) }
    }
}
