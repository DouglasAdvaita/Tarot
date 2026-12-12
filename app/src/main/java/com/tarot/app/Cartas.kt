package com.tarot.app

/** Una carta del Tarot: nombre, símbolo visual, significado al derecho y al revés, y respuesta para el modo Sí o No (1 = sí, -1 = no, 0 = depende). */
data class Carta(
    val nombre: String,
    val simbolo: String,
    val derecho: String,
    val reverso: String,
    val siNo: Int,
    val arcano: String = ""
)

val baraja: List<Carta> by lazy { arcanosMayores + arcanosMenores() }

private val arcanosMayores: List<Carta> = listOf(
    Carta("El Loco", "🤹", "Un comienzo espontáneo y sin miedo. Déjate sorprender: el primer paso no necesita ser perfecto, solo sincero.", "Actúas por impulso o evitas mirar el riesgo real. Pausa un momento y revisa dónde pisas.", 0, "Arcano 0"),
    Carta("El Mago", "🎩", "Tienes las herramientas y la voluntad para empezar algo ahora. Concentra tu energía en una sola dirección.", "La duda o la dispersión te frenan, o alguien no muestra todo lo que sabe. Vuelve a lo básico.", 1, "Arcano I"),
    Carta("La Sacerdotisa", "🌙", "Escucha tu intuición antes de decidir; la respuesta que buscas ya la intuyes en silencio.", "Hay algo que no se está viendo con claridad. No fuerces la respuesta: espera más información.", 0, "Arcano II"),
    Carta("La Emperatriz", "👑", "Un tiempo fértil: cuidado, abundancia y crecimiento en lo que más quieres. Nutre tu proyecto o tu vínculo.", "Exceso de entrega o descuido de ti misma(o). Recupera tu espacio y tu energía.", 1, "Arcano III"),
    Carta("El Emperador", "🏰", "Orden, estructura y decisiones firmes. Define reglas claras y sosténlas con constancia.", "Rigidez o control excesivo que bloquea el avance. Afloja el mando y escucha otras voces.", 1, "Arcano IV"),
    Carta("El Papa", "🔑", "Busca consejo fiable y sigue los cauces establecidos: un mentor o una tradición te orienta bien.", "Cuestiona lo que te han dicho que «debe ser». Tu criterio propio también cuenta.", 1, "Arcano V"),
    Carta("Los Enamorados", "💑", "Una elección del corazón hoy es importante. Elige desde lo que sientes, no desde la costumbre.", "Duda entre dos caminos o dos personas. Aclara qué valoras más antes de comprometerte.", 1, "Arcano VI"),
    Carta("El Carro", "🐎", "Avanza con decisión: el movimiento vence a la duda. Mantén el rumbo y no frenes a mitad de camino.", "Falta de dirección o tropiezos por exceso de prisa. Define el destino antes de arrancar.", 1, "Arcano VII"),
    Carta("La Fuerza", "🦁", "Paciencia y dominio de ti misma(o) vencen más que la fuerza bruta. Hoy mandan la calma y la constancia.", "Cansancio o inseguridad que te hace dudar de tu capacidad. Descansa y pide apoyo si hace falta.", 1, "Arcano VIII"),
    Carta("El Ermitaño", "🏮", "Un momento de recogimiento te dará claridad. Busca un rato a solas para pensar sin ruido.", "Aislamiento excesivo o miedo a pedir ayuda. Salir a hablar con alguien puede iluminarte.", 0, "Arcano IX"),
    Carta("La Rueda de la Fortuna", "🎡", "Giro favorable o un cambio repentino que mueve tu suerte. Acepta el movimiento: trae novedad.", "Un ciclo se resiste o algo se repite. No insistas por la misma vía; espera el siguiente giro.", 1, "Arcano X"),
    Carta("La Justicia", "⚖️", "Equilibrio y verdad sobre la mesa. Decide con justicia y asume las consecuencias de tus actos.", "Desequilibrio o una decisión tomada con precipitación. Revisa los hechos antes de firmar o responder.", 0, "Arcano XI"),
    Carta("El Colgado", "🌳", "Hoy toca esperar y ver las cosas desde otro ángulo. Lo que parece un alto puede ser una nueva perspectiva.", "Sensación de estar bloqueada(o) sin salida. Suelta el control y deja que el tiempo ordene.", 0, "Arcano XII"),
    Carta("La Muerte", "🦋", "Un ciclo termina para dejar espacio a algo nuevo. Soltar hoy, aunque cueste, libera energía.", "Resistencia a cerrar una etapa que ya acabó. Agarrarte al pasado retrasa lo nuevo.", -1, "Arcano XIII"),
    Carta("La Templanza", "🌈", "Equilibrio, paciencia y mesura: dosifica tu energía y tus palabras y el día fluirá mejor.", "Desequilibrio o excesos en algún aspecto. Modera el ritmo, sobre todo en comida, sueño y gasto.", 1, "Arcano XIV"),
    Carta("El Diablo", "😈", "Cuidado con apegos, hábitos o personas que te atan. Reconocer la cadena es el primer paso para soltarla.", "Liberación: recuperas el control sobre un hábito o un vínculo que dominaba. Aprovecha el impulso.", -1, "Arcano XV"),
    Carta("La Torre", "⚡", "Un imprevisto puede mover tus planes. No lo tomes como castigo: revela qué estructura ya no servía.", "Tensión acumulada que busca salida. Atiende el aviso pequeño antes de que sea grande.", -1, "Arcano XVI"),
    Carta("La Estrella", "⭐", "Esperanza y buen augurio: un deseo encuentra cauce si mantienes la fe y el trabajo constante.", "Desánimo pasajero o expectativas demasiado altas. Baja el listón un día y recomienza en pequeño.", 1, "Arcano XVII"),
    Carta("La Luna", "🌚", "Tiempo de intuición y también de niebla: no todo es como parece hoy. Verifícalo antes de decidir.", "Las dudas se aclaran poco a poco. Confía en lo que empieza a verse con luz propia.", -1, "Arcano XVIII"),
    Carta("El Sol", "☀️", "Claridad, alegría y vitalidad. Hoy brillas y las cosas se ven tal como son: buen día para avanzar.", "Un ánimo más bajo tapa tu luz temporalmente. Busca sol, movimiento y buena compañía.", 1, "Arcano XIX"),
    Carta("El Juicio", "📯", "Momento de despertar y de rendir cuentas con honestidad: una llamada interior pide respuesta.", "Autoengaño o miedo al cambio que se pospone. Escucha esa voz antes de que vuelva a llamar.", 1, "Arcano XX"),
    Carta("El Mundo", "🌍", "Cierre pleno y logro: un ciclo se completa con satisfacción. Celebra lo conseguido y mira al siguiente horizonte.", "Algo queda a medias o pendiente de cerrar. Termina lo empezado antes de abrir lo nuevo.", 1, "Arcano XXI")
)

