package com.miqueias.bis.data

import com.miqueias.bis.model.Block
import com.miqueias.bis.model.ExerciseDef
import com.miqueias.bis.model.PlannedExercise
import com.miqueias.bis.model.WeekPlan
import com.miqueias.bis.model.RunSession
import com.miqueias.bis.model.WorkoutDay

/** Catálogo de exercícios — academia, halteres em casa e peso do corpo. */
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
            "Marcha estacionária rápida"),
        ExerciseDef("puxada-alta", "Puxada alta (polia ou elástico)", "Costas",
            "Peito aberto, puxe a barra até a altura do queixo sem balançar o tronco.",
            "Remada curvada com halteres"),
        ExerciseDef("face-pull", "Face pull (polia ou elástico)", "Ombros / Costas",
            "Puxe em direção ao rosto com os cotovelos altos; aperte as escápulas no fim.",
            "Elevação lateral leve")
    )

    fun byId(id: String): ExerciseDef = all.first { it.id == id }
}

/**
 * Plano Anilha de 12 semanas — metas crescentes, sábado fora.
 * Seg A empurrar (academia) · Ter corrida curta (esteira) · Qua B pernas (academia)
 * Qui C puxar (casa, halteres; semanas 1–2 descanso ativo) · Sex D corpo inteiro
 * Dom corrida longa na beira-rio no fim da tarde (manhã é Data Science).
 * Progressão dupla: bateu o topo da faixa em todas as séries, sobe a carga
 * 2,5–5% na semana seguinte e volta ao início da faixa.
 */
object PlanData {

    /** Sessão inaugural de domingo, 27/12/2026 — calibragem, não teste de limite. */
    val inauguralDay = WorkoutDay(
        id = "INAUG",
        week = 0,
        code = "INAUG",
        weekdayLabel = "Dom",
        title = "Sessão inaugural — corpo inteiro leve",
        focus = "Linha de base e calibragem (esforço 6/10)",
        warmup = listOf(
            "Linha de base (10 min): peso, cintura na altura do umbigo, fotos de frente e perfil",
            "5 min de caminhada rápida",
            "Mobilidade de ombro, quadril e tornozelo"
        ),
        exercises = listOf(
            PlannedExercise("goblet", 2, "10", "PSE 6", 60, "Descer controlado, joelho acompanha o pé"),
            PlannedExercise("supino-halteres", 2, "10", "PSE 6", 60, "Ou flexão; sem chegar à falha"),
            PlannedExercise("remada-serrote", 2, "10/lado", "PSE 6", 60, "Tronco firme, puxar com as costas"),
            PlannedExercise("stiff", 2, "10", "PSE 6", 60, "Terra romeno: quadril para trás, costas retas"),
            PlannedExercise("desenvolvimento", 2, "8", "PSE 6", 60, "Leve; é o exercício da aba Análise"),
            PlannedExercise("prancha", 2, "30 s", "PSE 6", 60, "Respirando, sem prender o ar")
        ),
        cooldown = listOf(
            "Beira-rio (20 min): 2 min de corrida leve + 2 min de caminhada, 5 voltas",
            "5 min de caminhada leve e alongamento de panturrilha, posterior e peitoral"
        ),
        finisher = "Registre as cargas de hoje: elas são a base da progressão das 12 semanas.",
        location = "Casa + beira-rio",
        durationLabel = "~60 min"
    )

