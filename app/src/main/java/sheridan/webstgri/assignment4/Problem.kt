package sheridan.webstgri.assignment4

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "problems")
data class Problem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val content: String
)