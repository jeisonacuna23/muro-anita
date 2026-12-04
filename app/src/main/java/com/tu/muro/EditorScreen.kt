package com.tu.muro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(onVolver: () -> Unit) {
    BackHandler { onVolver() }

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var dia by remember { mutableStateOf("") }
    var mes by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var publicando by remember { mutableStateOf(false) }
    var mensajeEstado by remember { mutableStateOf<String?>(null) }

    val fechaValida: Long? = remember(dia, mes, anio) {
        try {
            val d = dia.trim().toInt()
            val m = mes.trim().toInt()
            val a = anio.trim().toInt()
            if (d in 1..31 && m in 1..12 && a in 2020..2100) {
                HitosRemotos.fechaEnVE(a, m, d)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Añadir hito") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                "Fecha del hito",
                fontSize = 16.sp,
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dia,
                    onValueChange = { if (it.length <= 2) dia = it.filter { c -> c.isDigit() } },
                    label = { Text("Día") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = mes,
                    onValueChange = { if (it.length <= 2) mes = it.filter { c -> c.isDigit() } },
                    label = { Text("Mes") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = anio,
                    onValueChange = { if (it.length <= 4) anio = it.filter { c -> c.isDigit() } },
                    label = { Text("Año") },
                    modifier = Modifier.weight(1.3f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Texto del hito",
                fontSize = 16.sp,
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = contenido,
                onValueChange = { contenido = it },
                placeholder = { Text("Escribe el mensaje bonito...") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                maxLines = 8
            )

            Spacer(Modifier.height(24.dp))

            Text(
                "Vista previa",
                fontSize = 16.sp,
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFCCCCCC), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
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
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (fechaValida != null) formatearFechaVE(fechaValida) else "fecha inválida",
                            fontFamily = COURIER,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0B3C5D)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (contenido.isBlank()) "aquí aparecerá el texto del hito" else contenido,
                            fontFamily = COURIER,
                            fontSize = 12.sp,
                            color = if (contenido.isBlank()) Color(0xFF999999) else Color(0xFF1F2933),
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val fecha = fechaValida
                    if (fecha == null) {
                        mensajeEstado = "Completa bien la fecha"
                        return@Button
                    }
                    if (contenido.isBlank()) {
                        mensajeEstado = "Escribe el texto del hito"
                        return@Button
                    }
                    publicando = true
                    mensajeEstado = null
                    scope.launch {
                        val ok = HitosRemotos.publicar(fecha, contenido.trim())
                        publicando = false
                        if (ok) {
                            mensajeEstado = "✓ Hito publicado. Aparecerá el día indicado."
                            dia = ""; mes = ""; anio = ""; contenido = ""
                        } else {
                            mensajeEstado = "Error al publicar. Intenta de nuevo."
                        }
                    }
                },
                enabled = !publicando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
            ) {
                if (publicando) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Publicar hito", fontSize = 16.sp, color = Color.White)
                }
            }

            mensajeEstado?.let { msg ->
                Spacer(Modifier.height(14.dp))
                Text(
                    msg,
                    fontSize = 14.sp,
                    color = if (msg.startsWith("✓")) Color(0xFF2E7D32) else Color(0xFFC62828),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
