package com.tu.muro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onVolver: () -> Unit,
    onAbrirFotos: () -> Unit
) {
    BackHandler { onVolver() }

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var mostrarStickers by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    suspend fun cargar() {
        try { posts = Supabase.cargar() } catch (_: Exception) {}
    }

    LaunchedEffect(Unit) {
        while (true) {
            cargar()
            delay(5000)
        }
    }

    fun enviar() {
        val texto = input.trim()
        if (texto.isEmpty()) return
        input = ""
        mostrarStickers = false
        scope.launch {
            try {
                Supabase.enviarTexto(MI_NOMBRE, texto)
                cargar()
                listState.animateScrollToItem(0)
            } catch (_: Exception) {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuestro chat") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onAbrirFotos) {
                        Icon(Icons.Default.Image, contentDescription = "Fotos")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 8.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(posts) { p ->
                    if (p.tipo != "foto") BurbujaTexto(p)
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { mostrarStickers = !mostrarStickers }) {
                    Text("😀", fontSize = 24.sp)
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe...") },
                    maxLines = 4
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = { enviar() },
                    enabled = input.isNotBlank()
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Enviar", tint = COLOR_YO)
                }
            }

            if (mostrarStickers) {
                StickerPicker(
                    onElegir = { emoji ->
                        input = emoji
                        mostrarStickers = false
                    }
                )
            }
        }
    }
}

@Composable
fun BurbujaTexto(p: Post) {
    val mio = p.author == MI_NOMBRE
    val colorFondo = when (p.author) {
        "yo"   -> COLOR_YO
        "ella" -> COLOR_ELLA
        else   -> Color(0xFFE0E0E0)
    }
    val colorTexto = if (p.author == "yo" || p.author == "ella") Color.White else Color.Black

    val esSticker = esEmojiSolo(p.texto)

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mio) Arrangement.End else Arrangement.Start
    ) {
        if (esSticker) {
            Text(p.texto, fontSize = 56.sp, modifier = Modifier.padding(4.dp))
        } else {
            Surface(
                color = colorFondo,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Text(
                    text = p.texto,
                    color = colorTexto,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

fun esEmojiSolo(s: String): Boolean {
    val t = s.trim()
    if (t.isEmpty() || t.length > 12) return false
    val cps = t.codePoints().toArray()
    if (cps.size > 8) return false
    return cps.all { cp ->
        cp in 0x1F000..0x1FAFF ||
        cp in 0x2600..0x27BF   ||
        cp in 0x2190..0x21FF   ||
        cp in 0x2B00..0x2BFF   ||
        cp in 0xFE00..0xFE0F   ||
        cp == 0x200D           ||
        cp in 0x1F1E6..0x1F1FF
    }
}
