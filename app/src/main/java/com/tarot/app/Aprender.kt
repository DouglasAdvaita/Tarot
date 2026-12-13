package com.tarot.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private enum class TipoPregunta { NOMBRE, SIGNIFICADO_DERECHO, SIGNIFICADO_REVERSO, CLASIFICACION }

private data class PreguntaJuego(
    val carta: Carta,
    val tipo: TipoPregunta,
    val texto: String,
    val ayuda: String,
    val explicacion: String,
    val opciones: List<String>,
    val correcta: String
)

// Temas reales (derecho / invertida) de los arcanos mayores, en frases cortas para las opciones.
private val temasMayores: Map<String, Pair<String, String>> = mapOf(
    "El Loco" to ("Comienzos, espontaneidad y dar el primer paso sin miedo" to "Impulso o imprudencia, y evitar mirar el riesgo real"),
    "El Mago" to ("Voluntad y recursos para actuar ahora" to "Dispersión, duda o falta de foco"),
    "La Sacerdotisa" to ("Intuición, silencio y saber interior" to "Dudas, y algo que todavía no se ve claro"),
    "La Emperatriz" to ("Abundancia, cuidado y crecimiento fértil" to "Exceso de entrega y descuido propio"),
    "El Emperador" to ("Orden, estructura y decisiones firmes" to "Rigidez y control excesivo"),
    "El Papa" to ("Consejo fiable, tradición y guía" to "Cuestionar lo establecido y buscar criterio propio"),
    "Los Enamorados" to ("Elección del corazón y unión" to "Duda entre dos caminos o dos personas"),
    "El Carro" to ("Decisión, movimiento y rumbo claro" to "Falta de dirección o exceso de prisa"),
    "La Fuerza" to ("Paciencia y dominio sereno de una misma" to "Inseguridad o cansancio que resta fuerza"),
    "El Ermitaño" to ("Recogimiento, búsqueda interior y claridad" to "Aislamiento o miedo a pedir ayuda"),
    "La Rueda de la Fortuna" to ("Cambio de suerte, un ciclo que gira a favor" to "Un ciclo atascado o algo que se repite"),
    "La Justicia" to ("Equilibrio, verdad y decisiones justas" to "Desequilibrio o una decisión precipitada"),
    "El Colgado" to ("Espera y ver las cosas desde otro ángulo" to "Sensación de bloqueo sin salida"),
    "La Muerte" to ("Fin de un ciclo y espacio para lo nuevo" to "Resistencia a cerrar el pasado"),
    "La Templanza" to ("Mesura, equilibrio y paciencia" to "Excesos y falta de medida"),
    "El Diablo" to ("Apegos y hábitos que atan" to "Liberación de una atadura"),
    "La Torre" to ("Un imprevisto que revela lo que ya no servía" to "Tensión acumulada que busca salida"),
    "La Estrella" to ("Esperanza, fe y un deseo que encuentra cauce" to "Desánimo pasajero o expectativas demasiado altas"),
    "La Luna" to ("Intuición y niebla: no todo es como parece" to "Las dudas empiezan a aclararse"),
    "El Sol" to ("Claridad, alegría y vitalidad" to "Un ánimo bajo que tapa tu luz"),
    "El Juicio" to ("Despertar interior y rendir cuentas con honestidad" to "Miedo al cambio que se pospone"),
    "El Mundo" to ("Cierre pleno y logro de un ciclo" to "Algo queda a medias por cerrar")
)

private val rangoTema: Map<String, String> = mapOf(
    "As" to "un comienzo prometedor", "Dos" to "equilibrio y colaboración",
    "Tres" to "crecimiento compartido", "Cuatro" to "estabilidad y descanso",
    "Cinco" to "fricción y prueba", "Seis" to "armonía y reconocimiento",
    "Siete" to "cautela y defensa", "Ocho" to "movimiento y avance rápido",
    "Nueve" to "cansancio y preocupación", "Diez" to "el cierre de un ciclo",
    "Sota" to "noticias, curiosidad y aprendizaje", "Caballo" to "pasión y avance decidido",
    "Reina" to "madurez serena", "Rey" to "liderazgo y responsabilidad"
)

private val paloTema: Map<String, String> = mapOf(
    "Bastos" to "la acción y los proyectos",
    "Copas" to "las emociones y el amor",
    "Espadas" to "la mente y las decisiones",
    "Oros" to "el dinero y lo material"
)

private val paloElemento: Map<String, String> = mapOf(
    "Bastos" to "Palo de Bastos · Fuego y acción",
    "Copas" to "Palo de Copas · Agua y emoción",
    "Espadas" to "Palo de Espadas · Aire y mente",
    "Oros" to "Palo de Oros · Tierra y materia"
)

