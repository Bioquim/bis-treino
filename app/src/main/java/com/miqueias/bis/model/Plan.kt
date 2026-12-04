package com.miqueias.bis.model

/**
 * Catálogo e plano de 12 semanas — só halteres + peso do corpo.
 * Nenhuma carga em kg é prescrita: o usuário registra a carga real que usou.
 * Progressão por repetições e depois por carga, com PSE (1–10) e reps em reserva.
 */
data class ExerciseDef(
    val id: String,
    val name: String,
    val muscle: String,
    val tip: String,
    val substitute: String
)

data class PlannedExercise(
    val exerciseId: String,
    val sets: Int,
    val reps: String,          // ex.: "8–12"
    val rpe: String,           // ex.: "PSE 7–8"
    val restSeconds: Int,
    val note: String = ""
)

data class WorkoutDay(
    val id: String,            // ex.: "S1A"
    val week: Int,
    val code: String,          // A, B, C ou D
    val weekdayLabel: String,  // Seg, Ter, Qui, Sex
    val title: String,
    val focus: String,
    val warmup: List<String>,
    val exercises: List<PlannedExercise>,
    val cooldown: List<String>,
    val finisher: String? = null
)

data class WeekPlan(
    val week: Int,
    val block: String,
    val blockName: String,
    val goal: String,
    val days: List<WorkoutDay>
)

enum class Block(val weeks: IntRange, val label: String) {
    BASE(1..4, "Base"),
    PROGRESSAO(5..8, "Progressão"),
    INTENSIDADE(9..11, "Intensidade"),
    DELOAD(12..12, "Deload");

    companion object {
        fun of(week: Int): Block = entries.first { week in it.weeks }
    }
}
