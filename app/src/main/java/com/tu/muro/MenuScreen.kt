package com.tu.muro

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ADJETIVOS = listOf(
    "preciosa", "hermosa", "bonita", "linda",
    "bella", "mi amor", "mi vida", "mi todo"
)

val COURIER = FontFamily(
    Font(R.font.courier_prime_regular, FontWeight.Normal),
    Font(R.font.courier_prime_bold, FontWeight.Bold)
)

val PLAYFAIR = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.Bold)
)

@Composable
fun MenuScreen(
    onAbrirAlbum: () -> Unit,
    onAbrirVideos: () -> Unit,
    onAbrirEditor: () -> Unit
) {
    val scrollTimeline = rememberScrollState()
    val scrollMenu = rememberScrollState()

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1976D2), Color(0xFF64B5F6))
                )
            )
    ) {
        val anchoPantalla = maxWidth
        val altoPantalla = maxHeight

        val tamTitulo = (anchoPantalla.value * 0.105f)
            .coerceIn(27f, 40f).sp
        val tamContador = (anchoPantalla.value * 0.105f)
            .coerceIn(25f, 38f).sp

        val margenHorizontal = if (anchoPantalla < 360.dp) 14.dp else 20.dp

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollMenu)
                .padding(horizontal = margenHorizontal)
                .padding(top = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Jeison & Anita",
                fontFamily = PLAYFAIR,
                fontWeight = FontWeight.Bold,
                fontSize = tamTitulo,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            SelloContador(tamContador)

            Spacer(Modifier.height(16.dp))

            ReproductorAudio()

            Spacer(Modifier.height(14.dp))

            TimelineContenido(scrollTimeline, altoPantalla)

            Spacer(Modifier.height(10.dp))

            TotalBox()

            Spacer(Modifier.height(14.dp))

            MensajeColonizado()

            Spacer(Modifier.height(18.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAbrirAlbum,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        "Ver álbum 📷",
                        fontSize = 14.sp,
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onAbrirVideos,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        "NO ABRIR!",
                        fontSize = 14.sp,
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (MODO_EDITOR) {
                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = onAbrirEditor,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33FFFFFF)
                    )
                ) {
                    Text(
                        "✍️  Añadir hito",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SelloContador(tamanoFuente: androidx.compose.ui.unit.TextUnit) {
    var texto by remember { mutableStateOf(calcularContador()) }

    LaunchedEffect(Unit) {
        while (true) {
            texto = calcularContador()
            delay(30_000)
        }
    }

    Box(
        Modifier
            .fillMaxWidth(0.88f)
            .rotate(-1.5f)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color(0xAA000000),
                spotColor = Color(0xAA000000)
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF5F5F5),
                        Color(0xFFBDBDBD),
                        Color(0xFFE0E0E0)
                    ),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(400f, 300f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 2.dp,
                color = Color(0xFF757575),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color(0x66000000),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = texto,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = tween(500),
                            initialOffsetY = { it }
                        ) + fadeIn(tween(500))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(500),
                            targetOffsetY = { -it }
                        ) + fadeOut(tween(500)))
                    },
                    label = "contador"
                ) { valor ->
                    Text(
                        valor,
                        fontFamily = PLAYFAIR,
                        fontSize = tamanoFuente,
                        color = Color(0xFF2C2C2C),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color(0x88000000),
                                offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                blurRadius = 3f
                            )
                        )
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    "desde el 26 de noviembre de 2025",
                    fontSize = 11.sp,
                    color = Color(0xFF4A4A4A),
                    fontFamily = COURIER,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

private fun calcularContador(): String {
    val ahora = System.currentTimeMillis()
    var diff = ahora - FECHA_INICIO
    if (diff < 0) return "0d 0h 0m"

    val dias = diff / (1000L * 60 * 60 * 24)
    diff %= (1000L * 60 * 60 * 24)
    val horas = diff / (1000L * 60 * 60)
    diff %= (1000L * 60 * 60)
    val minutos = diff / (1000L * 60)

    return "${dias}d ${horas}h ${minutos}m"
}

