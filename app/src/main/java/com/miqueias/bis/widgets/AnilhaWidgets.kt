package com.miqueias.bis.widgets

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.miqueias.bis.MainActivity
import com.miqueias.bis.R
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.local.AppDatabase
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Widgets da tela inicial. Preto, branco e vermelho. Toque abre a tela certa.
 * Sequência em estilo streak: chama, número grande e bolinhas da semana.
 * Sábado é descanso e não quebra a sequência.
 */
object AnilhaWidgets {
    val RouteKey = ActionParameters.Key<String>("anilha_route")

    suspend fun refresh(context: Context) {
        runCatching { HojeWidget().updateAll(context) }
        runCatching { SequenciaWidget().updateAll(context) }
        runCatching { SequenciaLargaWidget().updateAll(context) }
        runCatching { PesoWidget().updateAll(context) }
        runCatching { CorridaWidget().updateAll(context) }
    }
}

private val WidgetBg = ColorProvider(Color(0xFF111114))
private val WidgetText = ColorProvider(Color.White)
private val WidgetMuted = ColorProvider(Color(0xFFC9C0C2))
private val WidgetRed = ColorProvider(Color(0xFFFF6B61))
private val WidgetRedSolid = ColorProvider(Color(0xFFD81E26))
private val WidgetDotOff = ColorProvider(Color(0xFF2B2B30))
private val WidgetDotMissed = ColorProvider(Color(0xFF4A2A2D))

private enum class DotState { DONE, TODAY, MISSED, FUTURE, REST }

private data class DayDot(val label: String, val state: DotState, val isToday: Boolean)

private data class WidgetData(
    val completed: Int,
    val adherence: Int?,
    val latestWeightKg: Double?,
    val totalRunKm: Double,
    val streak: Int,
    val weekDots: List<DayDot>
)

private fun LocalDate.isPlanned(): Boolean =
    AnilhaCycle.sessionFor(this).kind in setOf(
        AnilhaCycle.Kind.INAUGURAL,
        AnilhaCycle.Kind.STRENGTH,
        AnilhaCycle.Kind.RUN
    )

