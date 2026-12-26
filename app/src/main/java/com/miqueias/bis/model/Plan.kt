package com.miqueias.bis.model

/**
 * Anilha — ciclo de 12 semanas (28/12/2026 a 21/03/2027).
 * Força na academia e em casa (halteres), corrida na esteira e na beira-rio.
 * Sábado é descanso. Nenhuma carga em kg é prescrita: progressão dupla,
 * primeiro repetições dentro da faixa, depois carga (+2,5–5%).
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
    val weekdayLabel: String,  // Seg, Qua, Qui, Sex
    val title: String,
    val focus: String,
    val warmup: List<String>,
    val exercises: List<PlannedExercise>,
    val cooldown: List<String>,
    val finisher: String? = null,
    val location: String = "Academia",
    val durationLabel: String = "~50 min"
)

/** Sessão de corrida planejada (esteira na terça, beira-rio no domingo). */
data class RunSession(
    val week: Int,
    val weekdayLabel: String,  // Ter ou Dom
    val title: String,
    val location: String,      // Esteira ou Beira-rio
    val minutes: Int,
    val distanceLabel: String, // ex.: "rumo aos 5 km"
    val structure: String,     // ex.: "2 min corrida + 2 min caminhada"
    val note: String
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
    PROGRESSAO(5..8, "Construção"),
    INTENSIDADE(9..11, "Intensificação"),
    DELOAD(12..12, "Descarga e teste");

    companion object {
        fun of(week: Int): Block = entries.first { week in it.weeks }
    }
}
