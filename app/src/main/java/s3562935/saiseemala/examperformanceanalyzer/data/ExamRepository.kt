package s3562935.saiseemala.examperformanceanalyzer.data

import s3562935.saiseemala.examperformanceanalyzer.GoalDraft
import kotlinx.coroutines.flow.Flow
import s3562935.saiseemala.examperformanceanalyzer.ExamDraft

class ExamRepository(private val examDao: ExamDao) {

    fun observeExams(): Flow<List<ExamWithSubjects>> =
        examDao.observeExams()

    fun observeGoal(): Flow<StudyGoalEntity?> =
        examDao.observeGoal()

    suspend fun saveGoal(draft: GoalDraft) {
        examDao.saveGoal(
            StudyGoalEntity(
                targetPercentage = draft.targetPercentage,
                targetDate = draft.targetDate,
            )
        )
    }

    suspend fun saveExam(draft: ExamDraft) {
        val exam = ExamEntity(
            id = draft.id ?: 0,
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

        if (draft.id == null) {
            examDao.insertExamWithSubjects(exam, subjects)
        } else {
            examDao.updateExamWithSubjects(exam, subjects)
        }
    }

    suspend fun deleteExam(examId: Long) {
        examDao.deleteExam(examId)
    }
}