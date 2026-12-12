package com.tarot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// Colores de la referencia: barra rosa/magenta, fondo estrellado y tarjetas azules con borde rosa.
val MagentaBarra = Color(0xFFC026B8)
val RosaBorde = Color(0xFFE56BC1)
val RosaTitulo = Color(0xFFF08AC8)
val AzulTarjetaA = Color(0xFF2A38A8)
val AzulTarjetaB = Color(0xFF1B2778)
private val Dorado = Color(0xFFD9B45B)
private val DoradoSuave = Color(0xFFE8C86A)

enum class Modo(val titulo: String, val descripcion: String, val posiciones: List<String>, val mini: Int) {
    CLASICO(
        "Tarot Clásico",
        "La clásica tirada de tres cartas te proporciona el pronóstico para el día de hoy y algún consejo sobre salud.",
        listOf("Tu día hoy", "Consejo", "Salud"), 3
    ),
    CAMINO(
        "El Camino del Día",
        "A través de este camino encontrarás las respuestas al día de hoy sobre trabajo, dinero, amor y más aspectos.",
        listOf("Trabajo", "Dinero", "Amor", "Salud"), 4
    ),
    PAREJAS(
        "El Tarot de las parejas",
        "Descubre a través del Tarot vuestro futuro como pareja.",
        listOf("Tú", "Tu pareja"), 2
    ),
    CARTA_DIA(
        "Carta del Día",
        "Escoge una carta y antícipate a lo que te espera el día de hoy.",
        listOf("Carta de hoy"), 1
    ),
    SI_NO(
        "Sí o No",
        "Respira hondo y piensa una pregunta de respuesta Sí o No. Escoge la carta del Tarot que te dará una respuesta directa.",
        emptyList(), 1
    ),
    APRENDER(
        "Aprender las Cartas del Tarot",
        "Identifica significados y símbolos en este desafío interactivo de opción múltiple.",
        emptyList(), 0
    )
}

data class CartaEnTirada(val carta: Carta, val reverso: Boolean) {
    val significado: String get() = if (reverso) carta.reverso else carta.derecho
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF050914)) {
                    TarotApp()
                }
            }
        }
    }
}

@Composable
private fun TarotApp() {
    var modo by remember { mutableStateOf<Modo?>(null) }
    BackHandler(enabled = modo != null) { modo = null }
    when (val m = modo) {
        null -> MenuScreen { modo = it }
        Modo.SI_NO -> SiNoScreen { modo = null }
        Modo.APRENDER -> AprenderScreen { modo = null }
        else -> TiradaScreen(m) { modo = null }
    }
}

// ---------------- Fondo estrellado y barra superior ----------------

@Composable
fun FondoEstrellado(contenido: @Composable () -> Unit) {
    val estrellas = remember {
        val rnd = Random(42)
        List(150) { Triple(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat()) }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF04061A), Color(0xFF0A1030))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for ((x, y, t) in estrellas) {
                val radio = 1f + t * 2.2f
                val alpha = 0.25f + t * 0.65f
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = radio,
                    center = Offset(x * size.width, y * size.height)
                )
            }
        }
        contenido()
    }
}

@Composable
fun BarraSuperior(titulo: String, esMenu: Boolean, onAccion: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Brush.horizontalGradient(listOf(Color(0xFFD11BB5), MagentaBarra, Color(0xFFA8009E))))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (esMenu) "☰" else "←",
                color = Color.White,
                fontSize = 26.sp,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .clickable { onAccion() }
            )
            Text(
                text = titulo,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            Text(
                text = "⋮",
                color = Color.White,
                fontSize = 26.sp,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .clickable { onAccion() }
            )
        }
    }
}

// ---------------- Cartas: dorso y frente ----------------

@Composable
fun DorsoCarta(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF2B3A8F), Color(0xFF141E5E))))
            .border(3.dp, Dorado, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(6.dp)
                .border(1.5.dp, Dorado.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = 0.52f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(DoradoSuave, Color(0xFFB8912F))))
                .border(2.dp, Color(0xFF7A5E1E), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("★", color = Color(0xFF1B2778), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("◆", color = Dorado, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopStart).padding(9.dp))
        Text("◆", color = Dorado, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopEnd).padding(9.dp))
        Text("◆", color = Dorado, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomStart).padding(9.dp))
        Text("◆", color = Dorado, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp))
    }
}

