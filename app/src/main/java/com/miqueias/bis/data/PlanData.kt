package com.miqueias.bis.data

import com.miqueias.bis.model.Block
import com.miqueias.bis.model.ExerciseDef
import com.miqueias.bis.model.PlannedExercise
import com.miqueias.bis.model.WeekPlan
import com.miqueias.bis.model.WorkoutDay

/** Catálogo de exercícios — só halteres e peso do corpo. */
object ExerciseCatalog {
    val all: List<ExerciseDef> = listOf(
        ExerciseDef("supino-halteres", "Supino com halteres", "Peito",
            "Cotovelos a ~45° do tronco; desça devagar e empurre sem travar os cotovelos no final.",
            "Flexão de braço (joelhos no chão, se precisar)"),
        ExerciseDef("supino-inclinado", "Supino inclinado com halteres", "Peito",
            "Banco levemente inclinado; foque em sentir o peito, não em balançar os halteres.",
            "Flexão com os pés elevados num degrau baixo"),
        ExerciseDef("crucifixo", "Crucifixo com halteres", "Peito",
            "Cotovelos levemente dobrados o tempo todo; abra até sentir alongar, sem forçar o ombro.",
            "Flexão com as mãos mais afastadas"),
        ExerciseDef("flexao", "Flexão de braço", "Peito",
            "Corpo reto da cabeça aos calcanhares; desça o peito até quase tocar o chão.",
            "Flexão com joelhos no chão"),
        ExerciseDef("desenvolvimento", "Desenvolvimento com halteres", "Ombros",
            "Empurre para cima sem arquear a lombar; não deixe os halteres baterem no topo.",
            "Elevação lateral (carga leve)"),
        ExerciseDef("elevacao-lateral", "Elevação lateral", "Ombros",
            "Suba até a altura dos ombros, cotovelos levemente dobrados; desça devagar.",
            "Elevação frontal alternada"),
        ExerciseDef("elevacao-frontal", "Elevação frontal alternada", "Ombros",
            "Suba um braço de cada vez até a altura dos olhos; não balance o tronco.",
            "Elevação lateral"),
        ExerciseDef("triceps-testa", "Tríceps testa com halteres", "Tríceps",
            "Cotovelos apontados para cima e parados; desça o halter atrás da cabeça com controle.",
            "Mergulho no banco (apoio)"),
        ExerciseDef("triceps-coice", "Tríceps coice", "Tríceps",
            "Tronco inclinado, cotovelo alto e parado; estenda só o antebraço.",
            "Tríceps testa (carga leve)"),
        ExerciseDef("mergulho-banco", "Mergulho no banco", "Tríceps",
            "Mãos no banco atrás de você, cotovelos para trás; desça até ~90°.",
            "Tríceps coice"),
        ExerciseDef("remada-curvada", "Remada curvada com halteres", "Costas",
            "Coluna neutra, joelhos levemente dobrados; puxe o cotovelo para o quadril.",
            "Remada unilateral (serrote)"),
        ExerciseDef("remada-serrote", "Remada unilateral (serrote)", "Costas",
            "Apoie uma mão e um joelho no banco; puxe o halter até a cintura sem girar o tronco.",
            "Remada curvada com os dois halteres"),
        ExerciseDef("pullover", "Pullover com halter", "Costas / Peito",
            "Deitado no banco, segure um halter com as duas mãos; desça atrás da cabeça com cotovelos levemente dobrados.",
            "Remada curvada"),
        ExerciseDef("rosca-direta", "Rosca direta com halteres", "Bíceps",
            "Cotovelos colados ao corpo; suba sem balançar e desça devagar.",
            "Rosca martelo"),
        ExerciseDef("rosca-martelo", "Rosca martelo", "Bíceps",
            "Palmas voltadas para dentro o tempo todo; movimento lento na descida.",
            "Rosca direta"),
        ExerciseDef("rosca-concentrada", "Rosca concentrada", "Bíceps",
            "Sentado, cotovelo apoiado na coxa; concentre na contração no topo.",
            "Rosca martelo"),
        ExerciseDef("goblet", "Agachamento goblet", "Pernas",
            "Segure um halter junto ao peito; agache empurrando os joelhos para fora, peito aberto.",
            "Agachamento livre (só peso do corpo)"),
        ExerciseDef("afundo", "Afundo com halteres", "Pernas",
            "Passo longo, tronco ereto; o joelho da frente não passa muito da ponta do pé.",
            "Afundo parado (sem andar)"),
        ExerciseDef("stiff", "Stiff com halteres", "Pernas / Posterior",
            "Joelhos levemente dobrados, quadril para trás; desça até sentir alongar o posterior.",
            "Elevação pélvica"),
        ExerciseDef("bulgaro", "Agachamento búlgaro", "Pernas",
            "Pé de trás apoiado num banco baixo; desça devagar, tronco levemente inclinado.",
            "Afundo parado"),
        ExerciseDef("panturrilha", "Panturrilha em pé com halteres", "Pernas",
            "Suba na ponta dos pés, segure 1 s no topo e desça devagar.",
            "Panturrilha sem carga, num degrau"),
        ExerciseDef("elevacao-pelvica", "Elevação pélvica com halter", "Pernas / Glúteos",
            "Costas apoiadas no chão, halter no quadril; suba apertando os glúteos no topo.",
            "Elevação pélvica sem carga"),
        ExerciseDef("prancha", "Prancha", "Core",
            "Antebraços no chão, corpo reto; respire sem deixar o quadril cair.",
            "Prancha com joelhos no chão"),
        ExerciseDef("abdominal-halter", "Abdominal com halter", "Core",
            "Segure um halter leve junto ao peito; suba o tronco com controle, sem puxar o pescoço.",
            "Abdominal sem carga"),
        ExerciseDef("russian-twist", "Russian twist com halter", "Core",
            "Sentado, joelhos dobrados; gire o tronco para os lados segurando o halter.",
            "Prancha lateral (segundos por lado)"),
        ExerciseDef("dead-bug", "Dead bug", "Core",
            "Deitado, braços e pernas para cima; estenda braço e perna opostos sem arquear a lombar.",
            "Prancha"),
        ExerciseDef("polichinelo", "Polichinelo", "Resistência",
            "Ritmo constante, joelhos levemente dobrados ao pousar.",
            "Marcha estacionária rápida"),
        ExerciseDef("corrida-estacionaria", "Corrida estacionária", "Resistência",
            "Joelhos altos, braços acompanhando; mantenha o ritmo por todo o intervalo.",
            "Marcha estacionária"),
        ExerciseDef("mountain-climber", "Mountain climber", "Resistência / Core",
            "Posição de prancha; leve os joelhos ao peito alternando, sem subir o quadril.",
            "Marcha estacionária rápida")
    )

