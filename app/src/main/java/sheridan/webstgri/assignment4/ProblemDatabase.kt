package sheridan.webstgri.assignment4

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Problem::class],
    version = 1,
    exportSchema = false
)

abstract class ProblemDatabase : RoomDatabase(){
    abstract fun ProblemDao(): ProblemDao

    companion object{

        @Volatile
        private var INSTANCE: ProblemDatabase? = null

        fun getDatabase(context: Context): ProblemDatabase {

            return INSTANCE ?: synchronized(this) {

                val database = Room.databaseBuilder(
                    context.applicationContext,
                    ProblemDatabase::class.java,
                    "problem_database"
                ).build()

                INSTANCE = database

                database
            }
        }
    }
}