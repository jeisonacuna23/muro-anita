package com.tu.muro

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val EMOJIS = listOf(
    "❤️","😘","🥰","😍","💕","💖","💘","💝",
    "😊","😂","🤗","😻","🌹","🌸","🌺","🌷",
    "☀️","🌈","⭐","✨","🎉","🎁","🍫","🍓",
    "🐻","🐰","🐱","🐶","🦋","🐢","🦊","🐼",
    "😴","🥺","😭","😅","🙈","💤","🍕","🍦"
)

@Composable
fun StickerPicker(onElegir: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(EMOJIS) { e ->
                Text(
                    text = e,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onElegir(e) }
                        .padding(4.dp)
                )
            }
        }
    }
}
