package com.tu.muro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FotoLocal(val resId: Int, val rotacion: Float)

val FOTOS_LOCALES: List<FotoLocal> = listOf(
    FotoLocal(R.drawable.foto1,  -3f),
    FotoLocal(R.drawable.foto2,   2f),
    FotoLocal(R.drawable.foto3,  -1f),
    FotoLocal(R.drawable.foto4,   3f),
    FotoLocal(R.drawable.foto5,  -2f),
    FotoLocal(R.drawable.foto6,   1f),
    FotoLocal(R.drawable.foto7,  -4f),
    FotoLocal(R.drawable.foto8,   2f),
    FotoLocal(R.drawable.foto9,  -2f),
    FotoLocal(R.drawable.foto10,  3f),
    FotoLocal(R.drawable.foto11, -1f),
    FotoLocal(R.drawable.foto12,  2f),
    FotoLocal(R.drawable.foto13, -3f),
    FotoLocal(R.drawable.foto14,  1f),
    FotoLocal(R.drawable.foto15, -2f),
    FotoLocal(R.drawable.foto16,  3f),
    FotoLocal(R.drawable.foto17, -2f)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FotosScreen(onVolver: () -> Unit) {
    BackHandler { onVolver() }

    var indiceAmpliado by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuestras fotos") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(FOTOS_LOCALES.size) { i ->
                PolaroidMini(FOTOS_LOCALES[i]) { indiceAmpliado = i }
            }
        }

        indiceAmpliado?.let { idx ->
            VisorPolaroid(
                indiceInicial = idx,
                onCerrar = { indiceAmpliado = null }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PolaroidMini(foto: FotoLocal, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .rotate(foto.rotacion)
            .clickable { onClick() }
    ) {
        Column(
            Modifier
                .background(Color.White, RoundedCornerShape(4.dp))
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 22.dp)
        ) {
            Image(
                painter = painterResource(id = foto.resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VisorPolaroid(indiceInicial: Int, onCerrar: () -> Unit) {
    val pagerState = rememberPagerState(
        initialPage = indiceInicial,
        pageCount = { FOTOS_LOCALES.size }
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xF2000000))
            .clickable { onCerrar() }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp
        ) { page ->
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
                        .clickable { /* absorber el click para que no cierre */ },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = FOTOS_LOCALES[page].resId),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "J&A26",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = Color(0xFF222222)
                    )
                }
            }
        }

        // Botón de cerrar arriba a la derecha
        IconButton(
            onClick = onCerrar,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text("✕", color = Color.White, fontSize = 28.sp)
        }
    }
}
