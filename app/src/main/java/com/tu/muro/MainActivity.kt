package com.tu.muro

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.statusBarColor = Color.parseColor("#1976D2")

        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.parseColor("#64B5F6")

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    var pantalla by remember { mutableStateOf("menu") }
    when (pantalla) {
        "menu"   -> MenuScreen(
            onAbrirAlbum = { pantalla = "fotos" },
            onAbrirVideos = { pantalla = "videos" },
            onAbrirEditor = { pantalla = "editor" }
        )
        "fotos"  -> FotosScreen(onVolver = { pantalla = "menu" })
        "videos" -> VideosScreen(onVolver = { pantalla = "menu" })
        "editor" -> EditorScreen(onVolver = { pantalla = "menu" })
    }
}