@Composable
fun FrenteCarta(carta: Carta, reverso: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFF9F0D8), Color(0xFFEEDFC0))))
            .border(3.dp, Color(0xFFA8842F), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(
                carta.arcano.uppercase(),
                color = Color(0xFF8A6A24),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(1f))
            Text(carta.simbolo, fontSize = 42.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.weight(1f))
            Text(
                carta.nombre,
                color = Color(0xFF3B2A12),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
            if (reverso) {
                Spacer(Modifier.height(3.dp))
                Text("invertida", color = Color(0xFFB03A2E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CartaGirable(enTirada: CartaEnTirada, revelada: Boolean, onRevelar: () -> Unit, modifier: Modifier = Modifier) {
    val rotacion by animateFloatAsState(
        targetValue = if (revelada) 180f else 0f,
        animationSpec = tween(600),
        label = "giroCarta"
    )
    val densidad = LocalDensity.current.density
    Box(
        modifier = modifier
            .aspectRatio(0.62f)
            .graphicsLayer {
                rotationY = rotacion
                cameraDistance = 14f * densidad
            }
            .clickable(enabled = !revelada) { onRevelar() }
    ) {
        if (rotacion < 90f) {
            DorsoCarta(Modifier.fillMaxSize())
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                FrenteCarta(enTirada.carta, enTirada.reverso, Modifier.fillMaxSize())
            }
        }
    }
}

// ---------------- Menú principal ----------------

@Composable
private fun MenuScreen(onModo: (Modo) -> Unit) {
    var verInfo by remember { mutableStateOf(false) }
    FondoEstrellado {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperior("Tarot", esMenu = true) { verInfo = true }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                items(Modo.entries.toList()) { modo ->
                    TarjetaModo(modo) { onModo(modo) }
                }
                item {
                    Text(
                        "Tiradas orientativas, para reflexionar. Pulsa una tarjeta para empezar.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
    if (verInfo) {
        AlertDialog(
            onDismissRequest = { verInfo = false },
            title = { Text("Tarot") },
            text = {
                Text("Elige una tirada en el menú. Toca las cartas boca abajo para revelarlas y leer su significado. El recto y el revés cuentan cosas distintas.")
            },
            confirmButton = {
                TextButton(onClick = { verInfo = false }) { Text("Entendido") }
            }
        )
    }
}

@Composable
private fun TarjetaModo(modo: Modo, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB)))
            .border(2.dp, RosaBorde, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(modo.titulo, color = RosaTitulo, fontSize = 23.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(modo.descripcion, color = Color.White, fontSize = 17.sp, textAlign = TextAlign.Center, lineHeight = 23.sp)
        Spacer(Modifier.height(14.dp))
        when {
            modo == Modo.APRENDER -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    Text("🎓", fontSize = 46.sp)
                    Box {
                        DorsoCarta(Modifier.width(62.dp).align(Alignment.Center))
                            .let { }
                        Box(modifier = Modifier.padding(start = 8.dp, top = 6.dp)) {
                            DorsoCarta(Modifier.width(62.dp))
                        }
                    }
                }
            }
            modo.mini == 4 -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        repeat(3) { DorsoCarta(Modifier.width(64.dp)) }
                    }
                    DorsoCarta(Modifier.width(64.dp))
                }
            }
            else -> {
                val ancho = if (modo.mini == 1) 76.dp else 70.dp
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    repeat(modo.mini) { DorsoCarta(Modifier.width(ancho)) }
                }
            }
        }
    }
}

// ---------------- Tiradas (Clásico, Camino, Parejas, Carta del Día) ----------------

fun nuevaTirada(posiciones: List<String>): List<CartaEnTirada> =
    baraja.shuffled().take(posiciones.size).map { CartaEnTirada(it, Random.nextFloat() < 0.3f) }

