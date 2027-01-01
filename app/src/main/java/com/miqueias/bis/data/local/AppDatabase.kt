package com.miqueias.bis.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

/**
 * Uma análise de vídeo guardada. Listas (notas por repetição, acertos,
 * correções) ficam em texto separado por ";" para não precisar de conversor.
 * Uma análise inconclusiva guarda-se na mesma: sem nota, com o motivo.
 */
@Entity(tableName = "video_analyses")
data class VideoAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val exerciseName: String,
    val dateEpochMs: Long,
    val repCount: Int,
    val averageScore: Int?,
    val repScoresCsv: String,           // ex.: "88;86;86"
    val averageDescentSeconds: Double?,
    val maxExtensionDegrees: Double?,
    val maxTrunkLeanDegrees: Double?,
    val strengthsCsv: String,
    val correctionsCsv: String,
    val verdict: String,
    val inconclusive: Boolean = false,
    val inconclusiveReason: String? = null
) {
    @get:Ignore
    val repScores: List<Int>
        get() = repScoresCsv.split(";").mapNotNull { it.toIntOrNull() }
    @get:Ignore
    val strengths: List<String>
        get() = strengthsCsv.split(";").map { it.trim() }.filter { it.isNotEmpty() }
    @get:Ignore
    val corrections: List<String>
        get() = correctionsCsv.split(";").map { it.trim() }.filter { it.isNotEmpty() }
}

/** Corrida registrada (esteira, beira-rio ou inaugural). */
@Entity(tableName = "run_logs")
data class RunLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochMs: Long,
    val week: Int,
    val kind: String,             // "esteira", "beira-rio" ou "inaugural"
    val title: String,
    val durationMin: Int?,
    val distanceKm: Double?,
    val note: String = ""
)

@Dao
interface RunLogDao {
    @Insert suspend fun insert(run: RunLogEntity): Long
    @Query("SELECT * FROM run_logs ORDER BY dateEpochMs DESC")
    fun all(): Flow<List<RunLogEntity>>
    @Query("SELECT * FROM run_logs ORDER BY dateEpochMs DESC")
    suspend fun allSync(): List<RunLogEntity>
    @Query("DELETE FROM run_logs WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface VideoAnalysisDao {
    @Insert suspend fun insert(analysis: VideoAnalysisEntity): Long
    @Query("SELECT * FROM video_analyses ORDER BY dateEpochMs DESC")
    fun all(): Flow<List<VideoAnalysisEntity>>
    @Query("DELETE FROM video_analyses WHERE id = :id")
    suspend fun delete(id: Long)
}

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

    @Query("SELECT * FROM set_logs ORDER BY id ASC")
    suspend fun allSetsSync(): List<SetLogEntity>

    // Consultas pontuais para os widgets (sem Flow).
    @Query("SELECT * FROM workout_logs ORDER BY finishedAtEpochMs DESC")
    suspend fun allWorkoutsSync(): List<WorkoutLogEntity>
}

@Dao
interface BodyMeasureDao {
    @Insert suspend fun insert(measure: BodyMeasureEntity): Long
    @Query("SELECT * FROM body_measures ORDER BY dateEpochMs ASC")
    fun all(): Flow<List<BodyMeasureEntity>>
    @Query("SELECT * FROM body_measures ORDER BY dateEpochMs ASC")
    suspend fun allSync(): List<BodyMeasureEntity>
}

@Database(
    entities = [WorkoutLogEntity::class, SetLogEntity::class, BodyMeasureEntity::class, VideoAnalysisEntity::class, RunLogEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun bodyMeasureDao(): BodyMeasureDao
    abstract fun videoAnalysisDao(): VideoAnalysisDao
    abstract fun runLogDao(): RunLogDao

    companion object {
        /**
         * Migração 1 → 2: cria só a tabela nova. Os logs de treino, séries e
         * medidas existentes ficam intactos — nunca apagar a base do utilizador.
         */
        /** Migração 2 → 3 (Anilha): cria só a tabela de corridas. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `run_logs` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`dateEpochMs` INTEGER NOT NULL, " +
                        "`week` INTEGER NOT NULL, " +
                        "`kind` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`durationMin` INTEGER, " +
                        "`distanceKm` REAL, " +
                        "`note` TEXT NOT NULL)"
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `video_analyses` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`exerciseId` TEXT NOT NULL, " +
                        "`exerciseName` TEXT NOT NULL, " +
                        "`dateEpochMs` INTEGER NOT NULL, " +
                        "`repCount` INTEGER NOT NULL, " +
                        "`averageScore` INTEGER, " +
                        "`repScoresCsv` TEXT NOT NULL, " +
                        "`averageDescentSeconds` REAL, " +
                        "`maxExtensionDegrees` REAL, " +
                        "`maxTrunkLeanDegrees` REAL, " +
                        "`strengthsCsv` TEXT NOT NULL, " +
                        "`correctionsCsv` TEXT NOT NULL, " +
                        "`verdict` TEXT NOT NULL, " +
                        "`inconclusive` INTEGER NOT NULL, " +
                        "`inconclusiveReason` TEXT)"
                )
            }
        }
    }
}
