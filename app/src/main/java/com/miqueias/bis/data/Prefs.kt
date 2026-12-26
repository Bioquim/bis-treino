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
    private val startKey = longPreferencesKey("anilha_cycle_start_epoch_day")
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

    /**
     * Início do ciclo Anilha: fixo em 28/12/2026 (segunda), com sessão
     * inaugural em 27/12. O histórico do BiS fica intacto no banco.
     */
    suspend fun ensurePlanStart(): LocalDate {
        val start = AnilhaCycle.startDate
        val existing = context.dataStore.data.first()[startKey]
        if (existing != start.toEpochDay()) {
            context.dataStore.edit { it[startKey] = start.toEpochDay() }
        }
        return start
    }

    suspend fun resetPlanStart() {
        context.dataStore.edit { it[startKey] = AnilhaCycle.startDate.toEpochDay() }
    }

    /** Semana atual do ciclo (1–12); antes do início mostra a semana 1. */
    fun currentWeek(start: LocalDate, today: LocalDate = LocalDate.now()): Int =
        AnilhaCycle.weekOf(today)
}