    fun byId(id: String): ExerciseDef = all.first { it.id == id }
}

/**
 * Plano de 12 semanas, 4 treinos/semana (seg, ter, qui, sex — sem sábado).
 * A: Peito/Ombro/Tríceps · B: Costas/Bíceps · C: Pernas/Core · D: Corpo inteiro + resistência.
 * Progressão: semanas 1–4 base, 5–8 progressão (mais uma série nos principais),
 * 9–11 intensidade (PSE 8, mais séries), 12 deload (volume reduzido ~40%).
 * Mesmo grupo muscular só volta com intensidade após 48 h.
 */
object PlanData {
    fun buildPlan(): List<WeekPlan> = (1..12).map { week ->
        val block = Block.of(week)
        val (sets, reps, rpe, rest) = when (block) {
            Block.BASE -> Quad(3, "10–12", "PSE 7", 75)
            Block.PROGRESSAO -> Quad(4, "8–12", "PSE 7–8", 90)
            Block.INTENSIDADE -> Quad(4, "8–10", "PSE 8", 90)
            Block.DELOAD -> Quad(2, "10–12", "PSE 6", 60)
        }
        val goal = when (block) {
            Block.BASE -> "Aprender o gesto, criar rotina e base de força. Foque na técnica."
            Block.PROGRESSAO -> "Progredir: quando fizer todas as reps com folga (2 de reserva), suba a carga no próximo treino."
            Block.INTENSIDADE -> "Semana de maior esforço (PSE 8). Durma e coma bem para recuperar."
            Block.DELOAD -> "Semana leve para recuperar. Não force: o corpo consolida o ganho aqui."
        }
        WeekPlan(
            week = week,
            block = block.label,
            blockName = block.label,
            goal = goal,
            days = listOf(
                day(week, "A", "Seg", "Peito, ombros e tríceps",
                    listOf("supino-halteres", "supino-inclinado", "desenvolvimento", "elevacao-lateral", "triceps-testa"),
                    sets, reps, rpe, rest, block),
                day(week, "B", "Ter", "Costas e bíceps",
                    listOf("remada-curvada", "remada-serrote", "pullover", "rosca-direta", "rosca-martelo"),
                    sets, reps, rpe, rest, block),
                day(week, "C", "Qui", "Pernas e core",
                    listOf("goblet", "afundo", "stiff", "panturrilha", "prancha"),
                    sets, reps, rpe, rest, block),
                day(week, "D", "Sex", "Corpo inteiro + resistência",
                    listOf("flexao", "remada-serrote", "goblet", "desenvolvimento", "russian-twist"),
                    sets, reps, rpe, rest, block, isFullBody = true)
            )
        )
    }

