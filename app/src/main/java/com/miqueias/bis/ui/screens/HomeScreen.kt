package com.miqueias.bis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miqueias.bis.model.WorkoutDay
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.theme.HeroGradientBottom
import com.miqueias.bis.ui.theme.HeroGradientTop
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val WeekdayLabels = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: MainViewModel, onStartWorkout: (String) -> Unit) {
    val week = vm.currentWeek()
    val today = vm.todayWorkout()
    val next = vm.nextWorkout()
    val workouts by vm.workouts.collectAsState()
    val active by vm.activeWorkout.collectAsState()
    val weekPlan = vm.plan.first { it.week == week }
    val heroDay: WorkoutDay? = today ?: next

    val now = LocalDate.now()
    val dateLabel = now.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR")))
        .replaceFirstChar { it.uppercase() }
    val monday = now.minusDays((now.dayOfWeek.value - 1).toLong())
    val startOfWeekMs = monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val thisWeekCount = workouts.count { it.startedAtEpochMs >= startOfWeekMs }
    val completedWeeks = workouts.map { it.week }.toSet()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(dateLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Semana $week", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        weekPlan.blockName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "$thisWeekCount nesta semana",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
        // Faixa da semana: Seg..Dom com o dia atual circulado em vermelho.
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (0..6).forEach { offset ->
                    val date = monday.plusDays(offset.toLong())
                    val isToday = date == now
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            WeekdayLabels[offset],
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isToday) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .then(
                                    if (isToday) Modifier.border(
                                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                        CircleShape
                                    ) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${date.dayOfMonth}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isToday) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (today == null) {
            item {
                Text(
                    "Hoje é dia de descanso — o próximo treino é ${next?.weekdayLabel ?: ""}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Treino em andamento (só aparece quando há uma sessão aberta).
        active?.let { current ->
            val doneSets = current.sets.values.flatten().count { it.done }
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Treino ${current.day.code} em andamento",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "$doneSets séries registradas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onStartWorkout(current.day.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Continuar treino",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
        // Card grande do treino (de hoje, ou o próximo).
        heroDay?.let { day ->
            item {
                HeroWorkoutCard(
                    day = day,
                    isToday = today != null,
                    muscleChips = heroMuscles(vm, day),
                    onStart = { onStartWorkout(day.id) },
                    onView = { onStartWorkout(day.id) }
                )
            }
        }
        // Card "Nesta semana".
        item {
            val firstPlanned = weekPlan.days.first().exercises.first()
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Nesta semana",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${firstPlanned.sets} séries de ${firstPlanned.reps} reps",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${firstPlanned.restSeconds} s", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(weekPlan.goal, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..12).forEach { w ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            w in completedWeeks -> MaterialTheme.colorScheme.primary
                                            w == week -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Semana $week de 12",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Text(
                "Regra de progressão: quando fizer todas as séries e repetições com 1–2 de reserva, " +
                    "aumente um pouco a carga no próximo treino e anote a carga real que usou. " +
                    "Nunca treine o mesmo grupo com intensidade sem 48 h de intervalo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/** Grupos musculares do treino, a partir dos exercícios (sem inventar nada). */
private fun heroMuscles(vm: MainViewModel, day: WorkoutDay): List<String> {
    val muscles = linkedSetOf<String>()
    day.exercises.forEach { planned ->
        vm.exerciseDef(planned.exerciseId).muscle.split("/").forEach { part ->
            muscles += part.trim()
        }
    }
    return muscles.take(4)
}

/** Duração estimada: aquecimento + séries (40 s de execução + descanso) + volta à calma. */
private fun estimatedMinutes(day: WorkoutDay): Int {
    val workSeconds = day.exercises.sumOf { it.sets * (40 + it.restSeconds) }
    val total = 5 * 60 + 5 * 60 + workSeconds + if (day.finisher != null) 3 * 60 else 0
    return (total / 60.0).roundToInt()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroWorkoutCard(
    day: WorkoutDay,
    isToday: Boolean,
    muscleChips: List<String>,
    onStart: () -> Unit,
    onView: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(HeroGradientTop, HeroGradientBottom)))
    ) {
        Text(
            day.code,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 200.sp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp)
        )
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                if (isToday) "Treino de hoje" else "Próximo treino",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Treino ${day.code}", style = MaterialTheme.typography.displayLarge, color = Color.White)
            Text(day.focus, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                muscleChips.forEach { chip ->
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.22f)) {
                        Text(
                            chip,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${day.exercises.size} exercícios", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("~${estimatedMinutes(day)} min", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    val first = day.exercises.first()
                    Text("${first.sets} × ${first.reps}", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Iniciar treino", style = MaterialTheme.typography.titleMedium)
                }
                Button(
                    onClick = onView,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Ver treino", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