@Composable
private fun TiradaScreen(modo: Modo, onVolver: () -> Unit) {
    var cartas by remember(modo) { mutableStateOf(nuevaTirada(modo.posiciones)) }
    var reveladas by remember(modo) { mutableStateOf<Set<Int>>(emptySet()) }

    FondoEstrellado {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperior(modo.titulo, esMenu = false) { onVolver() }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (modo == Modo.CARTA_DIA) "Piensa en tu día y toca la carta para revelarla."
                    else "Toca cada carta para revelarla y leer su significado.",
                    color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                val ancho = if (cartas.size == 1) 150.dp else 100.dp
                for (fila in cartas.indices.chunked(3)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        for (i in fila) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CartaGirable(cartas[i], i in reveladas, { reveladas = reveladas + i }, Modifier.width(ancho))
                                Spacer(Modifier.height(6.dp))
                                Text(modo.posiciones[i], color = RosaTitulo, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                for (i in cartas.indices) {
                    if (i in reveladas) {
                        val enTirada = cartas[i]
                        PanelInterpretacion(
                            titulo = modo.posiciones[i] + " — " + enTirada.carta.nombre + if (enTirada.reverso) " (invertida)" else "",
                            texto = enTirada.significado
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
                if (modo == Modo.PAREJAS && reveladas.size == cartas.size && cartas.size == 2) {
                    val suma = cartas.sumOf { if (it.reverso) -1 else it.carta.siNo }
                    val lectura = when {
                        suma >= 2 -> "Las dos cartas apuntan en la misma dirección favorable: hay base para avanzar juntos. Cuida el diálogo y celebra lo que ya compartís."
                        suma <= -1 -> "Las cartas muestran tensiones o ritmos distintos. No es un final, es un aviso: hablad con calma y aclara qué necesita cada uno."
                        else -> "Una energía acompaña y otra pide paciencia. Escuchaos hoy sin dar por hecho lo que el otro siente."
                    }
                    PanelInterpretacion("Lectura de la pareja", lectura)
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            cartas = nuevaTirada(modo.posiciones)
                            reveladas = emptySet()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaBarra)
                    ) { Text("Nueva tirada") }
                    OutlinedButton(onClick = onVolver) { Text("Volver al menú", color = Color.White) }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PanelInterpretacion(titulo: String, texto: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB)))
            .border(1.5.dp, RosaBorde, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(titulo, color = RosaTitulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(texto, color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
    }
}

// ---------------- Aprender las Cartas ----------------

private data class PreguntaQuiz(val carta: Carta, val opciones: List<String>)

private fun nuevaPregunta(): PreguntaQuiz {
    val carta = baraja.random()
    val falsas = baraja.filter { it.nombre != carta.nombre }.shuffled().take(3).map { it.nombre }
    return PreguntaQuiz(carta, (falsas + carta.nombre).shuffled())
}

@Composable
private fun AprenderScreen(onVolver: () -> Unit) {
    var pregunta by remember { mutableStateOf(nuevaPregunta()) }
    var elegida by remember { mutableStateOf<String?>(null) }
    var aciertos by remember { mutableStateOf(0) }
    var intentadas by remember { mutableStateOf(0) }

    FondoEstrellado {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperior("Aprender las Cartas del Tarot", esMenu = false) { onVolver() }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "¿Qué carta es esta? Toca la respuesta correcta.",
                    color = Color.White, fontSize = 17.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text("Aciertos: $aciertos de $intentadas", color = RosaTitulo, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                FrenteCarta(pregunta.carta, reverso = false, modifier = Modifier.width(130.dp))
                Spacer(Modifier.height(20.dp))
                for (opcion in pregunta.opciones) {
                    val esCorrecta = opcion == pregunta.carta.nombre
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
                            .clickable(enabled = elegida == null) {
                                elegida = opcion
                                intentadas++
                                if (esCorrecta) aciertos++
                            }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(opcion, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (elegida != null) {
                    Spacer(Modifier.height(4.dp))
                    PanelInterpretacion(
                        pregunta.carta.nombre,
                        (if (elegida == pregunta.carta.nombre) "¡Correcto! " else "No era esa. ") + pregunta.carta.derecho
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            pregunta = nuevaPregunta()
                            elegida = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaBarra)
                    ) { Text("Siguiente") }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(onClick = onVolver) { Text("Volver al menú", color = Color.White) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