    fun buildPlan(): List<WeekPlan> = (1..12).map { week ->
        val block = Block.of(week)
        val (sets, reps, rpe, rest) = when (block) {
            Block.BASE -> Quad(3, "8–12", "PSE 6–7", 75)
            Block.PROGRESSAO -> Quad(4, "8–12", "PSE 7–8", 90)
            Block.INTENSIDADE -> Quad(4, "6–10", "PSE 8", 90)
            Block.DELOAD -> Quad(2, "8–12", "PSE 6", 60)
        }
        val goal = when (block) {
            Block.BASE -> "Técnica e constância. Hábito instalado, −1,5 a −2 kg."
            Block.PROGRESSAO -> "Volume sobe, série extra nos básicos. 5 km sem parar na semana 8."
            Block.INTENSIDADE -> "Cargas maiores, menos reps nos básicos. Longa de 6–7 km."
            Block.DELOAD -> "Volume cai 40%, mantém a carga. Teste de 5 km no domingo 21/03."
        }
        WeekPlan(
            week = week,
            block = block.label,
            blockName = block.label,
            goal = goal,
            days = listOf(
                day(
                    week, "A", "Seg", "Empurrar + core", "Academia",
                    listOf("supino-halteres", "supino-inclinado", "desenvolvimento", "elevacao-lateral", "triceps-testa", "prancha"),
                    sets, reps, rpe, rest, block
                ),
                day(
                    week, "B", "Qua", "Pernas", "Academia",
                    listOf("goblet", "stiff", "afundo", "panturrilha", "dead-bug"),
                    sets, reps, rpe, rest, block
                ),
                if (week <= 2) {
                    // Semanas 1–2: quinta é descanso ativo, não treino de puxar.
                    WorkoutDay(
                        id = "S${week}C",
                        week = week,
                        code = "C",
                        weekdayLabel = "Qui",
                        title = "Descanso ativo + mobilidade",
                        focus = "Recuperar para sexta, sem carga",
                        warmup = listOf("10 min de caminhada leve"),
                        exercises = listOf(
                            PlannedExercise("prancha", 2, "30 s", "PSE 5", 60),
                            PlannedExercise("dead-bug", 2, "8/lado", "PSE 5", 60),
                            PlannedExercise("polichinelo", 2, "40 s", "PSE 5", 60)
                        ),
                        cooldown = listOf("Mobilidade de ombro, quadril e tornozelo (5 min)"),
                        finisher = "A partir da semana 3, quinta vira o treino C — puxar + braços em casa.",
                        location = "Casa",
                        durationLabel = "~25 min"
                    )
                } else {
                    day(
                        week, "C", "Qui", "Puxar + braços", "Casa · halteres",
                        listOf("remada-serrote", "remada-curvada", "puxada-alta", "rosca-direta", "face-pull"),
                        sets, reps, rpe, rest, block
                    )
                },
                day(
                    week, "D", "Sex", "Corpo inteiro", "Academia",
                    listOf("flexao", "remada-serrote", "goblet", "desenvolvimento", "russian-twist"),
                    sets, reps, rpe, rest, block, isFullBody = true
                )
            )
        )
    }

    private data class Quad(val sets: Int, val reps: String, val rpe: String, val rest: Int)

    private fun day(
        week: Int, code: String, weekday: String, focus: String, location: String,
        exerciseIds: List<String>, sets: Int, reps: String, rpe: String, rest: Int,
        block: Block, isFullBody: Boolean = false
    ): WorkoutDay {
        val exercises = exerciseIds.map { id ->
            val isCore = id in listOf("prancha", "russian-twist", "dead-bug")
            PlannedExercise(
                exerciseId = id,
                sets = if (isCore) maxOf(2, sets - 1) else sets,
                reps = when (id) {
                    "prancha" -> "30–45 s"
                    "dead-bug" -> "8/lado"
                    else -> reps
                },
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
                "5 min de esteira ou caminhada rápida",
                "Mobilidade de ombros e quadril (10 repetições cada)",
                "1 série leve do primeiro exercício (metade da carga habitual)"
            ),
            exercises = exercises,
            cooldown = listOf(
                "Alongamento leve de 3–5 min",
                "Respiração calma por 1 min"
            ),
            finisher = when {
                block == Block.DELOAD -> null
                isFullBody -> "Finalizador na esteira: 8–10 min alternando 1 min rápido e 1 min leve."
                else -> null
            },
            location = location,
            durationLabel = if (block == Block.DELOAD) "~35 min" else "~50 min"
        )
    }