private suspend fun loadWidgetData(context: Context): WidgetData {
    val db = Room.databaseBuilder(context, AppDatabase::class.java, "bis.db")
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
        .build()
    return try {
        val workouts = db.workoutLogDao().allWorkoutsSync()
        val runs = db.runLogDao().allSync()
        val measures = db.bodyMeasureDao().allSync()
        val zone = ZoneId.systemDefault()
        val cycleStartMs = AnilhaCycle.inauguralDate
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val completed = workouts.count { it.finishedAtEpochMs >= cycleStartMs } +
            runs.count { it.dateEpochMs >= cycleStartMs }
        val planned = AnilhaCycle.plannedCountUntil(LocalDate.now())

        // Datas com sessão feita, só dados reais do Room.
        val doneDates: Set<LocalDate> =
            (workouts.map { it.finishedAtEpochMs } + runs.map { it.dateEpochMs })
                .filter { it >= cycleStartMs }
                .map { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
                .toSet()

        // Sequência: sessões planejadas seguidas feitas, de hoje para trás.
        // Hoje ainda pendente não quebra. Sábado não conta.
        val today = LocalDate.now()
        var streak = 0
        var cursor = today
        while (!cursor.isBefore(AnilhaCycle.inauguralDate)) {
            if (cursor.isPlanned()) {
                when {
                    cursor in doneDates -> streak++
                    cursor == today -> Unit // ainda dá tempo hoje
                    else -> break
                }
            }
            cursor = cursor.minusDays(1)
        }

        // Bolinhas de segunda a domingo da semana atual.
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val labels = listOf("S", "T", "Q", "Q", "S", "S", "D")
        val weekDots = (0..6).map { offset ->
            val date = monday.plusDays(offset.toLong())
            val state = when {
                date.dayOfWeek == DayOfWeek.SATURDAY -> DotState.REST
                date in doneDates -> DotState.DONE
                date == today && date.isPlanned() -> DotState.TODAY
                date.isBefore(today) && date.isPlanned() -> DotState.MISSED
                else -> DotState.FUTURE
            }
            DayDot(labels[offset], state, isToday = date == today)
        }

        WidgetData(
            completed = completed,
            adherence = if (planned == 0) null
            else (completed * 100 / planned).coerceAtMost(100),
            latestWeightKg = measures.lastOrNull { it.weightKg != null }?.weightKg,
            totalRunKm = runs.sumOf { it.distanceKm ?: 0.0 },
            streak = streak,
            weekDots = weekDots
        )
    } catch (_: Exception) {
        WidgetData(0, null, null, 0.0, 0, emptyList())
    } finally {
        db.close()
    }
}

@Composable
private fun WidgetShell(route: String, content: @Composable () -> Unit) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetBg)
            .cornerRadius(16.dp)
            .clickable(
                actionStartActivity(
                    Intent(LocalContext.current, MainActivity::class.java),
                    actionParametersOf(AnilhaWidgets.RouteKey to route)
                )
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

@Composable
private fun WidgetLabel(text: String) {
    Text(
        text = text.uppercase(Locale("pt", "BR")),
        style = TextStyle(color = WidgetRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    )
    Spacer(modifier = GlanceModifier.height(4.dp))
}

@Composable
private fun WidgetTitle(text: String, size: Int = 18) {
    Text(
        text = text,
        style = TextStyle(color = WidgetText, fontSize = size.sp, fontWeight = FontWeight.Bold),
        maxLines = 2
    )
}

@Composable
private fun WidgetSub(text: String) {
    Spacer(modifier = GlanceModifier.height(4.dp))
    Text(
        text = text,
        style = TextStyle(color = WidgetMuted, fontSize = 13.sp),
        maxLines = 2
    )
}

class HojeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val session = AnilhaCycle.sessionFor(LocalDate.now())
        val weekday = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE", Locale("pt", "BR")))
            .replaceFirstChar { it.uppercase() }
        val activeRest = session.workoutDay?.let { it.code == "C" && it.week <= 2 } == true
        provideContent {
            WidgetShell(route = session.route) {
                WidgetLabel("Hoje · $weekday")
                WidgetTitle(if (activeRest) "Descanso ativo" else session.title)
                WidgetSub(
                    listOf(session.location, session.subtitle)
                        .filter { it.isNotBlank() }.joinToString(" · ")
                )
            }
        }
    }
}

