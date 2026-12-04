package com.miqueias.bis.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Health Connect — ponte com o Samsung Health / Galaxy Watch 6.
 * Não há SDK público do Samsung Health para escrita: o caminho suportado é
 * Samsung Health → Health Connect → este app. O app nunca inventa dados:
 * quando não há registros sincronizados, devolve null e a UI mostra
 * "sem dados sincronizados" com o passo a passo para ligar.
 */
class HealthConnectManager(private val context: Context) {

    val permissions = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class)
    )

    fun isAvailable(): Boolean =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    private fun clientOrNull(): HealthConnectClient? = try {
        if (!isAvailable()) null else HealthConnectClient.getOrCreate(context)
    } catch (_: Exception) {
        null
    }

    suspend fun grantedPermissions(): Set<String> {
        val client = clientOrNull() ?: return emptySet()
        return try {
            client.permissionController.getGrantedPermissions()
        } catch (_: Exception) {
            emptySet()
        }
    }

    suspend fun hasAllPermissions(): Boolean = grantedPermissions().containsAll(permissions)

    /** Grava a sessão de treino concluída no Health Connect. */
    suspend fun writeExerciseSession(
        start: Instant,
        end: Instant,
        title: String
    ): Boolean {
        val client = clientOrNull() ?: return false
        return try {
            client.insertRecords(
                listOf(
                    ExerciseSessionRecord(
                        exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                        startTime = start,
                        startZoneOffset = null,
                        endTime = end,
                        endZoneOffset = null,
                        title = title,
                        notes = "BiS - Treino em Casa"
                    )
                )
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    data class HealthSnapshot(
        val stepsToday: Long?,
        val sleepLastNightMinutes: Long?,
        val latestWeightKg: Double?,
        val avgHeartRateBpm: Long?
    )

    /** Lê passos de hoje, sono da última noite, peso mais recente e FC média. Tudo pode ser null. */
    suspend fun readSnapshot(): HealthSnapshot {
        val client = clientOrNull() ?: return HealthSnapshot(null, null, null, null)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val startOfDay = today.atStartOfDay(zone).toInstant()
        val now = Instant.now()
        val weekAgo = now.minusSeconds(7 * 24 * 3600)
        return try {
            val steps = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        StepsRecord::class,
                        TimeRangeFilter.between(startOfDay, now)
                    )
                ).records.sumOf { it.count }
            }.getOrNull()

            val sleepMinutes = runCatching {
                val lastNight = client.readRecords(
                    ReadRecordsRequest(
                        SleepSessionRecord::class,
                        TimeRangeFilter.between(weekAgo, now)
                    )
                ).records.maxByOrNull { it.endTime }
                lastNight?.let {
                    java.time.Duration.between(it.startTime, it.endTime).toMinutes()
                }
            }.getOrNull()

            val weight = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        WeightRecord::class,
                        TimeRangeFilter.between(weekAgo, now)
                    )
                ).records.maxByOrNull { it.time }?.weight?.inKilograms
            }.getOrNull()

            val hr = runCatching {
                val samples = client.readRecords(
                    ReadRecordsRequest(
                        HeartRateRecord::class,
                        TimeRangeFilter.between(startOfDay, now)
                    )
                ).records.flatMap { it.samples }
                if (samples.isEmpty()) null else samples.map { it.beatsPerMinute }.average().toLong()
            }.getOrNull()

            HealthSnapshot(steps, sleepMinutes, weight, hr)
        } catch (_: Exception) {
            HealthSnapshot(null, null, null, null)
        }
    }

    companion object {
        fun startOfTodayInstant(): Instant =
            LocalDate.now(ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).toInstant()

        @Suppress("unused")
        fun zoned(instant: Instant): ZonedDateTime = instant.atZone(ZoneId.systemDefault())
    }
}
