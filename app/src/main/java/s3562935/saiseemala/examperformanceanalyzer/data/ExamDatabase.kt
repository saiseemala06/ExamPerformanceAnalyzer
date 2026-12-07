package s3562935.saiseemala.examperformanceanalyzer.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ExamEntity::class, SubjectMarkEntity::class],
    version = 1,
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
                ).build().also { instance = it }
            }
    }
}
