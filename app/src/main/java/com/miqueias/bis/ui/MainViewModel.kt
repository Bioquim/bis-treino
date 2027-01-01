package com.miqueias.bis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.BackupManager
import com.miqueias.bis.data.PlanData
import com.miqueias.bis.data.Prefs
import com.miqueias.bis.data.health.HealthConnectManager
import com.miqueias.bis.analysis.VideoAnalysisResult
import com.miqueias.bis.data.local.AppDatabase
import com.miqueias.bis.data.local.BodyMeasureEntity
import com.miqueias.bis.data.local.RunLogEntity
import com.miqueias.bis.data.local.SetLogEntity
import com.miqueias.bis.data.local.VideoAnalysisEntity
import com.miqueias.bis.data.local.WorkoutLogEntity
import com.miqueias.bis.model.ExerciseDef
import com.miqueias.bis.model.WorkoutDay
import com.miqueias.bis.widgets.AnilhaWidgets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate

data class SetEntry(
    val setNumber: Int,
    val weightKg: String = "",
    val repsDone: String = "",
    val rpe: Int = 7,
    val done: Boolean = false
)

data class ActiveWorkout(
    val day: WorkoutDay,
    val startedAt: Instant,
    val sets: Map<String, List<SetEntry>>, // exerciseId -> séries
    val note: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = Prefs(application)
    val health = HealthConnectManager(application)

    private val db = Room.databaseBuilder(application, AppDatabase::class.java, "bis.db")
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
        .build()

    val plan = PlanData.buildPlan()
    val workouts = db.workoutLogDao().allWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val workoutCount = db.workoutLogDao().workoutCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val measures = db.bodyMeasureDao().all()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSets = db.workoutLogDao().allSets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val videoAnalyses = db.videoAnalysisDao().all()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val runs = db.runLogDao().all()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode = prefs.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "sistema")

    private val _weekOffset = MutableStateFlow(0)
    val weekOffset: StateFlow<Int> = _weekOffset

    private val _planStart = MutableStateFlow<LocalDate?>(null)
    val planStart: StateFlow<LocalDate?> = _planStart

    private val _healthSnapshot = MutableStateFlow<HealthConnectManager.HealthSnapshot?>(null)
    val healthSnapshot: StateFlow<HealthConnectManager.HealthSnapshot?> = _healthSnapshot

    private val _healthAvailable = MutableStateFlow(false)
    val healthAvailable: StateFlow<Boolean> = _healthAvailable

    private val _healthPermissionsOk = MutableStateFlow(false)
    val healthPermissionsOk: StateFlow<Boolean> = _healthPermissionsOk

    private val _activeWorkout = MutableStateFlow<ActiveWorkout?>(null)
    val activeWorkout: StateFlow<ActiveWorkout?> = _activeWorkout

    private val _lastSyncMessage = MutableStateFlow("")
    val lastSyncMessage: StateFlow<String> = _lastSyncMessage

    init {
        viewModelScope.launch {
            _planStart.value = prefs.ensurePlanStart()
            _weekOffset.value = prefs.weekOffset.first()
            refreshHealth()
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun currentWeek(): Int {
        val start = _planStart.value ?: return 1
        return (prefs.currentWeek(start) + _weekOffset.value).coerceIn(1, 12)
    }

    /** Passos −/+ da tela Plano: movem a semana exibida sem mudar o início do plano. */
    fun adjustWeek(delta: Int) {
        viewModelScope.launch {
            val start = _planStart.value ?: return@launch
            val base = prefs.currentWeek(start)
            val target = (currentWeek() + delta).coerceIn(1, 12)
            val offset = target - base
            _weekOffset.value = offset
            prefs.setWeekOffset(offset)
        }
    }

    fun todayWorkout(): WorkoutDay? =
        AnilhaCycle.sessionFor(LocalDate.now()).workoutDay

    fun todaySession(): AnilhaCycle.DaySession = AnilhaCycle.sessionFor(LocalDate.now())

    /** Sessões concluídas dentro do ciclo (força + corrida + inaugural). */
    fun completedInCycle(workoutCount: Int, runCount: Int): Int = workoutCount + runCount

    /** Aderência do ciclo até hoje, em % (meta ≥ 85%). */
    fun adherencePercent(completed: Int): Int? {
        val planned = AnilhaCycle.plannedCountUntil(LocalDate.now())
        if (planned == 0) return null
        return (completed * 100 / planned).coerceAtMost(100)
    }

    /** Última carga registrada de um exercício, para a sugestão de progressão. */
    fun lastSetFor(exerciseId: String): SetLogEntity? =
        allSets.value.filter { it.exerciseId == exerciseId && it.done && it.weightKg != null }
            .maxByOrNull { it.id }

    fun exerciseDef(id: String): ExerciseDef = com.miqueias.bis.data.ExerciseCatalog.byId(id)

    fun startWorkout(day: WorkoutDay) {
        if (_activeWorkout.value?.day?.id == day.id) return
        val sets = day.exercises.associate { ex ->
            ex.exerciseId to (1..ex.sets).map { SetEntry(setNumber = it) }
        }
        _activeWorkout.value = ActiveWorkout(day = day, startedAt = Instant.now(), sets = sets)
    }

    fun updateSet(exerciseId: String, setNumber: Int, weight: String? = null, reps: String? = null, rpe: Int? = null, done: Boolean? = null) {
        val active = _activeWorkout.value ?: return
        val list = active.sets[exerciseId] ?: return
        val updated = list.map {
            if (it.setNumber != setNumber) it else it.copy(
                weightKg = weight ?: it.weightKg,
                repsDone = reps ?: it.repsDone,
                rpe = rpe ?: it.rpe,
                done = done ?: it.done
            )
        }
        _activeWorkout.value = active.copy(sets = active.sets + (exerciseId to updated))
    }

    fun updateSessionNote(note: String) {
        _activeWorkout.value = _activeWorkout.value?.copy(note = note)
    }

    fun cancelWorkout() { _activeWorkout.value = null }

    fun finishWorkout(onDone: (Boolean) -> Unit = {}) {
        val active = _activeWorkout.value ?: return
        viewModelScope.launch {
            val finishedAt = Instant.now()
            val allSets = active.sets.flatMap { (exId, list) ->
                val def = exerciseDef(exId)
                list.map {
                    SetLogEntity(
                        workoutLogId = 0,
                        exerciseId = exId,
                        exerciseName = def.name,
                        setNumber = it.setNumber,
                        weightKg = it.weightKg.replace(",", ".").toDoubleOrNull(),
                        repsDone = it.repsDone.toIntOrNull(),
                        rpe = it.rpe,
                        done = it.done
                    )
                }
            }
            val doneRpes = allSets.filter { it.done && it.rpe != null }.mapNotNull { it.rpe }
            val logId = db.workoutLogDao().insertWorkout(
                WorkoutLogEntity(
                    dayId = active.day.id,
                    week = active.day.week,
                    code = active.day.code,
                    title = active.day.title,
                    startedAtEpochMs = active.startedAt.toEpochMilli(),
                    finishedAtEpochMs = finishedAt.toEpochMilli(),
                    sessionNote = active.note,
                    avgRpe = if (doneRpes.isEmpty()) null else doneRpes.average()
                )
            )
            db.workoutLogDao().insertSets(allSets.map { it.copy(workoutLogId = logId) })
            val synced = health.writeExerciseSession(active.startedAt, finishedAt, active.day.title)
            _lastSyncMessage.value = if (synced) {
                "Treino salvo."
            } else {
                "Treino salvo no app. Health Connect falhou."
            }
            _activeWorkout.value = null
            AnilhaWidgets.refresh(getApplication<Application>())
            onDone(synced)
        }
    }

    /** Guarda uma análise de vídeo (conclusiva ou inconclusiva) no histórico local. */
    fun saveVideoAnalysis(result: VideoAnalysisResult) {
        viewModelScope.launch {
            db.videoAnalysisDao().insert(
                VideoAnalysisEntity(
                    exerciseId = result.exerciseId,
                    exerciseName = result.exerciseName,
                    dateEpochMs = System.currentTimeMillis(),
                    repCount = result.repCount,
                    averageScore = result.averageScore,
                    repScoresCsv = result.reps.joinToString(";") { it.score.toString() },
                    averageDescentSeconds = result.averageDescentSeconds,
                    maxExtensionDegrees = result.maxExtensionDegrees,
                    maxTrunkLeanDegrees = result.maxTrunkLeanDegrees,
                    strengthsCsv = result.strengths.joinToString(";"),
                    correctionsCsv = result.corrections.joinToString(";"),
                    verdict = result.verdict,
                    inconclusive = result.inconclusive,
                    inconclusiveReason = result.inconclusiveReason
                )
            )
        }
    }

    fun deleteVideoAnalysis(id: Long) {
        viewModelScope.launch { db.videoAnalysisDao().delete(id) }
    }

    fun addMeasure(weightKg: Double?, waistCm: Double?, note: String = "") {
        viewModelScope.launch {
            db.bodyMeasureDao().insert(
                BodyMeasureEntity(
                    dateEpochMs = System.currentTimeMillis(),
                    weightKg = weightKg,
                    waistCm = waistCm,
                    note = note
                )
            )
            if (weightKg != null) health.writeWeight(weightKg)
            AnilhaWidgets.refresh(getApplication<Application>())
        }
    }

    /** Registra uma corrida e tenta gravar a sessão no Health Connect. */
    fun addRun(
        kind: String,
        title: String,
        durationMin: Int?,
        distanceKm: Double?,
        note: String = "",
        onDone: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val now = Instant.now()
            db.runLogDao().insert(
                RunLogEntity(
                    dateEpochMs = now.toEpochMilli(),
                    week = currentWeek(),
                    kind = kind,
                    title = title,
                    durationMin = durationMin,
                    distanceKm = distanceKm,
                    note = note
                )
            )
            val minutes = (durationMin ?: 20).coerceAtLeast(1).toLong()
            val synced = health.writeRunSession(now.minusSeconds(minutes * 60), now, title)
            _lastSyncMessage.value = if (synced) {
                "Corrida salva."
            } else {
                "Corrida salva no app. Health Connect falhou."
            }
            AnilhaWidgets.refresh(getApplication<Application>())
            onDone(synced)
        }
    }

    fun deleteRun(id: Long) {
        viewModelScope.launch {
            db.runLogDao().delete(id)
            AnilhaWidgets.refresh(getApplication<Application>())
        }
    }

    fun refreshHealth() {
        viewModelScope.launch {
            _healthAvailable.value = health.isAvailable()
            _healthPermissionsOk.value = health.hasAllPermissions()
            _healthSnapshot.value = health.readSnapshot()
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { BackupManager.exportJson(db) }
                .onSuccess(onReady)
                .onFailure { _lastSyncMessage.value = "Backup falhou." }
        }
    }

    fun importBackup(text: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { BackupManager.importJson(db, text) }
                .onSuccess {
                    AnilhaWidgets.refresh(getApplication<Application>())
                    onDone("Importado: ${it.workouts} treinos, ${it.runs} corridas, ${it.measures} medidas.")
                }
                .onFailure { onDone("Arquivo inválido.") }
        }
    }

    fun resetPlan() {
        viewModelScope.launch {
            prefs.resetPlanStart()
            prefs.setWeekOffset(0)
            _weekOffset.value = 0
            _planStart.value = prefs.ensurePlanStart()
        }
    }
}
