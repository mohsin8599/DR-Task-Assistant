package in.dr.taskassistant
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY dueAtMillis ASC") fun observeAll(): Flow<List<TaskEntity>>
    @Insert suspend fun insert(task: TaskEntity): Long
    @Query("UPDATE tasks SET status = 'DONE' WHERE id = :id") suspend fun markDone(id: Long)
    @Query("UPDATE tasks SET dueAtMillis = :newTime WHERE id = :id") suspend fun reschedule(id: Long, newTime: Long)
}