private fun temaDerechoDe(carta: Carta): String {
    temasMayores[carta.nombre]?.let { return it.first }
    val partes = carta.nombre.split(" de ")
    if (partes.size == 2) {
        val rango = rangoTema[partes[0]] ?: "una etapa"
        val palo = paloTema[partes[1]] ?: ""
        return rango.replaceFirstChar { it.uppercase() } + " en " + palo
    }
    return carta.derecho
}

private fun temaReversoDe(carta: Carta): String {
    temasMayores[carta.nombre]?.let { return it.second }
    val partes = carta.nombre.split(" de ")
    if (partes.size == 2) {
        val palo = paloTema[partes[1]] ?: ""
        return "Bloqueo o exceso en " + palo
    }
    return carta.reverso
}

private fun clasificacionDe(carta: Carta): String {
    val partes = carta.nombre.split(" de ")
    if (partes.size == 2) return paloElemento[partes[1]] ?: carta.arcano
    return "Arcano Mayor"
}

private fun opcionesDeTema(correcta: String, temaDe: (Carta) -> String): List<String> {
    val falsas = baraja.mapNotNull { c ->
        val tema = temaDe(c)
        if (tema != correcta) tema else null
    }.distinct().shuffled().take(3)
    return (falsas + correcta).shuffled()
}

private fun nuevaPreguntaJuego(): PreguntaJuego {
    val carta = baraja.random()
    val tipo = TipoPregunta.values().random()
    return when (tipo) {
        TipoPregunta.NOMBRE -> {
            val falsas = baraja.filter { it.nombre != carta.nombre }.shuffled().take(3).map { it.nombre }
            PreguntaJuego(
                carta, tipo,
                texto = "¿Qué carta es esta?",
                ayuda = "Clasificación: " + clasificacionDe(carta) + ". Al derecho: " + carta.derecho,
                explicacion = carta.derecho,
                opciones = (falsas + carta.nombre).shuffled(),
                correcta = carta.nombre
            )
        }
        TipoPregunta.SIGNIFICADO_DERECHO -> {
            val correcta = temaDerechoDe(carta)
            PreguntaJuego(
                carta, tipo,
                texto = "¿Qué significa " + carta.nombre + " al derecho?",
                ayuda = "Texto del significado al derecho: " + carta.derecho,
                explicacion = carta.derecho,
                opciones = opcionesDeTema(correcta, ::temaDerechoDe),
                correcta = correcta
            )
        }
        TipoPregunta.SIGNIFICADO_REVERSO -> {
            val correcta = temaReversoDe(carta)
            PreguntaJuego(
                carta, tipo,
                texto = "¿Qué indica " + carta.nombre + " si sale invertida?",
                ayuda = "Texto del significado invertida: " + carta.reverso,
                explicacion = carta.reverso,
                opciones = opcionesDeTema(correcta, ::temaReversoDe),
                correcta = correcta
            )
        }
        else -> {
            val correcta = clasificacionDe(carta)
            val todas = listOf(
                "Arcano Mayor",
                "Palo de Bastos · Fuego y acción",
                "Palo de Copas · Agua y emoción",
                "Palo de Espadas · Aire y mente",
                "Palo de Oros · Tierra y materia"
            )
            val falsas = todas.filter { it != correcta }.shuffled().take(3)
            PreguntaJuego(
                carta, tipo,
                texto = if (correcta == "Arcano Mayor") "¿Qué tipo de carta es esta?" else "¿Qué palo es esta carta y qué representa?",
                ayuda = carta.arcano + ". Al derecho: " + carta.derecho,
                explicacion = carta.derecho,
                opciones = (falsas + correcta).shuffled(),
                correcta = correcta
            )
        }
    }
}

