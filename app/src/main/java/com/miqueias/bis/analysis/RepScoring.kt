package com.miqueias.bis.analysis

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Análise de técnica por vídeo — lógica pura (sem Android), testável isolada.
 *
 * Ideia (inspirada numa análise de vídeo de treino com acompanhamento de
 * pontos do corpo): a cada quadro temos os 33 pontos do corpo; daí medimos
 * ângulos ao longo do tempo, detetamos as repetições e damos uma nota por
 * repetição, com a rubrica sempre visível ao utilizador.
 *
 * Tudo corre no aparelho (MediaPipe Pose Landmarker Lite). Não há servidor,
 * não há envio de vídeo e não há nota inventada: sem deteção suficiente, a
 * análise sai como inconclusiva, sem nota.
 *
 * Índices dos pontos (ordem do MediaPipe Pose, 33 pontos):
 * 11 ombro esquerdo, 12 ombro direito, 13 cotovelo esquerdo,
 * 14 cotovelo direito, 15 punho esquerdo, 16 punho direito,
 * 23 quadril esquerdo, 24 quadril direito, 25 joelho esquerdo,
 * 26 joelho direito, 27 tornozelo esquerdo, 28 tornozelo direito.
 */

/** Um ponto do corpo num quadro: coordenadas normalizadas (0..1, y para baixo). */
data class PosePoint(val x: Float, val y: Float) {
    /** Ponto fora do quadro ou inválido (o modelo não o conseguiu estimar). */
    val isValid: Boolean get() = x.isFinite() && y.isFinite() && x in -0.05f..1.05f && y in -0.05f..1.05f
    /** Ponto encostado à borda do vídeo — sinal de corpo cortado no enquadramento. */
    val isAtEdge: Boolean get() = x < 0.02f || x > 0.98f || y < 0.02f || y > 0.98f
}

/** Um quadro analisado: instante (ms desde o início do vídeo) + 33 pontos (ou null). */
data class PoseFrame(val timestampMs: Long, val points: List<PosePoint?>) {
    /** Ponto por índice do MediaPipe, ou null se não foi detetado nesse quadro. */
    fun point(index: Int): PosePoint? = points.getOrNull(index)?.takeIf { it.isValid }
}

/** Exercícios com análise de vídeo nesta versão. Os ids são os do catálogo real. */
enum class AnalyzedExercise(val exerciseId: String, val displayName: String) {
    DESENVOLVIMENTO("desenvolvimento", "Desenvolvimento com halteres"),
    GOBLET("goblet", "Agachamento goblet");

    companion object {
        fun fromExerciseId(id: String): AnalyzedExercise? = entries.firstOrNull { it.exerciseId == id }
    }
}

/** Uma repetição detetada, com as suas medidas e a nota. */
data class RepResult(
    val number: Int,
    val score: Int,
    /** Tempo de descida em segundos, ou null se o vídeo acabar no topo (sem descida visível). */
    val descentSeconds: Double?,
    val ascentSeconds: Double,
    /** Ângulo máximo de extensão no topo: cotovelo (desenvolvimento) ou joelho (goblet). */
    val maxExtensionDegrees: Double,
    /** Maior inclinação do tronco durante a repetição, em graus a partir da vertical. */
    val maxTrunkLeanDegrees: Double,
    /** Maior diferença entre o lado esquerdo e o direito no ângulo principal, em graus. */
    val maxAsymmetryDegrees: Double,
    /** Penalizações aplicadas nesta repetição (texto curto, ex.: "Descida rápida (0,6 s)"). */
    val deductions: List<String>
)