private data class Palo(val nombre: String, val simbolo: String, val enfoque: String)

private fun arcanosMenores(): List<Carta> {
    val palos = listOf(
        Palo("Bastos", "🪵", "la acción, el trabajo y los proyectos"),
        Palo("Copas", "🏆", "las emociones, el amor y los vínculos"),
        Palo("Espadas", "⚔️", "la mente, las decisiones y la verdad"),
        Palo("Oros", "🪙", "el dinero, la salud práctica y lo material")
    )
    // nombre del rango -> significado, y su signo para el Sí o No
    val rangos: List<Triple<String, String, Int>> = listOf(
        Triple("As", "un comienzo prometedor y una oportunidad que se abre", 1),
        Triple("Dos", "equilibrio y colaboración: dos fuerzas se acompañan o deben entenderse", 1),
        Triple("Tres", "crecimiento compartido; también el primer paso de un proyecto en equipo", 1),
        Triple("Cuatro", "estabilidad y descanso: una base sólida desde la que descansar", 1),
        Triple("Cinco", "fricción o competencia: alguien o algo pone a prueba tu posición", -1),
        Triple("Seis", "armonía y reconocimiento: el esfuerzo empieza a dar fruto", 1),
        Triple("Siete", "defensa y cautela: protege lo tuyo y no bajes la guardia antes de tiempo", 0),
        Triple("Ocho", "movimiento y avance rápido: las cosas se mueven y piden respuesta ágil", 1),
        Triple("Nueve", "cansancio acumulado o preocupación que conviene soltar", -1),
        Triple("Diez", "un ciclo se completa, a veces con peso: llega el cierre de una etapa", 0),
        Triple("Sota", "noticias, curiosidad y ganas de aprender: llega un mensaje o una propuesta", 1),
        Triple("Caballo", "pasión y rapidez: alguien o algo avanza con determinación hacia ti", 1),
        Triple("Reina", "madurez serena: ejerces tu criterio con experiencia y cuidado", 1),
        Triple("Rey", "liderazgo y responsabilidad: ejerces tu criterio con autoridad y constancia", 1)
    )
    val resultado = mutableListOf<Carta>()
    for (palo in palos) {
        for ((nombre, significado, signo) in rangos) {
            resultado += Carta(
                nombre = "$nombre de ${palo.nombre}",
                simbolo = palo.simbolo,
                derecho = "En los ${palo.nombre} (${palo.enfoque}): $significado.",
                reverso = "Invertida, esta carta sugiere bloqueo o exceso en ${palo.enfoque}. Revisa con calma antes de actuar.",
                siNo = signo,
                arcano = "Palo de ${palo.nombre}"
            )
        }
    }
    return resultado
}
