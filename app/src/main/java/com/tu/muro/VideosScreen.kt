package com.tu.muro

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.MediaController
import android.widget.VideoView

data class VideoItem(val videoRes: Int, val thumbRes: Int, val nombre: String)

val LISTA_VIDEOS = listOf(
    VideoItem(R.raw.video1, R.drawable.thumb1, "Video 1"),
    VideoItem(R.raw.video2, R.drawable.thumb2, "Video 2"),
    VideoItem(R.raw.video3, R.drawable.thumb3, "Video 3"),
    VideoItem(R.raw.video4, R.drawable.thumb4, "Video 4"),
    VideoItem(R.raw.video5, R.drawable.thumb5, "Video 5"),
    VideoItem(R.raw.video6, R.drawable.thumb6, "Video 6"),
    VideoItem(R.raw.video7, R.drawable.thumb7, "Video 7"),
    VideoItem(R.raw.video8, R.drawable.thumb8, "Video 8"),
    VideoItem(R.raw.video9, R.drawable.thumb9, "Video 9")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosScreen(onVolver: () -> Unit) {
    var indiceSeleccionado by remember { mutableStateOf<Int?>(null) }

    if (indiceSeleccionado == null) {
        ListaVideos(
            onVolver = onVolver,
            onElegir = { indiceSeleccionado = it }
        )
    } else {
        ReproductorVideos(
            indiceInicial = indiceSeleccionado!!,
            onVolverALista = { indiceSeleccionado = null },
            onVolverAlMenu = onVolver
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaVideos(onVolver: () -> Unit, onElegir: (Int) -> Unit) {
    BackHandler { onVolver() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NO ABRIR!") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(LISTA_VIDEOS.size) { i ->
                val v = LISTA_VIDEOS[i]
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
                        .clickable { onElegir(i) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = v.thumbRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            v.nombre,
                            fontSize = 16.sp,
                            color = Color(0xFF1976D2)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun ReproductorVideos(
    indiceInicial: Int,
    onVolverALista: () -> Unit,
    onVolverAlMenu: () -> Unit
) {
    BackHandler { onVolverALista() }

    val pagerState = rememberPagerState(
        initialPage = indiceInicial,
        pageCount = { LISTA_VIDEOS.size }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NO ABRIR!") },
                navigationIcon = {
                    IconButton(onClick = onVolverALista) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a la lista")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                VideoPlayer(
                    resId = LISTA_VIDEOS[page].videoRes,
                    key = page
                )
            }

            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .background(Color(0x80000000), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "${pagerState.currentPage + 1} / ${LISTA_VIDEOS.size}",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun VideoPlayer(resId: Int, key: Int) {
    val context = LocalContext.current
    var videoView by remember { mutableStateOf<VideoView?>(null) }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                val uri = Uri.parse("android.resource://${ctx.packageName}/$resId")
                setVideoURI(uri)
                val controller = MediaController(ctx)
                controller.setAnchorView(this)
                setMediaController(controller)
                setOnPreparedListener {
                    it.isLooping = false
                    start()
                }
                videoView = this
            }
        },
        modifier = Modifier.fillMaxSize(),
        update = { view ->
            videoView = view
        }
    )

    DisposableEffect(key) {
        onDispose {
            videoView?.stopPlayback()
        }
    }
}
