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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miqueias.bis.R
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.IconBadge
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.SectionTitle
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Hoje: sessão do dia, ciclo, números. Pouco texto, um botão. */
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
    val activeRest = session.workoutDay?.let { it.code == "C" && it.week <= 2 } == true

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Logo vetorial próprio. Nunca o ícone adaptativo na interface.
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE6212A)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_anilha_logo),
                        contentDescription = "Anilha",
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Anilha", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Sessão de hoje.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = when (session.kind) {
                                AnilhaCycle.Kind.RUN -> Icons.Filled.DirectionsRun
                                AnilhaCycle.Kind.REST, AnilhaCycle.Kind.BEFORE ->
                                    Icons.Filled.Bedtime
                                else -> Icons.Filled.FitnessCenter
                            },
                            accent = session.kind == AnilhaCycle.Kind.STRENGTH ||
                                session.kind == AnilhaCycle.Kind.RUN ||
                                session.kind == AnilhaCycle.Kind.INAUGURAL
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (session.kind) {
                                    AnilhaCycle.Kind.REST -> "HOJE · DESCANSO"
                                    AnilhaCycle.Kind.INAUGURAL -> "HOJE · INAUGURAL"
                                    AnilhaCycle.Kind.BEFORE -> "AMANHÃ"
                                    AnilhaCycle.Kind.AFTER -> "CICLO FECHADO"
                                    else -> "HOJE · SEMANA $week"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                if (activeRest) "Descanso ativo" else session.title,
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (session.location.isNotBlank()) {
                            InfoChip(
                                icon = Icons.Filled.Place,
                                label = session.location.substringBefore(" ·")
                            )
                        }
                        if (session.subtitle.isNotBlank()) {
                            InfoChip(icon = Icons.Filled.Schedule, label = session.subtitle)
                        }
                        if (activeRest) InfoChip(label = "Sem carga")
                    }
                    when (session.kind) {
                        AnilhaCycle.Kind.STRENGTH, AnilhaCycle.Kind.INAUGURAL -> {
                            Button(
                                onClick = { onOpenRoute(session.route) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (activeRest) "Começar descanso ativo" else "Começar treino")
                            }
                        }
                        AnilhaCycle.Kind.RUN -> {
                            Button(
                                onClick = { onOpenRoute(session.route) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) { Text("Ver corrida") }
                        }
                        AnilhaCycle.Kind.BEFORE, AnilhaCycle.Kind.AFTER -> {
                            OutlinedButton(
                                onClick = { onOpenRoute(session.route) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text(
                                    if (session.kind == AnilhaCycle.Kind.BEFORE) "Ver plano"
                                    else "Ver progresso"
                                )
                            }
                        }
                        AnilhaCycle.Kind.REST -> Unit
                    }
                }
            }
        }

        // Ciclo.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Semana $week de 12",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        InfoChip(label = block.label)
                    }
                    LinearProgressIndicator(
                        progress = { (week / 12f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        "Meta ${AnilhaCycle.GOAL_WEIGHT_LABEL} · 5 km na semana 8",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Números rápidos.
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
                            if (adherence == null) "sessões"
                            else "sessões · $adherence%",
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
                            if (latestWeight == null) "--"
                            else "%.1f kg".format(Locale("pt", "BR"), latestWeight),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            if (latestWeight == null) "registrar peso"
                            else "meta ${AnilhaCycle.GOAL_WEIGHT_LABEL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Saúde.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saúde", style = MaterialTheme.typography.titleMedium)
                    }
                    if (!healthOk) {
                        Text(
                            "Passos, sono e peso do relógio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { onOpenRoute("plano") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Ativar Health Connect") }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HealthNumber(
                                value = snapshot?.stepsToday?.toString() ?: "--",
                                label = "passos",
                                modifier = Modifier.weight(1f)
                            )
                            HealthNumber(
                                value = snapshot?.sleepLastNightMinutes
                                    ?.let { "${it / 60}h${it % 60}" } ?: "--",
                                label = "sono",
                                modifier = Modifier.weight(1f)
                            )
                            HealthNumber(
                                value = snapshot?.avgHeartRateBpm?.let { "$it" } ?: "--",
                                label = "FC média",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Próximas sessões em lista compacta.
        if (nextSessions.isNotEmpty()) {
            item { SectionTitle("A seguir") }
            item {
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        nextSessions.forEachIndexed { index, next ->
                            if (index > 0) InsetDivider(start = 76)
                            val nextRest = next.workoutDay
                                ?.let { it.code == "C" && it.week <= 2 } == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenRoute(next.route) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge(
                                    icon = when {
                                        next.kind == AnilhaCycle.Kind.RUN ->
                                            Icons.Filled.DirectionsRun
                                        nextRest -> Icons.Filled.Bedtime
                                        else -> Icons.Filled.FitnessCenter
                                    }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (nextRest) "Descanso ativo" else next.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        next.date.format(
                                            DateTimeFormatter.ofPattern(
                                                "EEEE, d 'de' MMM", Locale("pt", "BR")
                                            )
                                        ).replaceFirstChar { it.uppercase() } +
                                            if (next.location.isNotBlank())
                                                " · ${next.location.substringBefore(" ·")}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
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
private fun HealthNumber(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, maxLines = 1)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
