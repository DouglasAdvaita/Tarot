package com.tarot.app

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Nombre de archivo de la imagen de una carta: minúsculas, sin acentos y con guiones. */
fun slugCarta(nombre: String): String {
    val mapa = mapOf('á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ú' to 'u', 'ñ' to 'n', 'ü' to 'u')
    val base = nombre.lowercase().map { mapa[it] ?: it }.joinToString("")
    return base.replace(Regex("[^a-z0-9]+"), "-").trim('-') + ".jpg"
}

/**
 * Frente de la carta con la ilustración real Rider-Waite (assets/cartas/<slug>.jpg).
 * Si una carta no tuviera imagen, se usa el frente clásico con símbolo como respaldo.
 * Cuando la carta sale invertida, la imagen se gira 180°, como en una lectura real.
 */
@Composable
fun FrenteReal(carta: Carta, reverso: Boolean, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val bitmap = remember(carta.nombre) {
        try {
            contexto.assets.open("cartas/${slugCarta(carta.nombre)}").use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }
    if (bitmap == null) {
        FrenteCarta(carta, reverso, modifier)
        return
    }
    Box(
        modifier = modifier
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(10.dp))
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = carta.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = if (reverso) 180f else 0f }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(3.dp, Color(0xFFA8842F), RoundedCornerShape(10.dp))
        )
    }
}
