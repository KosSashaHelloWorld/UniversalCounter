package com.unicounter.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UniCounterDao {
    @Query(
        "SELECT projects.*, " +
            "(SELECT COUNT(*) FROM counters WHERE counters.projectId = projects.id) AS counterCount " +
            "FROM projects ORDER BY createdAt DESC",
    )
    fun observeProjects(): Flow<List<ProjectSummary>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProject(projectId: Long): Flow<Project?>

    @Query("SELECT * FROM counters WHERE projectId = :projectId ORDER BY createdAt ASC")
    fun observeCounters(projectId: Long): Flow<List<Counter>>

    @Query("SELECT * FROM counters WHERE id = :counterId")
    fun observeCounter(counterId: Long): Flow<Counter?>

    @Query("SELECT * FROM counters WHERE id = :counterId")
    suspend fun getCounter(counterId: Long): Counter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Update
    suspend fun updateProject(project: Project)

    @Delete
    suspend fun deleteProject(project: Project)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCounter(counter: Counter): Long

    @Update
    suspend fun updateCounter(counter: Counter)

    @Delete
    suspend fun deleteCounter(counter: Counter)
}

@Database(entities = [Project::class, Counter::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class UniCounterDatabase : RoomDatabase() {
    abstract fun dao(): UniCounterDao

    companion object {
        fun create(context: Context): UniCounterDatabase = Room.databaseBuilder(
            context.applicationContext,
            UniCounterDatabase::class.java,
            "unicounter.db",
        ).build()
    }
}

class UniCounterRepository(private val dao: UniCounterDao) {
    val projects = dao.observeProjects()

    fun project(projectId: Long): Flow<Project?> = dao.observeProject(projectId)
    fun counters(projectId: Long): Flow<List<Counter>> = dao.observeCounters(projectId)
    fun counter(counterId: Long): Flow<Counter?> = dao.observeCounter(counterId)
    suspend fun counterOnce(counterId: Long): Counter? = dao.getCounter(counterId)

    suspend fun saveProject(project: Project) {
        if (project.id == 0L) dao.insertProject(project) else dao.updateProject(project)
    }

    suspend fun deleteProject(project: Project) = dao.deleteProject(project)

    suspend fun saveCounter(counter: Counter) {
        if (counter.id == 0L) dao.insertCounter(counter) else dao.updateCounter(counter)
    }

    suspend fun deleteCounter(counter: Counter) = dao.deleteCounter(counter)
}
