package com.miqueias.bis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.miqueias.bis.R
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.theme.HeroGradientBottom
import com.miqueias.bis.ui.theme.HeroGradientTop
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Tela Hoje do Anilha: sessão do dia com um toque para começar.
 * Sábado e descanso mostram descanso — nunca treino fantasma.
 */
@Composable
fun HomeScreen(vm: MainViewModel, onOpenRoute: (String) -> Unit) {
    val today = LocalDate.now()
    val session = AnilhaCycle.sessionFor(today)
    val workouts by vm.workouts.collectAsState()
    val runs by vm.runs.collectAsState()
    val measures by vm.measures.collectAsState()
    val snapshot by vm.healthSnapshot.collectAsState()
    val healthOk by vm.healthPermissionsOk.collectAsState()

    val cycleStartMs = AnilhaCycle.inauguralDate
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val completed = workouts.count { it.finishedAtEpochMs >= cycleStartMs } +
        runs.count { it.dateEpochMs >= cycleStartMs }
    val adherence = vm.adherencePercent(completed)
    val latestWeight = measures.lastOrNull { it.weightKg != null }?.weightKg
    val week = AnilhaCycle.weekOf(today)
    val block = AnilhaCycle.blockOf(today)

    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR")))
        .replaceFirstChar { it.uppercase() }

    val nextSessions = (1..4).map { AnilhaCycle.sessionFor(today.plusDays(it.toLong())) }
        .filter { it.kind != AnilhaCycle.Kind.REST }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Logo vetorial próprio — nunca o ícone adaptativo (mipmap) na interface.
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE6212A)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_anilha_logo),
                        contentDescription = "Anilha",
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Anilha", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        dateLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Sessão de hoje em destaque.
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(listOf(HeroGradientTop, HeroGradientBottom))
                    )
                    .clickable { onOpenRoute(session.route) }
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (session.kind) {
                                AnilhaCycle.Kind.RUN -> Icons.Filled.DirectionsRun
                                AnilhaCycle.Kind.REST, AnilhaCycle.Kind.BEFORE -> Icons.Filled.Bedtime
                                else -> Icons.Filled.FitnessCenter
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (session.kind) {
                                AnilhaCycle.Kind.REST -> "HOJE · DESCANSO"
                                AnilhaCycle.Kind.INAUGURAL -> "HOJE · SESSÃO INAUGURAL"
                                AnilhaCycle.Kind.BEFORE -> "AMANHÃ COMEÇA"
                                AnilhaCycle.Kind.AFTER -> "CICLO CONCLUÍDO"
                                else -> "HOJE · SEMANA $week DE 12 · ${block.label.uppercase(Locale("pt", "BR"))}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        session.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        listOf(session.location, session.subtitle)
                            .filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    if (session.kind == AnilhaCycle.Kind.STRENGTH ||
                        session.kind == AnilhaCycle.Kind.INAUGURAL ||
                        session.kind == AnilhaCycle.Kind.RUN
                    ) {
                        Button(
                            onClick = { onOpenRoute(session.route) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF111114)
                            ),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (session.kind == AnilhaCycle.Kind.RUN) "Ver corrida de hoje"
                                else "Começar treino"
                            )
                        }
                    }
                }
            }
        }

        // Progresso do ciclo.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ciclo de 12 semanas", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Semana $week · ${block.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (week / 12f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        "28/12/2026 a 21/03/2027 · meta ${AnilhaCycle.GOAL_WEIGHT_LABEL} · " +
                            "5 km contínuos na semana 8",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Métricas rápidas.
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BisCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text("$completed", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            if (adherence == null) "sessões no ciclo"
                            else "sessões · $adherence% de aderência",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                BisCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .clickable { onOpenRoute("progresso") }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Scale,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            if (latestWeight == null) "—"
                            else "%.1f kg".format(Locale("pt", "BR"), latestWeight),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            if (latestWeight == null) "toque para registrar o peso"
                            else "meta ${AnilhaCycle.GOAL_WEIGHT_LABEL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Health Connect.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saúde · Health Connect", style = MaterialTheme.typography.titleMedium)
                    }
                    if (!healthOk) {
                        Text(
                            "Permissões pendentes. Ative em Plano → Ajustes e sincronização " +
                                "para passos, sono, frequência e peso do relógio aparecerem aqui.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { onOpenRoute("plano") },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Ativar Health Connect") }
                    } else {
                        Text(
                            "Passos hoje: ${snapshot?.stepsToday ?: "sem dados sincronizados"} · " +
                                "Sono: ${snapshot?.sleepLastNightMinutes?.let { "${it / 60}h${it % 60}min" } ?: "sem dados"} · " +
                                "FC média: ${snapshot?.avgHeartRateBpm?.let { "$it bpm" } ?: "sem dados"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Treinos no Health Connect (7 dias): " +
                                "${snapshot?.exerciseSessionsLast7Days ?: "sem dados sincronizados"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Próximas sessões.
        if (nextSessions.isNotEmpty()) {
            item {
                Text("Próximas sessões", style = MaterialTheme.typography.titleMedium)
            }
            items(nextSessions, key = { it.date.toString() }) { next ->
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .clickable { onOpenRoute(next.route) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (next.kind == AnilhaCycle.Kind.RUN)
                                Icons.Filled.DirectionsRun else Icons.Filled.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(next.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                next.date.format(
                                    DateTimeFormatter.ofPattern("EEEE, d 'de' MMM", Locale("pt", "BR"))
                                ).replaceFirstChar { it.uppercase() } +
                                    if (next.location.isNotBlank()) " · ${next.location}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
