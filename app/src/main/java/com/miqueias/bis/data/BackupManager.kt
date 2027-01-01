package com.miqueias.bis.data

import com.miqueias.bis.data.local.AppDatabase
import com.miqueias.bis.data.local.BodyMeasureEntity
import com.miqueias.bis.data.local.RunLogEntity
import com.miqueias.bis.data.local.SetLogEntity
import com.miqueias.bis.data.local.WorkoutLogEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Backup do progresso em JSON: treinos, cargas, corridas, peso e cintura.
 * Exportar compartilha o arquivo; importar soma ao que ja existe,
 * pulando registros identicos. Nada e apagado na importacao.
 */
object BackupManager {

    suspend fun exportJson(db: AppDatabase): String {
        val root = JSONObject()
        root.put("app", "anilha")
        root.put("backupVersion", 1)
        root.put("exportedAtEpochMs", System.currentTimeMillis())

        val workouts = JSONArray()
        db.workoutLogDao().allWorkoutsSync().forEach { w ->
            workouts.put(JSONObject().apply {
                put("id", w.id)
                put("dayId", w.dayId)
                put("week", w.week)
                put("code", w.code)
                put("title", w.title)
                put("startedAtEpochMs", w.startedAtEpochMs)
                put("finishedAtEpochMs", w.finishedAtEpochMs)
                put("sessionNote", w.sessionNote)
                w.avgRpe?.let { put("avgRpe", it) }
            })
        }
        root.put("workouts", workouts)

        val sets = JSONArray()
        db.workoutLogDao().allSetsSync().forEach { s ->
            sets.put(JSONObject().apply {
                put("workoutLogId", s.workoutLogId)
                put("exerciseId", s.exerciseId)
                put("exerciseName", s.exerciseName)
                put("setNumber", s.setNumber)
                s.weightKg?.let { put("weightKg", it) }
                s.repsDone?.let { put("repsDone", it) }
                s.rpe?.let { put("rpe", it) }
                put("done", s.done)
            })
        }
        root.put("sets", sets)

        val runs = JSONArray()
        db.runLogDao().allSync().forEach { r ->
            runs.put(JSONObject().apply {
                put("dateEpochMs", r.dateEpochMs)
                put("week", r.week)
                put("kind", r.kind)
                put("title", r.title)
                r.durationMin?.let { put("durationMin", it) }
                r.distanceKm?.let { put("distanceKm", it) }
                put("note", r.note)
            })
        }
        root.put("runs", runs)

        val measures = JSONArray()
        db.bodyMeasureDao().allSync().forEach { m ->
            measures.put(JSONObject().apply {
                put("dateEpochMs", m.dateEpochMs)
                m.weightKg?.let { put("weightKg", it) }
                m.waistCm?.let { put("waistCm", it) }
                put("note", m.note)
            })
        }
        root.put("measures", measures)

        return root.toString(2)
    }

    data class ImportResult(val workouts: Int, val runs: Int, val measures: Int)

    suspend fun importJson(db: AppDatabase, text: String): ImportResult {
        val root = JSONObject(text)
        require(root.optString("app") == "anilha") { "Arquivo inválido." }

        val existingWorkouts = db.workoutLogDao().allWorkoutsSync()
            .map { it.startedAtEpochMs to it.title }.toSet()
        val idMap = mutableMapOf<Long, Long>()
        var workoutCount = 0
        val workouts = root.optJSONArray("workouts") ?: JSONArray()
        for (i in 0 until workouts.length()) {
            val w = workouts.getJSONObject(i)
            val key = w.getLong("startedAtEpochMs") to w.optString("title")
            if (key in existingWorkouts) continue
            val newId = db.workoutLogDao().insertWorkout(
                WorkoutLogEntity(
                    dayId = w.optString("dayId"),
                    week = w.optInt("week", 1),
                    code = w.optString("code"),
                    title = w.optString("title"),
                    startedAtEpochMs = w.getLong("startedAtEpochMs"),
                    finishedAtEpochMs = w.optLong("finishedAtEpochMs", w.getLong("startedAtEpochMs")),
                    sessionNote = w.optString("sessionNote"),
                    avgRpe = if (w.has("avgRpe")) w.getDouble("avgRpe") else null
                )
            )
            idMap[w.optLong("id")] = newId
            workoutCount++
        }

        val sets = root.optJSONArray("sets") ?: JSONArray()
        val newSets = mutableListOf<SetLogEntity>()
        for (i in 0 until sets.length()) {
            val s = sets.getJSONObject(i)
            val parent = idMap[s.optLong("workoutLogId")] ?: continue
            newSets += SetLogEntity(
                workoutLogId = parent,
                exerciseId = s.optString("exerciseId"),
                exerciseName = s.optString("exerciseName"),
                setNumber = s.optInt("setNumber", 1),
                weightKg = if (s.has("weightKg")) s.getDouble("weightKg") else null,
                repsDone = if (s.has("repsDone")) s.getInt("repsDone") else null,
                rpe = if (s.has("rpe")) s.getInt("rpe") else null,
                done = s.optBoolean("done", true)
            )
        }
        if (newSets.isNotEmpty()) db.workoutLogDao().insertSets(newSets)

        val existingRuns = db.runLogDao().allSync()
            .map { it.dateEpochMs to it.title }.toSet()
        var runCount = 0
        val runs = root.optJSONArray("runs") ?: JSONArray()
        for (i in 0 until runs.length()) {
            val r = runs.getJSONObject(i)
            val key = r.getLong("dateEpochMs") to r.optString("title")
            if (key in existingRuns) continue
            db.runLogDao().insert(
                RunLogEntity(
                    dateEpochMs = r.getLong("dateEpochMs"),
                    week = r.optInt("week", 1),
                    kind = r.optString("kind"),
                    title = r.optString("title"),
                    durationMin = if (r.has("durationMin")) r.getInt("durationMin") else null,
                    distanceKm = if (r.has("distanceKm")) r.getDouble("distanceKm") else null,
                    note = r.optString("note")
                )
            )
            runCount++
        }

        val existingMeasures = db.bodyMeasureDao().allSync()
            .map { it.dateEpochMs }.toSet()
        var measureCount = 0
        val measures = root.optJSONArray("measures") ?: JSONArray()
        for (i in 0 until measures.length()) {
            val m = measures.getJSONObject(i)
            if (m.getLong("dateEpochMs") in existingMeasures) continue
            db.bodyMeasureDao().insert(
                BodyMeasureEntity(
                    dateEpochMs = m.getLong("dateEpochMs"),
                    weightKg = if (m.has("weightKg")) m.getDouble("weightKg") else null,
                    waistCm = if (m.has("waistCm")) m.getDouble("waistCm") else null,
                    note = m.optString("note")
                )
            )
            measureCount++
        }

        return ImportResult(workoutCount, runCount, measureCount)
    }
}
