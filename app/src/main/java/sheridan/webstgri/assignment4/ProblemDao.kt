package sheridan.webstgri.assignment4

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ProblemDao {
    @Query("SELECT * FROM problems ORDER BY id")
    abstract fun getAllProblems(): Flow<List<Problem>>

    @Insert
    abstract suspend fun insertProblems(
        problems: List<Problem>
    )

    @Query("DELETE FROM problems")
    abstract suspend fun deleteAllProblems()

    @Transaction
    open suspend fun replaceProblems(
        problems: List<Problem>
    ) {
        deleteAllProblems()
        insertProblems(problems)
    }
}