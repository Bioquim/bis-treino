package com.miqueias.bis.model

import kotlin.math.max

/**
 * Sugestão para a série seguinte a partir do PSE registrado.
 * Regra simples: compara PSE e repetições com as faixas alvo do exercício.
 * Nunca aplica sozinha: a tela mostra e ele toca em Aplicar.
 */
data class LoadSuggestion(
    val label: String,        // ex.: "Sugestão: 17,5 kg"
    val reason: String,       // ex.: "PSE abaixo do alvo"
    val weightKg: Double?,    // carga sugerida, quando há carga externa
    val reps: Int?            // repetições sugeridas, quando peso corporal ou tempo
)

private fun parseRange(text: String): IntRange? {
    val nums = Regex("""\d+""").findAll(text).map { it.value.toInt() }.toList()
    if (nums.isEmpty()) return null
    return if (nums.size == 1) nums[0]..nums[0] else nums[0]..nums[1]
}

private fun formatKg(value: Double): String {
    val rounded = (value * 10).toInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
    else rounded.toString().replace(".", ",")
}

fun suggestNextSet(
    planned: PlannedExercise,
    weightKg: Double?,
    repsDone: Int?,
    rpe: Int
): LoadSuggestion? {
    val reps = repsDone ?: return null
    val repRange = parseRange(planned.reps) ?: return null
    val rpeRange = parseRange(planned.rpe) ?: return null
    val timed = planned.reps.contains("s") && !planned.reps.contains("/")

    val belowRpe = rpe < rpeRange.first
    val aboveRpe = rpe > rpeRange.last
    val topReps = reps >= repRange.last
    val lowReps = reps < repRange.first

    val direction = when {
        belowRpe && topReps -> 1
        aboveRpe || lowReps -> -1
        else -> 0
    }
    val reason = when {
        direction == 1 -> "PSE abaixo do alvo"
        aboveRpe -> "PSE acima do alvo"
        lowReps -> "Reps abaixo da faixa"
        else -> "Dentro do alvo"
    }

    val hasLoad = weightKg != null && weightKg > 0.0
    if (hasLoad && !timed) {
        val step = if (weightKg!! < 10.0) 1.0 else 2.5
        val next = when (direction) {
            1 -> weightKg + step
            -1 -> max(0.0, weightKg - step)
            else -> weightKg
        }
        val label = if (direction == 0) {
            "Sugestão: manter ${formatKg(next)} kg, +1 rep"
        } else {
            "Sugestão: ${formatKg(next)} kg"
        }
        return LoadSuggestion(label, reason, next, null)
    }

    // Peso corporal ou tempo: sugere repetições ou segundos, sem inventar kg.
    val unit = if (timed) "s" else "reps"
    val delta = when {
        direction == 1 -> if (timed) 5 else 2
        direction == -1 -> if (timed) -5 else -2
        else -> if (timed) 5 else 1
    }
    val nextReps = max(1, reps + delta)
    val label = if (direction == 0) {
        "Sugestão: manter, tentar $nextReps $unit"
    } else {
        "Sugestão: $nextReps $unit"
    }
    return LoadSuggestion(label, reason, null, nextReps)
}
