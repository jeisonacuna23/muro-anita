package com.tu.muro

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import android.util.Base64

data class HitoRemoto(
    val id: String,
    val fecha: Long,
    val contenido: String,
    val autor: String
)

object HitosRemotos {
    private val client = OkHttpClient()
    private const val PREFS = "hitos_cache"
    private const val KEY = "hitos"

    // === CONFIGURACIÓN DE GITHUB ===
    private const val GITHUB_OWNER = "jeisonacuna23"
    private const val GITHUB_REPO = "muro-data"
    private const val GITHUB_FILE = "hitos.json"
    private const val GITHUB_TOKEN = ""
    private const val GITHUB_API = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/contents/$GITHUB_FILE"
    // ================================

    private fun millisAIso(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
        sdf.timeZone = TZ_VE
        return sdf.format(Date(millis))
    }

    private fun isoAMillis(iso: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
            sdf.parse(iso)?.time ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    fun fechaEnVE(anio: Int, mes: Int, dia: Int): Long {
        val cal = Calendar.getInstance(TZ_VE)
        cal.set(anio, mes - 1, dia, 11, 54, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    suspend fun descargar(): List<HitoRemoto> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(GITHUB_API)
                .addHeader("Authorization", "Bearer $GITHUB_TOKEN")
                .addHeader("Accept", "application/vnd.github.v3+json")
                .build()
            val resp = client.newCall(req).execute()
            if (!resp.isSuccessful) return@withContext emptyList()
            
            val body = resp.body?.string() ?: ""
            val jsonFile = JSONObject(body)
            val contentB64 = jsonFile.getString("content").replace("\n", "").replace("\r", "")
            val contentJson = String(Base64.decode(contentB64, Base64.DEFAULT))
            
            val arr = if (contentJson.isBlank()) JSONArray() else JSONArray(contentJson)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                HitoRemoto(
                    id = o.optString("id"),
                    fecha = isoAMillis(o.optString("fecha")),
                    contenido = o.optString("contenido"),
                    autor = o.optString("autor", "Jei")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun publicar(fechaMillis: Long, contenido: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // 1. Obtener el archivo actual para sacar el SHA
            val getReq = Request.Builder()
                .url(GITHUB_API)
                .addHeader("Authorization", "Bearer $GITHUB_TOKEN")
                .addHeader("Accept", "application/vnd.github.v3+json")
                .build()
            val getResp = client.newCall(getReq).execute()
            if (!getResp.isSuccessful) return@withContext false
            
            val getBody = getResp.body?.string() ?: ""
            val jsonFile = JSONObject(getBody)
            val sha = jsonFile.getString("sha")
            val currentContentB64 = jsonFile.getString("content").replace("\n", "").replace("\r", "")
            val currentContentJson = String(Base64.decode(currentContentB64, Base64.DEFAULT))
            
            // 2. Añadir el nuevo hito al JSON
            val arr = if (currentContentJson.isBlank()) JSONArray() else JSONArray(currentContentJson)
            val nuevoHito = JSONObject().apply {
                put("id", java.util.UUID.randomUUID().toString())
                put("fecha", millisAIso(fechaMillis))
                put("contenido", contenido)
                put("autor", "Jei")
            }
            arr.put(nuevoHito)

            // 3. Codificar en Base64 y enviar (PUT)
            val newContentB64 = Base64.encodeToString(arr.toString().toByteArray(), Base64.NO_WRAP)
            val updateJson = JSONObject().apply {
                put("message", "Nuevo hito publicado")
                put("content", newContentB64)
                put("sha", sha)
            }
            val putReq = Request.Builder()
                .url(GITHUB_API)
                .addHeader("Authorization", "Bearer $GITHUB_TOKEN")
                .addHeader("Accept", "application/vnd.github.v3+json")
                .put(updateJson.toString().toRequestBody("application/json".toMediaType()))
                .build()
                
            client.newCall(putReq).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            false
        }
    }

    fun guardarCache(context: Context, hitos: List<HitoRemoto>) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = JSONArray()
        hitos.forEach { h ->
            arr.put(JSONObject().apply {
                put("id", h.id)
                put("fecha", h.fecha)
                put("contenido", h.contenido)
                put("autor", h.autor)
            })
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    fun leerCache(context: Context): List<HitoRemoto> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val str = prefs.getString(KEY, "[]") ?: "[]"
        return try {
            val arr = JSONArray(str)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                HitoRemoto(
                    id = o.optString("id"),
                    fecha = o.optLong("fecha"),
                    contenido = o.optString("contenido"),
                    autor = o.optString("autor", "Jei")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
