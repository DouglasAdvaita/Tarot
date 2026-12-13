package com.tarot.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.zIndex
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

private enum class FaseSiNo { INTRO, BARAJAR, ELEGIDA, RESULTADO }

/**
 * Modo Sí o No según la secuencia de referencia:
 * 1) diálogo de introducción con OK, 2) abanico de cartas tras BARAJAR,
 * 3) carta elegida con el botón OBTENER LA RESPUESTA, 4) resultado con fecha e interpretación.
 */
@Composable
fun SiNoScreen(onVolver: () -> Unit) {
    var fase by remember { mutableStateOf(FaseSiNo.INTRO) }
    var mazo by remember { mutableStateOf(nuevaTirada(List(7) { "" })) }
    var elegida by remember { mutableStateOf<Int?>(null) }
    var sonido by remember { mutableStateOf(false) }
    var orden by remember { mutableStateOf((0..6).toList()) }
    var barajando by remember { mutableStateOf(false) }
    var apiladas by remember { mutableStateOf(false) }

    // Al entrar en BARAJAR las cartas se deslizan hasta el abanico; al pulsar BARAJAR
    // se intercambian de posición varias veces (como mezclándose) y luego se asigna un mazo nuevo.
    LaunchedEffect(fase, barajando) {
        if (fase == FaseSiNo.BARAJAR) {
            if (barajando) {
                repeat(5) {
                    orden = orden.shuffled()
                    delay(170)
                }
                mazo = nuevaTirada(List(7) { "" })
                elegida = null
                barajando = false
                apiladas = true
                orden = (0..6).toList()
            } else {
                apiladas = false
                orden = listOf(6, 5, 4, 3, 2, 1, 0)
                delay(80)
                orden = (0..6).toList()
            }
        }
    }

    FondoEstrellado {
        Box(modifier = Modifier.fillMaxSize()) {
            when (fase) {
                FaseSiNo.INTRO -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-46).dp)
                            .fillMaxWidth()
                            .padding(horizontal = 30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF22354F))
                            .border(2.dp, RosaBorde, RoundedCornerShape(6.dp))
                            .padding(20.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Respira hondo y piensa una pregunta de respuesta Sí o No. Escoge la carta del Tarot que te dará una respuesta directa.",
                                color = RosaTitulo,
                                fontSize = 20.sp,
                                lineHeight = 27.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            BotonGrande("OK") { fase = FaseSiNo.BARAJAR }
                        }
                    }
                    MazoEnPie(Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp))
                    BotonBarajar(
                        activo = false,
                        onClick = {},
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 34.dp)
                    )
                }

                FaseSiNo.BARAJAR -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        mazo.forEachIndexed { i, _ ->
                            val slot = if (apiladas) 3 else orden.getOrElse(i) { i }
                            val duracion = if (barajando) 170 else 380
                            val xAnim by animateDpAsState(
                                46.dp * (slot - 3) + (if (apiladas) (i * 1).dp else 0.dp),
                                tween(duracion), label = "barajarX"
                            )
                            val yAnim by animateDpAsState(
                                if (apiladas) (i * 2).dp else (abs(slot - 3) * 8).dp,
                                tween(duracion), label = "barajarY"
                            )
                            val rotAnim by animateFloatAsState((slot - 3) * 2.5f, tween(duracion), label = "barajarRot")
                            Box(
                                modifier = Modifier
                                    .offset(x = xAnim, y = yAnim)
                                    .zIndex(if (apiladas) i.toFloat() else if (barajando) 10f + i else slot.toFloat())
                                    .graphicsLayer {
                                        rotationZ = rotAnim
                                        val escala = if (barajando) 1.06f else 1f
                                        scaleX = escala
                                        scaleY = escala
                                    }
                                    .width(134.dp)
                                    .clickable(enabled = !barajando) {
                                        if (apiladas) {
                                            apiladas = false
                                        } else {
                                            elegida = i
                                            fase = FaseSiNo.ELEGIDA
                                        }
                                    }
                            ) {
                                DorsoCarta(Modifier.fillMaxSize())
                            }
                        }
                    }
                    if (apiladas) {
                        Text(
                            "Toca el mazo para extender las cartas",
                            color = RosaTitulo,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 262.dp)
                        )
                    }
                    BotonBarajar(
                        activo = true,
                        onClick = { if (!barajando) barajando = true },
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 34.dp)
                    )
                }

                FaseSiNo.ELEGIDA -> {
                    val enTirada = mazo[elegida ?: 0]
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(top = 66.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(enTirada.carta.nombre, color = Color.White, fontSize = 19.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(14.dp))
                        FrenteReal(enTirada.carta, enTirada.reverso, Modifier.width(140.dp))
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp)
                    ) {
                        BotonGrande("OBTENER LA RESPUESTA") { fase = FaseSiNo.RESULTADO }
                    }
                    MazoEnPie(Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp))
                }

                FaseSiNo.RESULTADO -> {
                    val enTirada = mazo[elegida ?: 0]
                    val respuesta = when {
                        enTirada.reverso -> "No"
                        enTirada.carta.siNo > 0 -> "Sí"
                        enTirada.carta.siNo < 0 -> "No"
                        else -> "Depende"
                    }
                    val interpretacion = when (respuesta) {
                        "Sí" -> enTirada.carta.derecho
                        "No" -> enTirada.carta.reverso
                        else -> enTirada.carta.derecho + " " + enTirada.carta.reverso
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        BarraResultado(sonido, onVolver) { sonido = !sonido }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val fecha = remember {
                                SimpleDateFormat("d-MMM-yyyy", Locale("es", "ES"))
                                    .format(Date()).lowercase(Locale("es", "ES"))
                            }
                            Text(
                                fecha,
                                color = RosaTitulo,
                                fontSize = 31.sp,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Column(
                                modifier = Modifier
                                    .width(196.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB)))
                                    .border(2.dp, RosaBorde, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(enTirada.carta.nombre, color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(10.dp))
                                FrenteReal(enTirada.carta, enTirada.reverso, Modifier.fillMaxWidth())
                            }
                            Spacer(Modifier.height(20.dp))
                            Text(respuesta, color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(18.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.verticalGradient(listOf(AzulTarjetaA, AzulTarjetaB)))
                                    .border(2.dp, RosaBorde, RoundedCornerShape(16.dp))
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "✪ Interpretación ✪",
                                    color = RosaTitulo,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    interpretacion,
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    lineHeight = 27.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            Row {
                                Button(
                                    onClick = {
                                        mazo = nuevaTirada(List(7) { "" })
                                        elegida = null
                                        fase = FaseSiNo.INTRO
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MagentaBarra)
                                ) { Text("Otra pregunta") }
                                Spacer(Modifier.width(12.dp))
                                OutlinedButton(onClick = onVolver) { Text("Volver al menú", color = Color.White) }
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
            if (fase != FaseSiNo.RESULTADO) {
                Text(
                    "←",
                    color = Color.White,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(18.dp)
                        .clickable { onVolver() }
                )
            }
        }
    }
}

@Composable
private fun MazoEnPie(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 116.dp, height = 188.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 10.dp, y = 9.dp)
                .size(width = 104.dp, height = 168.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF5468A8))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 5.dp, y = 4.dp)
                .size(width = 104.dp, height = 168.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF6B7FB8))
        )
        DorsoCarta(Modifier.fillMaxSize())
    }
}

@Composable
private fun BotonBarajar(activo: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(98.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF141B52).copy(alpha = if (activo) 0.95f else 0.8f))
            .border(3.dp, if (activo) RosaBorde else RosaBorde.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .clickable(enabled = activo) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "BARAJAR",
            color = if (activo) Color.White else Color.White.copy(alpha = 0.45f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BotonGrande(texto: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF303DC4), Color(0xFF232E9C))))
            .border(3.dp, RosaBorde, RoundedCornerShape(29.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BarraResultado(sonido: Boolean, onVolver: () -> Unit, onSonido: () -> Unit) {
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
                "←",
                color = Color.White,
                fontSize = 26.sp,
                modifier = Modifier.padding(horizontal = 10.dp).clickable { onVolver() }
            )
            Text(
                "Tarot",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 12.dp)
            )
            Text(
                if (sonido) "🔊" else "🔇",
                fontSize = 22.sp,
                modifier = Modifier.padding(horizontal = 10.dp).clickable { onSonido() }
            )
        }
    }
}
