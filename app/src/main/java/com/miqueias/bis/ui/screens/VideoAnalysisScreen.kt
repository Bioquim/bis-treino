package com.miqueias.bis.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miqueias.bis.analysis.AnalyzedExercise
import com.miqueias.bis.analysis.VideoAnalysisResult
import com.miqueias.bis.analysis.VideoPoseAnalyzer
import com.miqueias.bis.data.local.VideoAnalysisEntity
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.IconBadge
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.ScreenHeader
import com.miqueias.bis.ui.components.SectionTitle
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Análise de vídeo no aparelho. Dois exercícios, três regras de gravação,
 * um botão. O resto fica atrás de toque.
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
    var result by remember { mutableStateOf<VideoAnalysisResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    var showTips by remember { mutableStateOf(false) }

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
        result = null
        error = null
        saved = false
        scope.launch {
            try {
                val analyzer = VideoPoseAnalyzer(context.applicationContext)
                result = analyzer.analyze(selectedExercise, uri) { processed, total ->
                    progress = if (total > 0) processed.toFloat() / total else 0f
                }
            } catch (e: Exception) {
                error = e.message ?: "Não deu para analisar este vídeo."
            } finally {
                analyzing = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenHeader("Análise de vídeo")
                InfoChip(icon = Icons.Filled.Lock, label = "100% no aparelho")
            }
        }

        // Dois exercícios em cartões tocáveis.
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ExercisePickCard(
                    icon = Icons.Filled.FitnessCenter,
                    name = "Desenvolvimento",
                    detail = "com halteres",
                    selected = selectedExercise == AnalyzedExercise.DESENVOLVIMENTO,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedExercise = AnalyzedExercise.DESENVOLVIMENTO
                        result = null; error = null; saved = false
                    }
                )
                ExercisePickCard(
                    icon = Icons.Filled.Accessibility,
                    name = "Agachamento",
                    detail = "goblet",
                    selected = selectedExercise == AnalyzedExercise.GOBLET,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedExercise = AnalyzedExercise.GOBLET
                        result = null; error = null; saved = false
                    }
                )
            }
        }

        // Como gravar: três ícones curtos.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        RecordTip(Icons.Filled.Videocam, "De lado", Modifier.weight(1f))
                        RecordTip(Icons.Filled.Person, "Corpo inteiro", Modifier.weight(1f))
                        RecordTip(Icons.Filled.Timer, "Até 30 s", Modifier.weight(1f))
                    }
                    TextButton(
                        onClick = { showTips = !showTips },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(if (showTips) "Fechar" else "Como gravar bem")
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp).rotate(if (showTips) 90f else 0f)
                        )
                    }
                    AnimatedVisibility(visible = showTips) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Câmera parada, apoiada ou no tripé.", style = MaterialTheme.typography.bodyMedium)
                            Text("Boa luz, fundo livre.", style = MaterialTheme.typography.bodyMedium)
                            Text("Só as repetições, sem sobra no começo.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Escolher e analisar.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { pickVideo.launch("video/*") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (videoUri == null) "Escolher vídeo" else "Trocar vídeo",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                if (videoUri != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            videoLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = { runAnalysis() },
                    enabled = videoUri != null && !analyzing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(
                        if (analyzing) "Analisando ${(progress * 100).toInt()}%"
                        else "Analisar",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                if (analyzing) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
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
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (saved) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salva")
                    } else {
                        Text("Salvar análise")
                    }
                }
            }
        }

        item { SectionTitle("Histórico") }
        if (history.isEmpty()) {
            item {
                Text(
                    "Nenhuma análise ainda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item {
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        history.forEachIndexed { index, savedAnalysis ->
                            if (index > 0) InsetDivider(start = 16)
                            HistoryRow(savedAnalysis) {
                                vm.deleteVideoAnalysis(savedAnalysis.id)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExercisePickCard(
    icon: ImageVector,
    name: String,
    detail: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(icon, accent = selected)
                if (selected) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Escolhido",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecordTip(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
    }
}

@Composable
private fun AnalysisReportCard(report: VideoAnalysisResult) {
    var showDetail by remember { mutableStateOf(false) }
    BisCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(report.exerciseName, style = MaterialTheme.typography.titleMedium)
            if (report.inconclusive) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Inconclusiva",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    report.inconclusiveReason ?: "Não deu para analisar este vídeo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                InfoChip(
                    label = "Corpo em ${report.framesWithPose} de ${report.framesAnalyzed} quadros"
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${report.averageScore}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        " / 100",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(report.verdict, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${report.repCount} repetições",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Nota de cada repetição em chips.
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(report.reps.size) { index ->
                        val rep = report.reps[index]
                        InfoChip(label = "${rep.number} · ${rep.score}")
                    }
                }
                if (report.strengths.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Certo", style = MaterialTheme.typography.titleSmall)
                        report.strengths.forEach { s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                if (report.corrections.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Corrigir", style = MaterialTheme.typography.titleSmall)
                        report.corrections.forEachIndexed { index, c ->
                            Text("${index + 1}. $c", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                TextButton(onClick = { showDetail = !showDetail }) {
                    Text(if (showDetail) "Fechar detalhe" else "Detalhe por repetição")
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp).rotate(if (showDetail) 90f else 0f)
                    )
                }
                AnimatedVisibility(visible = showDetail) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        report.reps.forEach { rep ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Rep ${rep.number}", style = MaterialTheme.typography.titleSmall)
                                    Text("${rep.score}", style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    "Descida ${rep.descentSeconds?.let { "%.1f s".format(it) } ?: "--"}" +
                                        " · Subida %.1f s · Extensão %.0f° · Tronco %.0f°".format(
                                            rep.ascentSeconds,
                                            rep.maxExtensionDegrees,
                                            rep.maxTrunkLeanDegrees
                                        ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                rep.deductions.forEach { d ->
                                    Text(d, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
            Text(
                "Não substitui um profissional. Dor: pare.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HistoryRow(analysis: VideoAnalysisEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(analysis.exerciseName, style = MaterialTheme.typography.titleSmall)
            Text(
                SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR"))
                    .format(Date(analysis.dateEpochMs)) +
                    if (analysis.inconclusive) " · Inconclusiva"
                    else " · ${analysis.repCount} reps · ${analysis.verdict}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!analysis.inconclusive && analysis.averageScore != null) {
            Text(
                "${analysis.averageScore}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Apagar análise",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
