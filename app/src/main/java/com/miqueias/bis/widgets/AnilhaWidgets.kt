package com.miqueias.bis.widgets

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.miqueias.bis.MainActivity
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.local.AppDatabase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Widgets da tela inicial do Anilha (Glance).
 * Preto, branco e vermelho do ícone; toque abre direto na tela certa.
 * Sábado e descanso mostram descanso — nunca treino fantasma.
 */
object AnilhaWidgets {
    val RouteKey = ActionParameters.Key<String>("anilha_route")

    suspend fun refresh(context: Context) {
        runCatching { HojeWidget().updateAll(context) }
        runCatching { SequenciaWidget().updateAll(context) }
        runCatching { PesoWidget().updateAll(context) }
        runCatching { CorridaWidget().updateAll(context) }
    }
}

private val WidgetBg = ColorProvider(androidx.compose.ui.graphics.Color(0xFF111114))
private val WidgetText = ColorProvider(androidx.compose.ui.graphics.Color(0xFFFFFFFF))
private val WidgetMuted = ColorProvider(androidx.compose.ui.graphics.Color(0xFFC9C0C2))
private val WidgetRed = ColorProvider(androidx.compose.ui.graphics.Color(0xFFFF6B61))

private data class WidgetData(
    val completed: Int,
    val adherence: Int?,
    val latestWeightKg: Double?,
    val totalRunKm: Double
)

private suspend fun loadWidgetData(context: Context): WidgetData {
    val db = Room.databaseBuilder(context, AppDatabase::class.java, "bis.db")
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
        .build()
    return try {
        val workouts = db.workoutLogDao().allWorkoutsSync()
        val runs = db.runLogDao().allSync()
        val measures = db.bodyMeasureDao().allSync()
        val cycleStartMs = AnilhaCycle.inauguralDate
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val completed = workouts.count { it.finishedAtEpochMs >= cycleStartMs } +
            runs.count { it.dateEpochMs >= cycleStartMs }
        val planned = AnilhaCycle.plannedCountUntil(LocalDate.now())
        WidgetData(
            completed = completed,
            adherence = if (planned == 0) null else (completed * 100 / planned).coerceAtMost(100),
            latestWeightKg = measures.lastOrNull { it.weightKg != null }?.weightKg,
            totalRunKm = runs.sumOf { it.distanceKm ?: 0.0 }
        )
    } catch (_: Exception) {
        WidgetData(0, null, null, 0.0)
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
        provideContent {
            WidgetShell(route = session.route) {
                WidgetLabel("Hoje · $weekday")
                WidgetTitle(session.title)
                WidgetSub(
                    listOf(session.location, session.subtitle)
                        .filter { it.isNotBlank() }.joinToString(" · ")
                )
            }
        }
    }
}

class SequenciaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            WidgetShell(route = "progresso") {
                WidgetLabel("Sequência")
                WidgetTitle("${data.completed} sessões", size = 20)
                WidgetSub(
                    if (data.adherence == null) "Meta ≥ ${AnilhaCycle.ADHERENCE_GOAL}%"
                    else "Aderência do ciclo: ${data.adherence}% · meta ≥ ${AnilhaCycle.ADHERENCE_GOAL}%"
                )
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
                    WidgetSub("Meta ${AnilhaCycle.GOAL_WEIGHT_LABEL} · toque para registrar")
                } else {
                    val delta = data.latestWeightKg - AnilhaCycle.START_WEIGHT_KG
                    WidgetTitle("%.1f kg".format(Locale("pt", "BR"), data.latestWeightKg), size = 20)
                    WidgetSub(
                        "%+.1f kg no ciclo · meta %s".format(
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
                    WidgetSub("Teste de 5 km fechado. Veja o progresso.")
                } else {
                    val run = next.run
                    val dayLabel = next.date
                        .format(DateTimeFormatter.ofPattern("EEEE", Locale("pt", "BR")))
                        .replaceFirstChar { it.uppercase() }
                    WidgetLabel("$dayLabel · ${run.location.substringBefore(" ·")}")
                    WidgetTitle("${run.title} · ${run.minutes} min")
                    WidgetSub(
                        "${run.structure} · ${run.distanceLabel}" +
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

class PesoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PesoWidget()
}

class CorridaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CorridaWidget()
}
