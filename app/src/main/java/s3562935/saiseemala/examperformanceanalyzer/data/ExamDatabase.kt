package s3562935.saiseemala.examperformanceanalyzer.data



import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "study_goals")
data class StudyGoalEntity(
    @PrimaryKey val id: Int = 1,
    val targetPercentage: Int,
    val targetDate: String?,
)

@Database(
    entities = [ExamEntity::class, SubjectMarkEntity::class, StudyGoalEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class ExamDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var instance: ExamDatabase? = null

        fun getInstance(context: Context): ExamDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExamDatabase::class.java,
                    "exam_performance.db",
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `study_goals` " +
                            "(`id` INTEGER NOT NULL, `targetPercentage` INTEGER NOT NULL, `targetDate` TEXT, " +
                            "PRIMARY KEY(`id`))",
                )
            }
        }
    }
}