    /** Corridas da semana: terça curta na esteira, domingo longa na beira-rio. */
    fun runSessions(week: Int): List<RunSession> {
        val w = week.coerceIn(1, 12)
        // terça: minutos e estrutura · domingo: minutos, estrutura e distância-alvo
        val tue = when (w) {
            1 -> Triple(20, "2 min corrida + 2 min caminhada", "Ritmo de conversa")
            2 -> Triple(22, "3 min corrida + 2 min caminhada", "Ritmo de conversa")
            3 -> Triple(24, "4 min corrida + 2 min caminhada", "Ritmo de conversa")
            4 -> Triple(20, "Contínua leve", "Semana de base: curta e fácil")
            5 -> Triple(25, "Contínua leve", "Sem parar, ritmo de conversa")
            6 -> Triple(28, "Contínua leve", "Sem parar, ritmo de conversa")
            7 -> Triple(30, "Contínua leve", "Prepara os 5 km de domingo")
            8 -> Triple(25, "Contínua leve", "Leve: domingo é o teste dos 5 km")
            9 -> Triple(30, "6 × 1 min forte + 2 min leve", "Tiros curtos na esteira")
            10 -> Triple(32, "8 × 1 min forte + 2 min leve", "Tiros curtos na esteira")
            11 -> Triple(28, "Contínua leve", "Leve: domingo é a longa de 6–7 km")
            else -> Triple(20, "Contínua leve", "Descarga: domingo é o teste final")
        }
        val sun = when (w) {
            1 -> Triple(24, "2 min corrida + 2 min caminhada", "Rumo aos 5 km")
            2 -> Triple(26, "3 min corrida + 2 min caminhada", "Rumo aos 5 km")
            3 -> Triple(28, "4 min corrida + 2 min caminhada", "Rumo aos 5 km")
            4 -> Triple(30, "5 min corrida + 2 min caminhada", "Rumo aos 5 km")
            5 -> Triple(30, "Contínua, ritmo de conversa", "≈ 3,5–4 km")
            6 -> Triple(34, "Contínua, ritmo de conversa", "≈ 4–4,5 km")
            7 -> Triple(38, "Contínua, ritmo de conversa", "≈ 4,5–5 km")
            8 -> Triple(40, "Contínua — teste dos 5 km", "5 km sem parar")
            9 -> Triple(42, "Contínua, ritmo de conversa", "≈ 5,5 km")
            10 -> Triple(46, "Contínua, ritmo de conversa", "≈ 6 km")
            11 -> Triple(50, "Contínua, ritmo de conversa", "6–7 km, a mais longa do ciclo")
            else -> Triple(40, "Contínua — teste final de 5 km", "5 km na beira-rio, domingo 21/03")
        }
        return listOf(
            RunSession(
                week = w, weekdayLabel = "Ter", title = "Corrida curta",
                location = "Esteira", minutes = tue.first,
                distanceLabel = "Curta e leve", structure = tue.second, note = tue.third
            ),
            RunSession(
                week = w, weekdayLabel = "Dom", title = "Corrida longa",
                location = "Beira-rio · fim da tarde", minutes = sun.first,
                distanceLabel = sun.third, structure = sun.second,
                note = "Manhã é Data Science; corrida no fim da tarde, ritmo de conversa."
            )
        )
    }

    /** Treino de força do dia (seg=1, qua=3, qui=4, sex=5 no ISO). */
    fun todayWorkout(week: Int, isoWeekday: Int): WorkoutDay? {
        val plan = buildPlan().firstOrNull { it.week == week } ?: return null
        val code = when (isoWeekday) {
            1 -> "A"
            3 -> "B"
            4 -> "C"
            5 -> "D"
            else -> return null // ter/dom = corrida, sáb = descanso
        }
        return plan.days.first { it.code == code }
    }

    fun workoutById(dayId: String): WorkoutDay? =
        if (dayId == inauguralDay.id) inauguralDay
        else buildPlan().flatMap { it.days }.firstOrNull { it.id == dayId }
}
