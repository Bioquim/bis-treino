package com.miqueias.bis.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bis_prefs")

class Prefs(private val context: Context) {
    private val startKey = longPreferencesKey("plan_start_epoch_day")
    private val themeKey = stringPreferencesKey("theme_mode")
    private val weekOffsetKey = intPreferencesKey("week_offset")

    val planStartEpochDay: Flow<Long?> = context.dataStore.data.map { it[startKey] }

    /** Aparência: "sistema" (padrão), "claro" ou "escuro". */
    val themeMode: Flow<String> = context.dataStore.data.map { it[themeKey] ?: "sistema" }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[themeKey] = mode }
    }

    /** Ajuste manual da semana (passos −/+ da tela Plano), somado à semana calculada. */
    val weekOffset: Flow<Int> = context.dataStore.data.map { it[weekOffsetKey] ?: 0 }

    suspend fun setWeekOffset(offset: Int) {
        context.dataStore.edit { it[weekOffsetKey] = offset }
    }

    suspend fun ensurePlanStart(): LocalDate {
        val existing = context.dataStore.data.first()[startKey]
        if (existing != null) return LocalDate.ofEpochDay(existing)
        val today = LocalDate.now()
        // Semana 1 começa na segunda-feira da semana atual (ou hoje, se for seg/ter/qui/sex).
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        context.dataStore.edit { it[startKey] = monday.toEpochDay() }
        return monday
    }

    suspend fun resetPlanStart() {
        val monday = LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value - 1).toLong())
        context.dataStore.edit { it[startKey] = monday.toEpochDay() }
    }

    /** Semana atual do plano (1–12) a partir da data de início; fora do período, limita a 1–12. */
    fun currentWeek(start: LocalDate, today: LocalDate = LocalDate.now()): Int {
        val weeks = java.time.temporal.ChronoUnit.WEEKS.between(start, today).toInt() + 1
        return weeks.coerceIn(1, 12)
    }
}