    private data class Quad(val sets: Int, val reps: String, val rpe: String, val rest: Int)

    private fun day(
        week: Int, code: String, weekday: String, focus: String,
        exerciseIds: List<String>, sets: Int, reps: String, rpe: String, rest: Int,
        block: Block, isFullBody: Boolean = false
    ): WorkoutDay {
        val exercises = exerciseIds.map { id ->
            val isCore = id in listOf("prancha", "russian-twist")
            PlannedExercise(
                exerciseId = id,
                sets = if (isCore) maxOf(2, sets - 1) else sets,
                reps = if (id == "prancha") "30–45 s" else reps,
                rpe = rpe,
                restSeconds = rest
            )
        }
        return WorkoutDay(
            id = "S${week}$code",
            week = week,
            code = code,
            weekdayLabel = weekday,
            title = "Treino $code — $focus",
            focus = focus,
            warmup = listOf(
                "5 min de marcha/corrida estacionária leve",
                "Mobilidade de ombros e quadril (10 repetições cada)",
                "1 série leve do primeiro exercício (metade da carga habitual)"
            ),
            exercises = exercises,
            cooldown = listOf(
                "Alongamento leve de 3–5 min (peito, costas, pernas)",
                "Respiração calma por 1 min"
            ),
            finisher = when {
                block == Block.DELOAD -> null
                isFullBody -> "Resistência: 3 rodadas de 40 s de polichinelo + 40 s de corrida estacionária, descanso de 60 s entre rodadas (PSE 7)."
                block == Block.INTENSIDADE -> "Resistência: 3 rodadas de 30 s de mountain climber + 30 s de polichinelo, descanso de 60 s (PSE 7–8)."
                else -> "Resistência: 2 rodadas de 40 s de polichinelo, descanso de 60 s (PSE 7)."
            }
        )
    }

    /** Treino do dia a partir da semana do plano e do dia da semana (seg=2 … sex=6, ISO). */
    fun todayWorkout(week: Int, isoWeekday: Int): WorkoutDay? {
        val plan = buildPlan().firstOrNull { it.week == week } ?: return null
        val code = when (isoWeekday) {
            1 -> "A" // segunda
            2 -> "B" // terça
            4 -> "C" // quinta
            5 -> "D" // sexta
            else -> return null // qua = descanso, sáb = guarda, dom = Data Science / descanso
        }
        return plan.days.first { it.code == code }
    }
}
