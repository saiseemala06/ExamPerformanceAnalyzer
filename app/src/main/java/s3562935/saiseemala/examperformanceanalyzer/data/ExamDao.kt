package s3562935.saiseemala.examperformanceanalyzer.data



import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ExamDao {

    @Transaction
    @Query("SELECT * FROM exams ORDER BY id DESC")
    abstract fun observeExams(): Flow<List<ExamWithSubjects>>

    @Transaction
    @Query("SELECT * FROM exams WHERE id = :examId")
    abstract suspend fun getExam(examId: Long): ExamWithSubjects?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertExam(exam: ExamEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertSubjectMarks(
        subjects: List<SubjectMarkEntity>
    )

    @Update
    protected abstract suspend fun updateExam(exam: ExamEntity)

    @Query("DELETE FROM subject_marks WHERE examId = :examId")
    protected abstract suspend fun deleteSubjectMarks(examId: Long)

    @Transaction
    open suspend fun insertExamWithSubjects(
        exam: ExamEntity,
        subjects: List<SubjectMarkEntity>,
    ): Long {
        val examId = insertExam(exam)
        insertSubjectMarks(subjects.map { it.copy(examId = examId) })
        return examId
    }

    @Transaction
    open suspend fun updateExamWithSubjects(
        exam: ExamEntity,
        subjects: List<SubjectMarkEntity>,
    ) {
        updateExam(exam)
        deleteSubjectMarks(exam.id)
        insertSubjectMarks(subjects.map { it.copy(examId = exam.id) })
    }

    @Query("DELETE FROM exams WHERE id = :examId")
    abstract suspend fun deleteExam(examId: Long)

    @Query("SELECT * FROM study_goals WHERE id = 1")
    abstract fun observeGoal(): Flow<StudyGoalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun saveGoal(goal: StudyGoalEntity)
}