@Composable
private fun ReproductorAudio() {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var reproduciendo by remember { mutableStateOf(false) }
    var progreso by remember { mutableStateOf(0f) }
    var tiempoActual by remember { mutableStateOf("0:00") }
    var tiempoTotal by remember { mutableStateOf("0:00") }

    fun formatear(ms: Int): String {
        val totalSeg = ms / 1000
        val min = totalSeg / 60
        val seg = totalSeg % 60
        return "$min:${if (seg < 10) "0$seg" else "$seg"}"
    }

    DisposableEffect(Unit) {
        val mp = MediaPlayer.create(context, R.raw.musica)
        mp?.isLooping = false
        mp?.setOnCompletionListener {
            reproduciendo = false
            progreso = 0f
            tiempoActual = "0:00"
        }
        if (mp != null) {
            tiempoTotal = formatear(mp.duration)
        }
        mediaPlayer = mp
        onDispose { mp?.release() }
    }

    LaunchedEffect(reproduciendo) {
        while (reproduciendo) {
            mediaPlayer?.let { mp ->
                if (mp.duration > 0) {
                    progreso = mp.currentPosition.toFloat() / mp.duration.toFloat()
                    tiempoActual = formatear(mp.currentPosition)
                }
            }
            delay(500)
        }
    }

    Column(
        Modifier
            .fillMaxWidth(0.88f)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x33FFFFFF), Color(0x1AFFFFFF))
                ),
                RoundedCornerShape(16.dp)
            )
            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(Color.White, CircleShape)
                    .clickable {
                        mediaPlayer?.let { mp ->
                            if (mp.isPlaying) {
                                mp.pause()
                                reproduciendo = false
                            } else {
                                mp.start()
                                reproduciendo = true
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (reproduciendo) "Pausar" else "Reproducir",
                    tint = Color(0xFF1976D2)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color(0x44FFFFFF), RoundedCornerShape(2.dp))
                        .clickable {
                            mediaPlayer?.let { mp ->
                                if (mp.duration > 0) {
                                    mp.seekTo((progreso * mp.duration).toInt())
                                }
                            }
                        }
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progreso)
                            .background(Color.White, RoundedCornerShape(2.dp))
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        tiempoActual,
                        fontFamily = COURIER,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Text(
                        tiempoTotal,
                        fontFamily = COURIER,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MensajeColonizado() {
    Box(
        Modifier
            .fillMaxWidth(0.88f)
            .background(
                Color(0x33FFFFFF),
                RoundedCornerShape(10.dp)
            )
            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "tú toda preciosa y yo todo colonizado",
            fontFamily = COURIER,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF0B3C5D),
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun TotalBox() {
    var total by remember { mutableStateOf(calcularTotal(FECHA_INICIO, System.currentTimeMillis())) }

    LaunchedEffect(Unit) {
        while (true) {
            total = calcularTotal(FECHA_INICIO, System.currentTimeMillis())
            delay(60_000)
        }
    }

    Box(
        Modifier
            .fillMaxWidth(0.88f)
            .background(Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            total,
            fontFamily = PLAYFAIR,
            fontSize = 26.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TimelineContenido(
    scrollState: androidx.compose.foundation.ScrollState,
    altoPantalla: androidx.compose.ui.unit.Dp
) {
    var ahora by remember { mutableStateOf(System.currentTimeMillis()) }
    var hitosRemotos by remember { mutableStateOf<List<HitoRemoto>>(emptyList()) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        try {
            val descargados = HitosRemotos.descargar()
            HitosRemotos.guardarCache(context, descargados)
            hitosRemotos = descargados
        } catch (_: Exception) {
            hitosRemotos = HitosRemotos.leerCache(context)
        }
        while (true) {
            ahora = System.currentTimeMillis()
            delay(60_000)
        }
    }

    val hitos = remember(ahora, hitosRemotos) { generarHitosCompletos(ahora, hitosRemotos) }

    val alturaTimeline = (altoPantalla.value * 0.35f).dp
        .coerceAtLeast(180.dp)
        .coerceAtMost(320.dp)

    Box(
        Modifier
            .fillMaxWidth(0.88f)
            .height(alturaTimeline)
            .background(Color(0xF2FFFFFF), RoundedCornerShape(16.dp))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            hitos.forEach { hito ->
                HitoItem(hito)
            }
        }
    }
}

@Composable
private fun HitoItem(hito: Hito) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(18.dp).fillMaxHeight()
        ) {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .size(12.dp)
                    .background(Color(0xFF1976D2), CircleShape)
            )
            Box(
                Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF1976D2))
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(
            Modifier
                .weight(1f)
                .padding(bottom = 14.dp)
        ) {
            Text(
                formatearFechaVE(hito.fecha),
                fontFamily = COURIER,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF0B3C5D),
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                hito.contenido,
                fontFamily = COURIER,
                fontSize = 12.sp,
                color = Color(0xFF1F2933),
                lineHeight = 17.sp
            )
        }
    }
}
