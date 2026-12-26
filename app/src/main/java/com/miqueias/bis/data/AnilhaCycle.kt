package com.miqueias.bis.data

import com.miqueias.bis.model.Block
import com.miqueias.bis.model.RunSession
import com.miqueias.bis.model.WorkoutDay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Calendário do ciclo Anilha: sessão inaugural em 27/12/2026, 12 semanas de
 * 28/12/2026 (segunda) a 21/03/2027 (domingo). Sábado é sempre descanso.
 * Usado pelas telas e pelos widgets para nunca divergirem.
 */
object AnilhaCycle {
    val inauguralDate: LocalDate = LocalDate.of(2026, 12, 27)
    val startDate: LocalDate = LocalDate.of(2026, 12, 28)
    val endDate: LocalDate = LocalDate.of(2027, 3, 21)

    const val START_WEIGHT_KG = 85.0
    const val GOAL_WEIGHT_LABEL = "79–81 kg"
    const val ADHERENCE_GOAL = 85

    enum class Kind { INAUGURAL, STRENGTH, RUN, REST, BEFORE, AFTER }

    data class DaySession(
        val date: LocalDate,
        val kind: Kind,
        val title: String,
        val subtitle: String,
        val location: String,
        val route: String,
        val week: Int,
        val workoutDay: WorkoutDay? = null,
        val run: RunSession? = null
    )

    fun weekOf(date: LocalDate): Int {
        if (date.isBefore(startDate)) return 1
        val weeks = ChronoUnit.WEEKS.between(startDate, date).toInt() + 1
        return weeks.coerceIn(1, 12)
    }

    fun blockOf(date: LocalDate): Block = Block.of(weekOf(date))

    fun sessionFor(date: LocalDate): DaySession {
        val week = weekOf(date)
        return when {
            date == inauguralDate -> DaySession(
                date = date, kind = Kind.INAUGURAL,
                title = PlanData.inauguralDay.title,
                subtitle = "Linha de base + força leve + 20 min na beira-rio",
                location = PlanData.inauguralDay.location,
                route = "treino/${PlanData.inauguralDay.id}",
                week = 0, workoutDay = PlanData.inauguralDay
            )
            date.isBefore(inauguralDate) -> DaySession(
                date = date, kind = Kind.BEFORE,
                title = "O ciclo começa amanhã",
                subtitle = "Sessão inaugural domingo, 27/12, no fim da tarde",
                location = "Casa + beira-rio", route = "plano", week = 1
            )
            date.isAfter(endDate) -> DaySession(
                date = date, kind = Kind.AFTER,
                title = "Ciclo concluído",
                subtitle = "12 semanas fechadas. Hora de decidir o próximo ciclo.",
                location = "", route = "progresso", week = 12
            )
            date.dayOfWeek == DayOfWeek.SATURDAY -> DaySession(
                date = date, kind = Kind.REST,
                title = "Descanso",
                subtitle = "Sábado fora do plano. Recuperação também é treino.",
                location = "", route = "plano", week = week
            )
            date.dayOfWeek == DayOfWeek.TUESDAY || date.dayOfWeek == DayOfWeek.SUNDAY -> {
                val run = PlanData.runSessions(week)
                    .first { it.weekdayLabel == if (date.dayOfWeek == DayOfWeek.TUESDAY) "Ter" else "Dom" }
                DaySession(
                    date = date, kind = Kind.RUN,
                    title = "${run.title} · ${run.minutes} min",
                    subtitle = run.structure,
                    location = run.location, route = "corrida", week = week, run = run
                )
            }
            else -> {
                val day = PlanData.todayWorkout(week, date.dayOfWeek.value)
                if (day == null) {
                    DaySession(
                        date = date, kind = Kind.REST, title = "Descanso",
                        subtitle = "Sem sessão planejada hoje.", location = "",
                        route = "plano", week = week
                    )
                } else {
                    DaySession(
                        date = date, kind = Kind.STRENGTH,
                        title = day.title,
                        subtitle = "Semana $week de 12 · ${Block.of(week).label} · ${day.durationLabel}",
                        location = day.location, route = "treino/${day.id}",
                        week = week, workoutDay = day
                    )
                }
            }
        }
    }

    /** Próxima corrida a partir de [from] (inclui hoje). */
    fun nextRun(from: LocalDate = LocalDate.now()): DaySession? {
        var date = from
        repeat(14) {
            val session = sessionFor(date)
            if (session.kind == Kind.RUN) return session
            date = date.plusDays(1)
        }
        return null
    }

    /** Sessões planejadas de 27/12 até [until] (inclusive), sem sábados. */
    fun plannedCountUntil(until: LocalDate): Int {
        if (until.isBefore(inauguralDate)) return 0
        var count = 0
        var date = inauguralDate
        val limit = if (until.isAfter(endDate)) endDate else until
        while (!date.isAfter(limit)) {
            val kind = sessionFor(date).kind
            if (kind == Kind.INAUGURAL || kind == Kind.STRENGTH || kind == Kind.RUN) count++
            date = date.plusDays(1)
        }
        return count
    }

    /** Datas das sessões planejadas da semana [week] (segunda a domingo). */
    fun weekDates(week: Int): List<LocalDate> {
        val monday = startDate.plusWeeks((week.coerceIn(1, 12) - 1).toLong())
        return (0..6).map { monday.plusDays(it.toLong()) }
    }
}
