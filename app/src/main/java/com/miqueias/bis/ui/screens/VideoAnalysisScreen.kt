package com.miqueias.bis.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.miqueias.bis.analysis.AnalyzedExercise
import com.miqueias.bis.analysis.VideoAnalysisResult
import com.miqueias.bis.analysis.VideoPoseAnalyzer
import com.miqueias.bis.data.local.VideoAnalysisEntity
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.SegmentedControl
import com.miqueias.bis.ui.components.SegmentedOption
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Análise de vídeo de treino — 100% no aparelho.
 *
 * O utilizador escolhe um dos dois exercícios suportados nesta v1, escolhe um
 * vídeo da galeria (até 30 s) e o app deteta os pontos do corpo em cada
 * quadro, mede os ângulos e dá uma nota por repetição, com o que estava
 * certo e até 3 correções. Nada sai do telemóvel: sem servidor, sem conta,
 * sem envio de vídeo.
 */
@Composable
fun VideoAnalysisScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val history by vm.videoAnalyses.collectAsState()

    var selectedExercise by remember { mutableStateOf(AnalyzedExercise.DESENVOLVIMENTO) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var videoLabel by remember { mutableStateOf("") }
    var analyzing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var progressLabel by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<VideoAnalysisResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }

    val pickVideo = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            videoUri = uri
            videoLabel = uri.lastPathSegment?.substringAfterLast("/") ?: "Vídeo escolhido"
            result = null
            error = null
            saved = false
        }
    }

    fun runAnalysis() {
        val uri = videoUri ?: return
        analyzing = true
        progress = 0f
        progressLabel = "A preparar…"
        result = null
        error = null
        saved = false
        scope.launch {
            try {
                val analyzer = VideoPoseAnalyzer(context.applicationContext)
                val report = analyzer.analyze(selectedExercise, uri) { processed, total ->
                    progress = if (total > 0) processed.toFloat() / total else 0f
                    progressLabel = "A analisar o vídeo… $processed de $total quadros"
                }
                result = report
                progressLabel = "Análise concluída"
            } catch (e: Exception) {
                error = e.message ?: "Não foi possível analisar este vídeo."
            } finally {
                analyzing = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Análise de vídeo", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Filme o exercício e receba uma nota por repetição, com o que estava certo e o que corrigir. Tudo no aparelho — o vídeo não sai do telemóvel.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1 · Escolha o exercício", style = MaterialTheme.typography.titleMedium)
                    SegmentedControl(
                        options = AnalyzedExercise.entries.map { SegmentedOption(it.displayName) },
                        selectedIndex = selectedExercise.ordinal,
                        onSelect = {
                            selectedExercise = AnalyzedExercise.entries[it]
                            result = null
                            error = null
                            saved = false
                        }
                    )
                    Text(
                        "Nesta primeira versão só estes dois exercícios têm análise: " +
                            "Desenvolvimento com halteres e Agachamento goblet. " +
                            "Os outros exercícios do plano ainda não são analisados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("2 · Como gravar", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "• Filme de lado, com o corpo inteiro no quadro, da cabeça aos pés\n" +
                            "• Câmara parada (apoiada ou num tripé), sem seguir o movimento\n" +
                            "• Boa luz, fundo sem muita gente a passar atrás\n" +
                            "• Grave só as repetições: até 30 segundos",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("3 · Escolha o vídeo", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { pickVideo.launch("video/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text("  Escolher vídeo da galeria")
                    }
                    if (videoUri != null) {
                        Text("Vídeo: $videoLabel", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { runAnalysis() },
                        enabled = videoUri != null && !analyzing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (analyzing) "A analisar…" else "Analisar vídeo")
                    }
                    if (analyzing) {
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Text(progressLabel, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Isto pode demorar alguns segundos. Não feche o app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    error?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        result?.let { report ->
            item { AnalysisReportCard(report) }
            item {
                Button(
                    onClick = {
                        vm.saveVideoAnalysis(report)
                        saved = true
                    },
                    enabled = !saved,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (saved) "Análise guardada ✓" else "Salvar análise")
                }
            }
        }

        item {
            Text("Histórico de análises", style = MaterialTheme.typography.titleLarge)
            if (history.isEmpty()) {
                Text(
                    "Nenhuma análise guardada ainda. Depois de analisar um vídeo, toque em \"Salvar análise\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(history, key = { it.id }) { savedAnalysis ->
            HistoryItem(savedAnalysis) { vm.deleteVideoAnalysis(savedAnalysis.id) }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/** Relatório no estilo "nota por repetição": nota grande, tabela, acertos e correções. */
@Composable
private fun AnalysisReportCard(report: VideoAnalysisResult) {
    BisCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Relatório — ${report.exerciseName}", style = MaterialTheme.typography.titleMedium)
            if (report.inconclusive) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(
                        "  Análise inconclusiva",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    report.inconclusiveReason ?: "Não foi possível analisar este vídeo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Corpo detetado em ${report.framesWithPose} de ${report.framesAnalyzed} quadros. " +
                        "Grave de novo seguindo as instruções de gravação acima — sem nota inventada.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${report.averageScore}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        " / 100  ·  ${report.repCount} repetições",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Text(report.verdict, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Notas por repetição: ${report.repScoresText}",
                    style = MaterialTheme.typography.bodyMedium
                )
                // Tabela por repetição.
                report.reps.forEach { rep ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rep ${rep.number}", fontWeight = FontWeight.Bold)
                            Text("Nota ${rep.score}", fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Descida ${rep.descentSeconds?.let { "%.1f s".format(it) } ?: "—"}  ·  Subida %.1f s  ·  Extensão %.0f°  ·  Tronco %.0f°".format(
                                rep.ascentSeconds,
                                rep.maxExtensionDegrees, rep.maxTrunkLeanDegrees
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        rep.deductions.forEach { d ->
                            Text("– $d", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (report.averageDescentSeconds != null) {
                    Text(
                        "Descida média: %.1f s  ·  Extensão máxima: %.0f°  ·  Inclinação máxima do tronco: %.0f°".format(
                            report.averageDescentSeconds,
                            report.maxExtensionDegrees ?: 0.0,
                            report.maxTrunkLeanDegrees ?: 0.0
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (report.strengths.isNotEmpty()) {
                    Text("O que estava certo", style = MaterialTheme.typography.titleSmall)
                    report.strengths.forEach { s ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Filled.CheckCircle, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)
                            )
                            Text("  $s", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (report.corrections.isNotEmpty()) {
                    Text("Para corrigir", style = MaterialTheme.typography.titleSmall)
                    report.corrections.forEachIndexed { index, c ->
                        Text("${index + 1}. $c", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Text(
                "Isto é um segundo olhar sobre a técnica, não um diagnóstico e não substitui " +
                    "um profissional de educação física. Se sentir dor, pare e procure um profissional.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HistoryItem(analysis: VideoAnalysisEntity, onDelete: () -> Unit) {
    BisCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
                        .format(Date(analysis.dateEpochMs)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(analysis.exerciseName, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (analysis.inconclusive) {
                        "Inconclusiva — ${analysis.inconclusiveReason ?: "sem motivo registado"}"
                    } else {
                        "Nota média ${analysis.averageScore}  ·  ${analysis.repCount} repetições  ·  ${analysis.verdict}"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Apagar análise")
            }
        }
    }
}
