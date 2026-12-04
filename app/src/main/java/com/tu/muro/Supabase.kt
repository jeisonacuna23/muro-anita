package com.tu.muro

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException

const val SUPABASE_URL = "https://qbcnsdfirsecnvnblopi.supabase.co"
const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InFiY25zZGZpcnNlY252bmJsb3BpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTE4NzEwNjYsImV4cCI6MjEwNzQ0NzA2Nn0.D_T26x32_mejKikTTtFlP8heIy4b5LfCRb5S07KOulU"
const val SPACE_ID     = "nosotros"
const val MI_NOMBRE            = "yo"

data class Post(
    val id: String,
    val author: String,
    val texto: String,
    val tipo: String,
    val imagenUrl: String?
)

object Supabase {
    private val client = OkHttpClient()

    suspend fun cargar(): List<Post> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/posts?space_id=eq.$SPACE_ID&order=creado.desc&select=id,author,texto,tipo,imagen_url")
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .build()
        val body = client.newCall(req).execute().use { it.body?.string() ?: "[]" }
        val arr = JSONArray(body)
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Post(
                id = o.optString("id"),
                author = o.optString("author"),
                texto = o.optString("texto"),
                tipo = o.optString("tipo", "texto"),
                imagenUrl = if (o.isNull("imagen_url")) null else o.optString("imagen_url")
            )
        }
    }

    suspend fun enviarTexto(author: String, texto: String) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("space_id", SPACE_ID)
            put("author", author)
            put("texto", texto)
            put("tipo", "texto")
        }
        post(json)
    }

    suspend fun subirFoto(context: Context, uri: Uri, author: String) = withContext(Dispatchers.IO) {
        val bytes = comprimirImagen(context, uri)
        val nombre = "foto-${System.currentTimeMillis()}-$author.jpg"

        val reqUpload = Request.Builder()
            .url("$SUPABASE_URL/storage/v1/object/fotos/$nombre")
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .addHeader("Content-Type", "image/jpeg")
            .post(bytes.toRequestBody("image/jpeg".toMediaType()))
            .build()
        val resp = client.newCall(reqUpload).execute()
        if (!resp.isSuccessful) {
            val err = resp.body?.string() ?: ""
            resp.close()
            throw IOException("Upload falló: ${resp.code} $err")
        }
        resp.close()

        val urlPublica = "$SUPABASE_URL/storage/v1/object/public/fotos/$nombre"
        val json = JSONObject().apply {
            put("space_id", SPACE_ID)
            put("author", author)
            put("texto", "")
            put("tipo", "foto")
            put("imagen_url", urlPublica)
        }
        post(json)
    }

    private fun post(json: JSONObject) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/posts")
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=minimal")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(req).execute().close()
    }

    private fun comprimirImagen(
        context: Context,
        uri: Uri,
        maxAncho: Int = 1280,
        calidad: Int = 80
    ): ByteArray {
        // 1) Leer solo las dimensiones (sin cargar la foto entera a memoria)
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, optsBounds)
        }
        val anchoOriginal = optsBounds.outWidth
        if (anchoOriginal <= 0) throw IOException("Imagen inválida")

        // 2) Calcular inSampleSize (potencia de 2) para no reventar la memoria
        var sample = 1
        while (anchoOriginal / sample > maxAncho * 2) sample *= 2

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmapOriginal = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: throw IOException("No se pudo decodificar la imagen")

        // 3) Reescalar al ancho máximo exacto si hace falta
        val bitmapFinal: Bitmap = if (bitmapOriginal.width > maxAncho) {
            val factor = maxAncho.toFloat() / bitmapOriginal.width
            val nuevoAlto = (bitmapOriginal.height * factor).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmapOriginal, maxAncho, nuevoAlto, true)
                .also { if (it !== bitmapOriginal) bitmapOriginal.recycle() }
        } else {
            bitmapOriginal
        }

        // 4) Comprimir a JPEG
        val salida = ByteArrayOutputStream()
        bitmapFinal.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
        bitmapFinal.recycle()
        return salida.toByteArray()
    }
}
