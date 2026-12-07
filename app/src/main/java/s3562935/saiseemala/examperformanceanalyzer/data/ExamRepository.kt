package s3562935.saiseemala.examperformanceanalyzer.data


import kotlinx.coroutines.flow.Flow
import s3562935.saiseemala.examperformanceanalyzer.ExamDraft

class ExamRepository(private val examDao: ExamDao) {
    fun observeExams(): Flow<List<ExamWithSubjects>> = examDao.observeExams()

    suspend fun addExam(draft: ExamDraft) {
        val exam = ExamEntity(
            name = draft.name,
            date = draft.date,
            totalMarks = draft.totalMarks,
            maximumMarks = draft.maximumMarks,
            percentage = draft.percentage,
            grade = draft.grade,
        )
        val subjects = draft.subjects.map { subject ->
            SubjectMarkEntity(
                examId = 0,
                name = subject.name,
                marksObtained = subject.marksObtained,
                maximumMarks = subject.maximumMarks,
            )
        }
        examDao.insertExamWithSubjects(exam, subjects)
    }
}
