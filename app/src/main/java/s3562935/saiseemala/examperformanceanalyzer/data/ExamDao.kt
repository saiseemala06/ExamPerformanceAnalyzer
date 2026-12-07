package s3562935.saiseemala.examperformanceanalyzer.data


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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
    protected abstract suspend fun insertSubjectMarks(subjects: List<SubjectMarkEntity>)

    @Transaction
    open suspend fun insertExamWithSubjects(
        exam: ExamEntity,
        subjects: List<SubjectMarkEntity>,
    ): Long {
        val examId = insertExam(exam)
        insertSubjectMarks(subjects.map { it.copy(examId = examId) })
        return examId
    }

    @Query("DELETE FROM exams WHERE id = :examId")
    abstract suspend fun deleteExam(examId: Long)
}
