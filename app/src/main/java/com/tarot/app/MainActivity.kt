package com.tarot.app

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
fun BarraSuperior(titulo: String, esMenu: Boolean, onPuntos: (() -> Unit)? = null, onAccion: () -> Unit) {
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
                    .clickable(enabled = onPuntos != null) { onPuntos?.invoke() }
            )
        }
    }
}

// ---------------- Cartas: dorso y frente ----------------

@Composable
fun DorsoCarta(modifier: Modifier = Modifier) {
    // Escaneo real del dorso Rider-Waite de 1909 (Rosas y Lirios), recortado en assets/cartas/dorso.jpg.
    val contexto = LocalContext.current
    val imagenDorso = remember {
        try {
            contexto.assets.open("cartas/dorso.jpg").use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }
    if (imagenDorso != null) {
        Box(
            modifier = modifier
                .aspectRatio(0.62f)
                .clip(RoundedCornerShape(10.dp))
        ) {
            Image(
                bitmap = imagenDorso.asImageBitmap(),
                contentDescription = "Dorso de la carta",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color(0xFF8A6D2F), RoundedCornerShape(10.dp))
            )
        }
        return
    }
    // Dorso dibujado de respaldo (marco crema/dorado, campo azul, medallón central con estrella) si faltara la imagen.
    val crema = Color(0xFFE3CE96)
    val dorado = Color(0xFFBFA15F)
    val doradoOscuro = Color(0xFF8A6D2F)
    val azulCampo = Color(0xFF1E2A6E)
    Box(
        modifier = modifier
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(crema, dorado)))
            .border(2.dp, doradoOscuro, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val ix = w * 0.13f
            val iy = h * 0.075f
            val campoTop = Offset(ix, iy)
            val campoSize = Size(w - 2 * ix, h - 2 * iy)
            val esquina = CornerRadius(w * 0.035f)

            // Punteado sobre el marco crema
            val radioPunto = w * 0.009f
            val nTop = 14
            for (i in 0..nTop) {
                val x = ix * 0.5f + (w - ix) * i / nTop
                drawCircle(doradoOscuro, radioPunto, Offset(x, iy * 0.5f))
                drawCircle(doradoOscuro, radioPunto, Offset(x, h - iy * 0.5f))
            }
            val nLado = 22
            for (i in 0..nLado) {
                val y = iy * 0.5f + (h - iy) * i / nLado
                drawCircle(doradoOscuro, radioPunto, Offset(ix * 0.5f, y))
                drawCircle(doradoOscuro, radioPunto, Offset(w - ix * 0.5f, y))
            }

            // Campo azul y doble filete dorado
            drawRoundRect(azulCampo, campoTop, campoSize, esquina)
            drawRoundRect(Color(0xFFD9B45B), campoTop, campoSize, esquina, style = Stroke(w * 0.02f))
            val interiorTop = Offset(ix + w * 0.04f, iy + h * 0.022f)
            val interiorSize = Size(campoSize.width - w * 0.08f, campoSize.height - h * 0.044f)
            drawRoundRect(Color(0xFFD9B45B).copy(alpha = 0.75f), interiorTop, interiorSize, esquina, style = Stroke(w * 0.008f))

            // Esquinas florales: anillo dorado con centro crema y rombo
            val centrosEsquina = listOf(
                Offset(campoTop.x + w * 0.075f, campoTop.y + h * 0.045f),
                Offset(campoTop.x + campoSize.width - w * 0.075f, campoTop.y + h * 0.045f),
                Offset(campoTop.x + w * 0.075f, campoTop.y + campoSize.height - h * 0.045f),
                Offset(campoTop.x + campoSize.width - w * 0.075f, campoTop.y + campoSize.height - h * 0.045f)
            )
            for (centroEsquina in centrosEsquina) {
                drawCircle(Color(0xFFD9B45B), w * 0.042f, centroEsquina, style = Stroke(w * 0.01f))
                drawCircle(crema, w * 0.015f, centroEsquina)
            }

            // Medallón oval central
            val centro = Offset(w / 2f, h / 2f)
            val ovalSize = Size(w * 0.46f, h * 0.27f)
            val ovalTop = Offset(centro.x - ovalSize.width / 2f, centro.y - ovalSize.height / 2f)
            drawOval(
                Brush.radialGradient(listOf(Color(0xFFF2E2AC), Color(0xFFC9A44E)), centro, w * 0.26f),
                ovalTop, ovalSize
            )
            drawOval(doradoOscuro, ovalTop, ovalSize, style = Stroke(w * 0.012f))
            val oval2Size = Size(w * 0.35f, h * 0.20f)
            val oval2Top = Offset(centro.x - oval2Size.width / 2f, centro.y - oval2Size.height / 2f)
            drawOval(Color(0xFF27357F), oval2Top, oval2Size)
            drawOval(Color(0xFFD9B45B), oval2Top, oval2Size, style = Stroke(w * 0.008f))

            // Estrella central de 5 puntas
            val estrella = Path()
            val radioExterior = w * 0.095f
            val radioInterior = radioExterior * 0.45f
            for (i in 0 until 10) {
                val radio = if (i % 2 == 0) radioExterior else radioInterior
                val angulo = (-Math.PI / 2 + i * Math.PI / 5).toFloat()
                val punto = Offset(
                    centro.x + radio * kotlin.math.cos(angulo),
                    centro.y + radio * kotlin.math.sin(angulo)
                )
                if (i == 0) estrella.moveTo(punto.x, punto.y) else estrella.lineTo(punto.x, punto.y)
            }
            estrella.close()
            drawPath(estrella, crema)

            // Rombos decorativos arriba y abajo del medallón, y puntos laterales
            val rombos = listOf(
                Offset(centro.x, centro.y - h * 0.21f),
                Offset(centro.x, centro.y + h * 0.21f)
            )
            for (centroRombo in rombos) {
                val r = w * 0.04f
                val rombo = Path().apply {
                    moveTo(centroRombo.x, centroRombo.y - r)
                    lineTo(centroRombo.x + r * 0.7f, centroRombo.y)
                    lineTo(centroRombo.x, centroRombo.y + r)
                    lineTo(centroRombo.x - r * 0.7f, centroRombo.y)
                    close()
                }
                drawPath(rombo, Color(0xFFD9B45B))
            }
            for (lado in listOf(-1f, 1f)) {
                val centroPunto = Offset(centro.x + lado * w * 0.335f, centro.y)
                drawCircle(Color(0xFFD9B45B), w * 0.02f, centroPunto, style = Stroke(w * 0.009f))
                drawCircle(crema, w * 0.008f, centroPunto)
            }
        }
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
                FrenteReal(enTirada.carta, enTirada.reverso, Modifier.fillMaxSize())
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
    var verInfo by remember { mutableStateOf(false) }

    FondoEstrellado {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperior(modo.titulo, esMenu = false, onPuntos = { verInfo = true }) { onVolver() }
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
    if (verInfo) {
        AlertDialog(
            onDismissRequest = { verInfo = false },
            title = { Text("Cómo jugar") },
            text = { Text("Toca las cartas boca abajo para revelarlas y leer su significado. Pulsa la flecha de arriba a la izquierda para volver al menú.") },
            confirmButton = {
                TextButton(onClick = { verInfo = false }) { Text("Entendido") }
            }
        )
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