/** Resultado completo de uma análise. */
data class VideoAnalysisResult(
    val exerciseId: String,
    val exerciseName: String,
    val repCount: Int,
    /** Nota média 0–100, ou null quando inconclusiva. */
    val averageScore: Int?,
    val reps: List<RepResult>,
    val averageDescentSeconds: Double?,
    val maxExtensionDegrees: Double?,
    val maxTrunkLeanDegrees: Double?,
    val verdict: String,
    val strengths: List<String>,
    /** Até 3 correções, por ordem de prioridade. */
    val corrections: List<String>,
    /** true quando não foi possível analisar (sem nota, sem repetições inventadas). */
    val inconclusive: Boolean = false,
    /** Motivo da inconclusão, quando aplicável. */
    val inconclusiveReason: String? = null,
    /** Quadros com corpo detetado / quadros analisados (transparência). */
    val framesWithPose: Int = 0,
    val framesAnalyzed: Int = 0
) {
    /** Notas por repetição, na ordem (ex.: "88, 86, 86"). */
    val repScoresText: String get() = reps.joinToString(", ") { it.score.toString() }
}

/**
 * Ângulo (em graus) no vértice [vertex], entre os pontos [a]–[vertex]–[c].
 * 180° = segmento esticado; 90° = ângulo reto. Null se algum ponto faltar.
 */
fun angleDegrees(a: PosePoint?, vertex: PosePoint?, c: PosePoint?): Double? {
    if (a == null || vertex == null || c == null) return null
    val v1x = (a.x - vertex.x).toDouble()
    val v1y = (a.y - vertex.y).toDouble()
    val v2x = (c.x - vertex.x).toDouble()
    val v2y = (c.y - vertex.y).toDouble()
    val len1 = sqrt(v1x * v1x + v1y * v1y)
    val len2 = sqrt(v2x * v2x + v2y * v2y)
    if (len1 < 1e-6 || len2 < 1e-6) return null
    val cos = ((v1x * v2x + v1y * v2y) / (len1 * len2)).coerceIn(-1.0, 1.0)
    return acos(cos) * 180.0 / PI
}

/** Inclinação do tronco: ângulo entre o segmento meio-do-quadril → meio-do-ombro e a vertical. */
fun trunkLeanDegrees(frame: PoseFrame): Double? {
    val ls = frame.point(11); val rs = frame.point(12)
    val lh = frame.point(23); val rh = frame.point(24)
    if (ls == null || rs == null || lh == null || rh == null) return null
    val shoulderX = (ls.x + rs.x) / 2.0
    val shoulderY = (ls.y + rs.y) / 2.0
    val hipX = (lh.x + rh.x) / 2.0
    val hipY = (lh.y + rh.y) / 2.0
    // Em coordenadas de imagem o y cresce para baixo: o tronco "para cima"
    // é o vetor quadril → ombro; a vertical é (0, -1).
    val dx = shoulderX - hipX
    val dy = shoulderY - hipY
    val len = sqrt(dx * dx + dy * dy)
    if (len < 1e-6) return null
    // Ângulo com a vertical: atan2(|dx|, -dy) — dy negativo quando o ombro está acima do quadril.
    return atan2(kotlin.math.abs(dx), -dy) * 180.0 / PI
}

/** Média móvel simples (janela 3) para suavizar o sinal do ângulo ao longo do tempo. */
private fun smooth(values: List<Double?>): List<Double?> {
    return values.mapIndexed { i, _ ->
        val window = listOfNotNull(
            values.getOrNull(i - 1), values.getOrNull(i), values.getOrNull(i + 1)
        )
        if (window.isEmpty()) null else window.average()
    }
}

private data class RepWindow(
    val peakIndex: Int, val valleyBeforeIndex: Int, val valleyAfterIndex: Int?,
    val descentSeconds: Double?, val ascentSeconds: Double,
    val maxExtension: Double, val maxTrunkLean: Double, val maxAsymmetry: Double
)