/** Bolinha do dia: feita em vermelho com visto, hoje em branco, sábado neutro. */
@Composable
private fun WeekDot(dot: DayDot, size: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = GlanceModifier
                .width(size.dp)
                .height(size.dp)
                .cornerRadius((size / 2).dp)
                .background(
                    when (dot.state) {
                        DotState.DONE -> WidgetRedSolid
                        DotState.TODAY -> WidgetText
                        DotState.MISSED -> WidgetDotMissed
                        DotState.FUTURE, DotState.REST -> WidgetDotOff
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (dot.state == DotState.DONE) {
                Text(
                    text = "✓",
                    style = TextStyle(
                        color = WidgetText,
                        fontSize = (size * 2 / 3).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = dot.label,
            style = TextStyle(
                color = when {
                    dot.isToday -> WidgetRed
                    dot.state == DotState.REST -> WidgetMuted
                    else -> WidgetText
                },
                fontSize = 11.sp,
                fontWeight = if (dot.isToday) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun StreakContent(data: WidgetData, wide: Boolean) {
    val flameSize = if (wide) 56 else 44
    if (wide) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = GlanceModifier
                        .width(flameSize.dp)
                        .height(flameSize.dp)
                        .cornerRadius((flameSize / 2).dp)
                        .background(WidgetRedSolid),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_flame),
                        contentDescription = "Sequência",
                        modifier = GlanceModifier.width(32.dp).height(32.dp)
                    )
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "${data.streak}",
                    style = TextStyle(
                        color = WidgetText, fontSize = 40.sp, fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = when (data.streak) {
                        0 -> "Comece hoje"
                        1 -> "sessão seguida"
                        else -> "sessões seguidas"
                    },
                    style = TextStyle(color = WidgetMuted, fontSize = 12.sp)
                )
            }
            Spacer(modifier = GlanceModifier.width(24.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                WidgetLabel("Sequência")
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    data.weekDots.forEach { dot ->
                        Box(modifier = GlanceModifier.defaultWeight()) {
                            WeekDot(dot, size = 28)
                        }
                    }
                }
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = if (data.adherence == null) "Meta ${AnilhaCycle.ADHERENCE_GOAL}%"
                    else "Aderência ${data.adherence}% · meta ${AnilhaCycle.ADHERENCE_GOAL}%",
                    style = TextStyle(color = WidgetMuted, fontSize = 13.sp)
                )
            }
        }
    } else {
        Column(modifier = GlanceModifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = GlanceModifier
                        .width(flameSize.dp)
                        .height(flameSize.dp)
                        .cornerRadius((flameSize / 2).dp)
                        .background(WidgetRedSolid),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_flame),
                        contentDescription = "Sequência",
                        modifier = GlanceModifier.width(26.dp).height(26.dp)
                    )
                }
                Spacer(modifier = GlanceModifier.width(12.dp))
                Column {
                    Text(
                        text = "${data.streak}",
                        style = TextStyle(
                            color = WidgetText, fontSize = 36.sp, fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = when (data.streak) {
                            0 -> "Comece hoje"
                            1 -> "sessão seguida"
                            else -> "sessões seguidas"
                        },
                        style = TextStyle(color = WidgetMuted, fontSize = 12.sp)
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(12.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                data.weekDots.forEach { dot ->
                    Box(modifier = GlanceModifier.defaultWeight()) {
                        WeekDot(dot, size = 20)
                    }
                }
            }
        }
    }
}

class SequenciaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            WidgetShell(route = "progresso") {
                StreakContent(data, wide = false)
            }
        }
    }
}

class SequenciaLargaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            WidgetShell(route = "progresso") {
                StreakContent(data, wide = true)
            }
        }
    }
}

class PesoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            WidgetShell(route = "progresso") {
                WidgetLabel("Peso")
                if (data.latestWeightKg == null) {
                    WidgetTitle("Registrar peso", size = 20)
                    WidgetSub("Meta ${AnilhaCycle.GOAL_WEIGHT_LABEL}")
                } else {
                    val delta = data.latestWeightKg - AnilhaCycle.START_WEIGHT_KG
                    WidgetTitle(
                        "%.1f kg".format(Locale("pt", "BR"), data.latestWeightKg), size = 20
                    )
                    WidgetSub(
                        "%+.1f kg · meta %s".format(
                            Locale("pt", "BR"), delta, AnilhaCycle.GOAL_WEIGHT_LABEL
                        )
                    )
                }
            }
        }
    }
}

class CorridaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val next = AnilhaCycle.nextRun()
        val data = loadWidgetData(context)
        provideContent {
            WidgetShell(route = "corrida") {
                if (next?.run == null) {
                    WidgetLabel("Corrida")
                    WidgetTitle("Ciclo concluído")
                    WidgetSub("Veja o progresso.")
                } else {
                    val run = next.run
                    val dayLabel = next.date
                        .format(DateTimeFormatter.ofPattern("EEEE", Locale("pt", "BR")))
                        .replaceFirstChar { it.uppercase() }
                    WidgetLabel("$dayLabel · ${run.location.substringBefore(" ·")}")
                    WidgetTitle("${run.title} · ${run.minutes} min")
                    WidgetSub(
                        run.structure +
                            if (data.totalRunKm > 0) " · %.1f km no ciclo".format(
                                Locale("pt", "BR"), data.totalRunKm
                            ) else ""
                    )
                }
            }
        }
    }
}

class HojeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HojeWidget()
}

class SequenciaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SequenciaWidget()
}

class SequenciaLargaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SequenciaLargaWidget()
}

class PesoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PesoWidget()
}

class CorridaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CorridaWidget()
}