@Composable
fun AprenderScreen(onVolver: () -> Unit) {
    val contexto = LocalContext.current
    val prefs = remember { contexto.getSharedPreferences("aprender_tarot", 0) }
    var record by remember { mutableIntStateOf(prefs.getInt("record", 0)) }

    var pregunta by remember { mutableStateOf(nuevaPreguntaJuego()) }
    var elegida by remember { mutableStateOf<String?>(null) }
    var verAyuda by remember { mutableStateOf(false) }
    var puntos by remember { mutableIntStateOf(0) }
    var aciertos by remember { mutableIntStateOf(0) }
    var intentadas by remember { mutableIntStateOf(0) }
    var racha by remember { mutableIntStateOf(0) }
    var mejorRacha by remember { mutableIntStateOf(0) }
    var vidas by remember { mutableIntStateOf(3) }
    var ultimoPuntos by remember { mutableIntStateOf(0) }
    var tiempo by remember { mutableIntStateOf(15) }

    val nivel = aciertos / 5 + 1
    val tiempoTotal = maxOf(8, 17 - nivel)

    LaunchedEffect(pregunta) {
        tiempo = tiempoTotal
        var restante = tiempoTotal
        while (restante > 0) {
            delay(1000)
            if (elegida != null) return@LaunchedEffect
            restante--
            tiempo = restante
        }
        if (elegida == null) {
            elegida = "__sin_respuesta__"
            intentadas++
            vidas--
            racha = 0
            ultimoPuntos = 0
        }
    }

    LaunchedEffect(vidas) {
        if (vidas <= 0 && puntos > record) {
            record = puntos
            prefs.edit().putInt("record", puntos).apply()
        }
    }

    fun responder(opcion: String) {
        if (elegida != null || vidas <= 0) return
        elegida = opcion
        intentadas++
        if (opcion == pregunta.correcta) {
            aciertos++
            racha++
            if (racha > mejorRacha) mejorRacha = racha
            val ganado = 100 + (racha - 1) * 10 + tiempo * 2
            puntos += ganado
            ultimoPuntos = ganado
        } else {
            vidas--
            racha = 0
            ultimoPuntos = 0
        }
    }

    fun siguiente() {
        pregunta = nuevaPreguntaJuego()
        elegida = null
        verAyuda = false
        ultimoPuntos = 0
    }

    fun reiniciar() {
        puntos = 0
        aciertos = 0
        intentadas = 0
        racha = 0
        mejorRacha = 0
        vidas = 3
        siguiente()
    }

    FondoEstrellado {
        Column(modifier = Modifier.fillMaxWidth()) {
            BarraSuperior("Aprender Tarot", esMenu = false) { onVolver() }
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Marcador del juego
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "❤️".repeat(vidas.coerceAtLeast(0)) + "🖤".repeat((3 - vidas).coerceAtLeast(0)),
                        fontSize = 17.sp, modifier = Modifier.weight(1f)
                    )
                    Text("⭐ $puntos", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    Text("🔥 $racha", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    Text("Nivel $nivel", color = RosaTitulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.dp, RosaBorde, RoundedCornerShape(5.dp))
                    ) {
                        val fraccion = if (tiempoTotal > 0) tiempo.toFloat() / tiempoTotal else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraccion.coerceIn(0f, 1f))
                                .height(10.dp)
                                .background(if (fraccion > 0.35f) Color(0xFF2FA84F) else Color(0xFFC0392B))
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("⏱ ${tiempo}s", color = RosaTitulo, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))

                if (vidas <= 0) {
                    PanelInterpretacion(
                        "Fin de la partida",
                        "Puntos: $puntos · Aciertos: $aciertos de $intentadas · Mejor racha: 🔥 $mejorRacha · Nivel alcanzado: $nivel · Récord: ⭐ $record"
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { reiniciar() },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaBarra)
                    ) { Text("Jugar de nuevo") }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onVolver) { Text("Volver al menú", color = Color.White) }
                } else {
                    Text(
                        pregunta.texto,
                        color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, lineHeight = 25.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    FrenteReal(
                        pregunta.carta,
                        reverso = pregunta.tipo == TipoPregunta.SIGNIFICADO_REVERSO,
                        modifier = Modifier.width(118.dp)
                    )
                    Spacer(Modifier.height(14.dp))

                    if (verAyuda) {
                        PanelInterpretacion("💡 Ayuda", pregunta.ayuda)
                        Spacer(Modifier.height(12.dp))
                    }

                    for (opcion in pregunta.opciones) {
                        val esCorrecta = opcion == pregunta.correcta
                        val esElegida = opcion == elegida
                        val colorFondo = when {
                            elegida == null -> Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB))
                            esCorrecta -> Brush.verticalGradient(listOf(Color(0xFF2E7D46), Color(0xFF1E5B31)))
                            esElegida -> Brush.verticalGradient(listOf(Color(0xFFB03A2E), Color(0xFF7E241C)))
                            else -> Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colorFondo)
                                .border(1.5.dp, RosaBorde, RoundedCornerShape(14.dp))
                                .clickable(enabled = elegida == null) { responder(opcion) }
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                opcion,
                                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center, lineHeight = 21.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    if (elegida != null) {
                        val sinRespuesta = elegida == "__sin_respuesta__"
                        val textoFeedback = when {
                            sinRespuesta -> "¡Tiempo agotado! La correcta era: " + pregunta.correcta
                            elegida == pregunta.correcta -> "¡Correcto! +" + ultimoPuntos + " puntos"
                            else -> "No era esa. La correcta era: " + pregunta.correcta
                        }
                        PanelInterpretacion(
                            pregunta.carta.nombre,
                            textoFeedback + "\n\n" + pregunta.explicacion
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { siguiente() },
                            colors = ButtonDefaults.buttonColors(containerColor = MagentaBarra)
                        ) { Text("Siguiente") }
                    } else {
                        OutlinedButton(
                            onClick = {
                                verAyuda = true
                                puntos = maxOf(0, puntos - 50)
                            }
                        ) { Text("💡 Ayuda: ver el texto (-50 pts)", color = RosaTitulo) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Aciertos: $aciertos de $intentadas · Récord: ⭐ $record",
                        color = RosaTitulo, fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onVolver) { Text("Volver al menú", color = Color.White) }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
