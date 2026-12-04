package com.miqueias.bis.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: String,            // ex.: "S3A"
    val week: Int,
    val code: String,
    val title: String,
    val startedAtEpochMs: Long,
    val finishedAtEpochMs: Long,
    val sessionNote: String = "",
    val avgRpe: Double? = null
)

@Entity(tableName = "set_logs")
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutLogId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double?,        // carga real usada, informada pelo usuário
    val repsDone: Int?,
    val rpe: Int?,                // PSE 1–10
    val done: Boolean = true
)

@Entity(tableName = "body_measures")
data class BodyMeasureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochMs: Long,
    val weightKg: Double?,
    val waistCm: Double?,
    val note: String = ""
)

@Dao
interface WorkoutLogDao {
    @Insert suspend fun insertWorkout(log: WorkoutLogEntity): Long
    @Insert suspend fun insertSets(sets: List<SetLogEntity>)
    @Query("SELECT * FROM workout_logs ORDER BY finishedAtEpochMs DESC")
    fun allWorkouts(): Flow<List<WorkoutLogEntity>>
    @Query("SELECT COUNT(*) FROM workout_logs")
    fun workoutCount(): Flow<Int>
    @Query("SELECT * FROM set_logs WHERE workoutLogId = :workoutId ORDER BY id ASC")
    suspend fun setsOf(workoutId: Long): List<SetLogEntity>

    @Query("SELECT * FROM set_logs ORDER BY id ASC")
    fun allSets(): Flow<List<SetLogEntity>>
}

@Dao
interface BodyMeasureDao {
    @Insert suspend fun insert(measure: BodyMeasureEntity)
    @Query("SELECT * FROM body_measures ORDER BY dateEpochMs ASC")
    fun all(): Flow<List<BodyMeasureEntity>>
}

@Database(
    entities = [WorkoutLogEntity::class, SetLogEntity::class, BodyMeasureEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun bodyMeasureDao(): BodyMeasureDao
}