/**
 * Analisa os quadros de um vídeo e devolve o relatório.
 *
 * Deteção de repetições: cada repetição é ancorada no seu topo (pico do
 * ângulo principal). A subida é o tempo do vale anterior até ao pico; a
 * descida é o tempo do pico até ao vale seguinte. Exige-se uma excursão
 * mínima de 25° entre pico e vale para contar como repetição — oscilações
 * pequenas (respiração, tremor, ruído do modelo) não contam. Se o vídeo
 * acabar no topo, a descida dessa última repetição fica sem medir (sem
 * inventar valor) e a repetição é pontuada só pelos outros critérios.
 * A extensão no topo é medida com os ângulos sem suavizar: a média móvel
 * achata os picos e subestimava a extensão em alguns graus.
 */
fun analyzeVideoFrames(
    exercise: AnalyzedExercise,
    frames: List<PoseFrame>
): VideoAnalysisResult {
    val exerciseName = exercise.displayName
    fun inconclusive(reason: String, withPose: Int = 0) = VideoAnalysisResult(
        exerciseId = exercise.exerciseId,
        exerciseName = exerciseName,
        repCount = 0,
        averageScore = null,
        reps = emptyList(),
        averageDescentSeconds = null,
        maxExtensionDegrees = null,
        maxTrunkLeanDegrees = null,
        verdict = "Análise inconclusiva",
        strengths = emptyList(),
        corrections = emptyList(),
        inconclusive = true,
        inconclusiveReason = reason,
        framesWithPose = withPose,
        framesAnalyzed = frames.size
    )

    if (frames.size < 10) {
        return inconclusive("Vídeo muito curto: só ${frames.size} quadros analisados. Grave pelo menos 5 segundos com o corpo inteiro visível.")
    }
    val framesWithPose = frames.count { it.points.any { p -> p != null } }
    if (framesWithPose < frames.size * 0.3) {
        return inconclusive(
            "Corpo detetado em apenas $framesWithPose de ${frames.size} quadros. " +
                "Filme de lado, com o corpo inteiro no quadro, boa luz e a câmara parada.",
            withPose = framesWithPose
        )
    }
    // Corpo cortado: pontos essenciais encostados à borda em mais de metade dos quadros com pose.
    val keyIndices = listOf(11, 12, 13, 14, 15, 16, 23, 24)
    val edgeFrames = frames.count { frame ->
        keyIndices.any { frame.point(it)?.isAtEdge == true }
    }
    if (edgeFrames > framesWithPose * 0.5) {
        return inconclusive(
            "Corpo cortado no enquadramento em grande parte do vídeo. " +
                "Afaste a câmara até caber o corpo inteiro, da cabeça aos pés.",
            withPose = framesWithPose
        )
    }

    // Ângulo principal por quadro (média dos dois lados quando ambos existem).
    val leftAngle: List<Double?> = frames.map { frame ->
        when (exercise) {
            AnalyzedExercise.DESENVOLVIMENTO -> angleDegrees(frame.point(11), frame.point(13), frame.point(15))
            AnalyzedExercise.GOBLET -> angleDegrees(frame.point(23), frame.point(25), frame.point(27))
        }
    }
    val rightAngle: List<Double?> = frames.map { frame ->
        when (exercise) {
            AnalyzedExercise.DESENVOLVIMENTO -> angleDegrees(frame.point(12), frame.point(14), frame.point(16))
            AnalyzedExercise.GOBLET -> angleDegrees(frame.point(24), frame.point(26), frame.point(28))
        }
    }
    // rawMainAngle (sem suavizar) mede a extensão no topo; mainAngle (suavizado)
    // serve só para detetar picos e vales sem o ruído quadro a quadro.
    val rawMainAngle: List<Double?> = leftAngle.zip(rightAngle) { l, r ->
        when {
            l != null && r != null -> (l + r) / 2.0
            l != null -> l
            else -> r
        }
    }
    val mainAngle = smooth(rawMainAngle)
    val trunkLean = frames.map { trunkLeanDegrees(it) }

    // Picos (topo estendido) e vales (fundo) do ângulo principal.
    val peaks = mutableListOf<Int>()
    val valleys = mutableListOf<Int>()
    for (i in 1 until mainAngle.size - 1) {
        val prev = mainAngle[i - 1] ?: continue
        val cur = mainAngle[i] ?: continue
        val next = mainAngle[i + 1] ?: continue
        if (cur >= prev && cur >= next && cur > 140.0) peaks.add(i)
        if (cur <= prev && cur <= next && cur < 140.0) valleys.add(i)
    }
    // Pontas do vídeo: se começa em baixo (ex.: halteres nos ombros) o quadro 0 é
    // um vale; se acaba em baixo, o último quadro é um vale; se acaba no topo,
    // o último quadro é um pico (a sua descida fica sem medir). Sem isto, a primeira
    // subida e a última repetição perdiam-se.
    if ((mainAngle.firstOrNull() ?: 999.0) < 140.0) valleys.add(0)
    val lastIndex = mainAngle.size - 1
    if (lastIndex > 0 && (mainAngle[lastIndex] ?: 999.0) < 140.0 &&
        (mainAngle[lastIndex] ?: 999.0) <= (mainAngle[lastIndex - 1] ?: 999.0)
    ) valleys.add(lastIndex)
    if (lastIndex > 0 && (mainAngle[lastIndex] ?: 0.0) > 150.0 &&
        (mainAngle[lastIndex] ?: 0.0) >= (mainAngle[lastIndex - 1] ?: 0.0)
    ) peaks.add(lastIndex)
    peaks.sort()
    valleys.sort()
    // Um pico ou vale por região: mantém só o extremo local de cada sequência vizinha.
    fun dedup(indices: List<Int>, isPeak: Boolean): List<Int> {
        val out = mutableListOf<Int>()
        var group = mutableListOf<Int>()
        fun flush() {
            if (group.isNotEmpty()) {
                val best = if (isPeak) group.maxByOrNull { mainAngle[it] ?: 0.0 }!!
                else group.minByOrNull { mainAngle[it] ?: 999.0 }!!
                out.add(best)
                group = mutableListOf()
            }
        }
        for (idx in indices) {
            if (group.isEmpty() || idx - group.last() <= 3) group.add(idx) else { flush(); group.add(idx) }
        }
        flush()
        return out
    }
    val cleanPeaks = dedup(peaks, true)
    val cleanValleys = dedup(valleys, false)

    // Repetições ancoradas no topo: cada pico é uma repetição, com subida
    // (vale anterior → pico) e descida (pico → vale seguinte). Excursão mínima
    // de 25° e duração mínima de 0,4 s na descida / 0,3 s na subida. Se o vídeo
    // acabar no topo, a descida dessa repetição fica sem medir (null) em vez
    // de se inventar um valor — a repetição é pontuada pelos outros critérios.
    val windows = mutableListOf<RepWindow>()
    for (p in cleanPeaks) {
        val valleyBefore = cleanValleys.filter { it < p }.maxOrNull() ?: continue
        val valleyAfter = cleanValleys.filter { it > p }.minOrNull()
        val peakAngle = mainAngle[p] ?: continue
        val valleyBeforeAngle = mainAngle[valleyBefore] ?: continue
        if (peakAngle - valleyBeforeAngle < 25.0) continue
        val valleyAfterAngle = valleyAfter?.let { mainAngle[it] }
        if (valleyAfter != null && valleyAfterAngle != null && peakAngle - valleyAfterAngle < 25.0) continue
        val ascentMs = frames[p].timestampMs - frames[valleyBefore].timestampMs
        if (ascentMs < 300) continue
        val descentMs = valleyAfter?.let { frames[it].timestampMs - frames[p].timestampMs }
        if (descentMs != null && descentMs < 400) continue
        // Evita contar a mesma repetição duas vezes (picos vizinhos do mesmo topo).
        if (windows.isNotEmpty() && p <= windows.last().peakIndex) continue
        val rangeEnd = valleyAfter ?: p
        val range = valleyBefore..rangeEnd
        val maxExt = range.mapNotNull { rawMainAngle[it] }.maxOrNull() ?: continue
        val maxLean = range.mapNotNull { trunkLean[it] }.maxOrNull() ?: 0.0
        val maxAsym = range.mapNotNull { i ->
            val l = leftAngle[i]; val r = rightAngle[i]
            if (l != null && r != null) kotlin.math.abs(l - r) else null
        }.maxOrNull() ?: 0.0
        windows.add(
            RepWindow(
                peakIndex = p, valleyBeforeIndex = valleyBefore, valleyAfterIndex = valleyAfter,
                descentSeconds = descentMs?.div(1000.0),
                ascentSeconds = ascentMs / 1000.0,
                maxExtension = maxExt,
                maxTrunkLean = maxLean,
                maxAsymmetry = maxAsym
            )
        )
    }

    if (windows.isEmpty()) {
        return inconclusive(
            "Nenhuma repetição completa detetada. " +
                "Confira se o exercício é ${exercise.displayName}, se o corpo inteiro está visível " +
                "e se o vídeo tem pelo menos uma repetição completa, do início ao fim do movimento.",
            withPose = framesWithPose
        )
    }

    // ---- Rubrica (transparente, igual para todas as repetições) ----
    // Começa em 100 e desconta. Limites vindos da análise que inspirou a funcionalidade:
    // descida abaixo de 1,0 s, extensão do cotovelo/joelho abaixo de 170° no topo e
    // inclinação do tronco acima de 15°.
    val extensionLabel = if (exercise == AnalyzedExercise.DESENVOLVIMENTO) "cotovelo" else "joelho"
    val reps = windows.mapIndexed { index, w ->
        var score = 100
        val deductions = mutableListOf<String>()
        // 1) Tempo de descida — descer devagar é o que controla o movimento.
        // Sem descida medida (vídeo acabou no topo), este critério não é aplicado.
        val descent = w.descentSeconds
        if (descent != null) {
            when {
                descent < 0.7 -> {
                    score -= 12
                    deductions.add("Descida muito rápida (%.1f s)".format(descent))
                }
                descent < 1.0 -> {
                    score -= 8
                    deductions.add("Descida rápida (%.1f s)".format(descent))
                }
            }
        }
        // 2) Extensão no topo — travar (quase) totalmente o cotovelo/joelho.
        when {
            w.maxExtension < 160.0 -> {
                score -= 15
                deductions.add("Extensão do $extensionLabel incompleta (%.0f°)".format(w.maxExtension))
            }
            w.maxExtension < 170.0 -> {
                score -= 10
                deductions.add("Extensão do $extensionLabel quase completa (%.0f°)".format(w.maxExtension))
            }
        }
        // 3) Inclinação do tronco — tronco estável, sem inclinar para a frente/trás.
        when {
            w.maxTrunkLean > 25.0 -> {
                score -= 12
                deductions.add("Tronco inclinado demais (%.0f°)".format(w.maxTrunkLean))
            }
            w.maxTrunkLean > 15.0 -> {
                score -= 8
                deductions.add("Tronco inclinado (%.0f°)".format(w.maxTrunkLean))
            }
        }
        // 4) Assimetria — os dois lados devem mover-se juntos.
        when {
            w.maxAsymmetry > 15.0 -> {
                score -= 8
                deductions.add("Lados desiguais (diferença de %.0f°)".format(w.maxAsymmetry))
            }
            w.maxAsymmetry > 10.0 -> {
                score -= 5
                deductions.add("Pequena diferença entre os lados (%.0f°)".format(w.maxAsymmetry))
            }
        }
        RepResult(
            number = index + 1,
            score = score.coerceIn(0, 100),
            descentSeconds = w.descentSeconds,
            ascentSeconds = w.ascentSeconds,
            maxExtensionDegrees = w.maxExtension,
            maxTrunkLeanDegrees = w.maxTrunkLean,
            maxAsymmetryDegrees = w.maxAsymmetry,
            deductions = deductions
        )
    }
    // Guarda a flag de "grave" para o veredicto (recalculada a partir das penalizações).
    val hasGrave = reps.any { rep ->
        rep.deductions.any { it.contains("muito rápida") || it.contains("incompleta") || it.contains("demais") }
    }
    val averageScore = reps.map { it.score }.average().roundToInt()
    val descents = windows.mapNotNull { it.descentSeconds }
    val avgDescent: Double? = if (descents.isEmpty()) null else descents.average()
    val maxExtension = windows.maxOf { it.maxExtension }
    val maxLean = windows.maxOf { it.maxTrunkLean }

    // O que estava certo: critérios que passaram na média das repetições.
    val strengths = mutableListOf<String>()
    if (avgDescent != null && avgDescent >= 1.0) strengths.add("Descida controlada (média de %.1f s)".format(avgDescent))
    if (maxExtension >= 170.0) strengths.add("Extensão completa no topo (até %.0f°)".format(maxExtension))
    if (maxLean <= 15.0) strengths.add("Tronco estável durante o movimento")
    val avgAsym = windows.map { it.maxAsymmetry }.average()
    if (avgAsym <= 10.0) strengths.add("Os dois lados movem-se juntos")
    if (reps.size >= 3) {
        val durations = windows.map { (it.descentSeconds ?: it.ascentSeconds) + it.ascentSeconds }
        val mean = durations.average()
        val std = sqrt(durations.map { (it - mean) * (it - mean) }.average())
        if (mean > 0 && std / mean < 0.2) strengths.add("Ritmo repetível entre as repetições")
    }
    if (strengths.isEmpty()) strengths.add("Repetições completas detetadas do início ao fim")

    // Correções priorizadas: ordena os problemas pelo total de pontos perdidos.
    val penaltyTotals = mutableMapOf<String, Int>()
    reps.forEach { rep ->
        rep.deductions.forEach { d ->
            val key = when {
                d.startsWith("Descida") -> "descida"
                d.startsWith("Extensão") -> "extensao"
                d.startsWith("Tronco") -> "tronco"
                else -> "assimetria"
            }
            val points = when {
                d.contains("muito rápida") || d.contains("incompleta") || d.contains("demais") -> 12
                d.startsWith("Descida") || d.startsWith("Tronco") -> 8
                d.startsWith("Extensão") -> 10
                else -> 5
            }
            penaltyTotals[key] = (penaltyTotals[key] ?: 0) + points
        }
    }
    val correctionText = mapOf(
        "descida" to "Desça mais devagar: conte \"um, dois\" na descida, sem deixar o peso cair.",
        "extensao" to "Estenda totalmente o $extensionLabel no topo de cada repetição, sem pressa no fim.",
        "tronco" to "Mantenha o tronco firme: peito aberto, abdómen contraído, sem inclinar para a frente.",
        "assimetria" to "Mova os dois lados ao mesmo tempo; se um lado atrasa, baixe um pouco a carga."
    )
    val corrections = penaltyTotals.entries
        .sortedByDescending { it.value }
        .take(3)
        .mapNotNull { correctionText[it.key] }

    val verdict = when {
        averageScore >= 80 && !hasGrave -> "Técnica sólida e repetível"
        averageScore >= 65 -> "Boa base, com ajustes a fazer"
        else -> "Precisa de ajustes antes de subir a carga"
    }

    return VideoAnalysisResult(
        exerciseId = exercise.exerciseId,
        exerciseName = exerciseName,
        repCount = reps.size,
        averageScore = averageScore,
        reps = reps,
        averageDescentSeconds = avgDescent,
        maxExtensionDegrees = maxExtension,
        maxTrunkLeanDegrees = maxLean,
        verdict = verdict,
        strengths = strengths,
        corrections = corrections,
        framesWithPose = framesWithPose,
        framesAnalyzed = frames.size
    )
}
