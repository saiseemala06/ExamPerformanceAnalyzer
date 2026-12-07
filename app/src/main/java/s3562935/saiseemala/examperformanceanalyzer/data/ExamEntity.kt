package s3562935.saiseemala.examperformanceanalyzer.data


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.Embedded

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val date: String,
    val totalMarks: Int,
    val maximumMarks: Int,
    val percentage: Double,
    val grade: String,
)

@Entity(
    tableName = "subject_marks",
    foreignKeys = [
        ForeignKey(
            entity = ExamEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("examId")],
)
data class SubjectMarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examId: Long,
    val name: String,
    val marksObtained: Int,
    val maximumMarks: Int,
)

data class ExamWithSubjects(
    @Embedded val exam: ExamEntity,
    @Relation(parentColumn = "id", entityColumn = "examId")
    val subjects: List<SubjectMarkEntity>,
)
