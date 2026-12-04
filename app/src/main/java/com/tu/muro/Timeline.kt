package com.tu.muro

import java.util.Calendar
import java.util.TimeZone

val TZ_VE: TimeZone = TimeZone.getTimeZone("America/Caracas")

data class Hito(val fecha: Long, val contenido: String)

fun fechaVE(anio: Int, mes: Int, dia: Int, hora: Int, minuto: Int): Long {
    val cal = Calendar.getInstance(TZ_VE)
    cal.set(anio, mes - 1, dia, hora, minuto, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

val FECHA_INICIO = fechaVE(2025, 11, 26, 11, 54)
val FECHA_DESBLOQUEO = fechaVE(2026, 6, 26, 11, 54)

fun generarHitos(ahora: Long): List<Hito> {
    val hitos = mutableListOf<Hito>()

    hitos.add(Hito(
        FECHA_INICIO,
        "nuestro inicio ❤️\n" +
        "¡TE AMO! y quiero que... ..seamos novios.\n" +
        "Respuesta: Sí, sí acepto 💕"
    ))

    val fecha7Dic = fechaVE(2025, 12, 7, 12, 0)
    if (ahora >= fecha7Dic) {
        hitos.add(Hito(
            fecha7Dic,
            "Anuncio de Noviazgo en Terrazas\n" +
            "• Día especial\n" +
            "• Familia presente\n" +
            "• Momento inolvidable\n" +
            "Y yo: happy 😍\n" +
            "• Almuerzo y tarde de domingo Juntos ❤️"
        ))
    }

    val fecha14Dic = fechaVE(2025, 12, 14, 12, 0)
    if (ahora >= fecha14Dic) {
        hitos.add(Hito(
            fecha14Dic,
            "Anuncio de Noviazgo (sabana)\n" +
            "• Día especial en la sabana\n" +
            "• Invitación a comer juntos ❤️\n" +
            "• Familia y amigos celebrando\n" +
            "• Momento inolvidable\n" +
            "Y yo seguía: happy 😍"
        ))
    }

    val totalDias = ((ahora - FECHA_INICIO) / (1000L * 60 * 60 * 24)).toInt()
    val calIni = Calendar.getInstance(TZ_VE).apply { timeInMillis = FECHA_INICIO }
    val calHoy = Calendar.getInstance(TZ_VE).apply { timeInMillis = ahora }
    val totalMeses = (calHoy.get(Calendar.YEAR) - calIni.get(Calendar.YEAR)) * 12 +
                     (calHoy.get(Calendar.MONTH) - calIni.get(Calendar.MONTH))

    if (totalDias >= 30) {
        val f = Calendar.getInstance(TZ_VE).apply {
            timeInMillis = FECHA_INICIO; add(Calendar.MONTH, 1)
        }.timeInMillis
        hitos.add(Hito(f, "¡Un mes juntos! Cada día contigo es un regalo."))
    }

    if (totalDias >= 100) {
        val f = Calendar.getInstance(TZ_VE).apply {
            timeInMillis = FECHA_INICIO; add(Calendar.DAY_OF_MONTH, 100)
        }.timeInMillis
        hitos.add(Hito(f, "100 días de sonrisas, complicidad y momentos únicos."))
    }

    if (totalDias >= 365) {
        val f = Calendar.getInstance(TZ_VE).apply {
            timeInMillis = FECHA_INICIO; add(Calendar.YEAR, 1)
        }.timeInMillis
        hitos.add(Hito(f, "¡Un año de felicidad! Eres lo mejor que me ha pasado."))
    }

    for (i in 2..totalMeses) {
        if (i == 7 || i == 8 || i == 9 || i == 10) continue
        val f = Calendar.getInstance(TZ_VE).apply {
            timeInMillis = FECHA_INICIO; add(Calendar.MONTH, i)
        }.timeInMillis
        if (f < ahora) {
            val contenido = when (i) {
                3 -> "3 meses juntos preciosa ❤️ te amo un montón, han sido los 93 días más bonitos de mi vida, deseo que sean muchos días más, TE AMO ANITA PRECIOSA."
                4 -> "4 meses juntos, mi amor. Cada día a tu lado es un sueño hecho realidad. Gracias por existir y por llenar mi vida de luz. Te amo infinito. 💕"
                5 -> "5 meses ya... parece que fue ayer cuando empezamos. Eres lo mejor que me ha pasado, mi compañera, mi todo. Te amo, preciosa. ❤️"
                else -> "$i meses juntos. Mi amor por ti crece cada día más. te amo mi niña preciosa 💕"
            }
            hitos.add(Hito(f, contenido))
        }
    }

    if (ahora >= FECHA_DESBLOQUEO) {
        hitos.add(Hito(
            FECHA_DESBLOQUEO,
            "7 meses juntos mi amor 💕, te amo con todo mi corazón, eres mi razón de ser, mi vida, mi todo. ¡Feliz 7mo mes mi niña preciosa! TE AMO TE AMO TE AMO 😘😘😘😘 me haces muy muy feliz MI novia hermosa 😍😍😍😍❤️"
        ))
    }

    val fechaJulio2026 = fechaVE(2026, 7, 26, 11, 54)
    if (ahora >= fechaJulio2026) {
        hitos.add(Hito(
            fechaJulio2026,
            "8 meses juntos mi amor 💙, ocho meses llenos de risas y momentos que guardo como un tesoro. Cada día aprendo a quererte un poco más, Anita preciosa. Gracias por ser mi paz, mi compañera y mi felicidad. TE AMO MI NOVIA HERMOSA 😍❤️ que sean muchos meses más juntos, preciosa mía."
        ))
    }

    val fechaSeptiembre2026 = fechaVE(2026, 8, 26, 11, 54)
    if (ahora >= fechaSeptiembre2026) {
        hitos.add(Hito(
            fechaSeptiembre2026,
            "9 meses juntos mi amor 💙, nueve meses de pura felicidad, de aprendizajes y de amor incondicional. Cada día a tu lado es un regalo, Anita preciosa. Gracias por ser mi compañera, mi amiga y mi amor. TE AMO MI NOVIA HERMOSA 😍❤️ que sean muchos meses más juntos, preciosa mía."
        ))
    }

    val fechaOctubre2026 = fechaVE(2026, 9, 26, 11, 54)
    if (ahora >= fechaOctubre2026) {
        hitos.add(Hito(
            fechaOctubre2026,
            "10 meses juntos mi amor 💙, diez meses de amor, risas y momentos que atesoro en lo más profundo de mi corazón. Cada día a tu lado es un regalo que no me canso de agradecer, Anita preciosa. Gracias por ser mi compañera, mi amiga, mi paz y mi amor. TE AMO MI NOVIA HERMOSA 😍❤️ que sean muchos meses más juntos, preciosa mía."
        ))
    }

    hitos.add(Hito(ahora, "Hoy, en este momento. Sigues siendo la persona más importante en mi vida."))

    hitos.sortBy { it.fecha }
    return hitos
}

fun formatearFechaVE(millis: Long): String {
    val cal = Calendar.getInstance(TZ_VE).apply { timeInMillis = millis }
    val meses = listOf("enero","febrero","marzo","abril","mayo","junio",
                       "julio","agosto","septiembre","octubre","noviembre","diciembre")
    return "${cal.get(Calendar.DAY_OF_MONTH)} de ${meses[cal.get(Calendar.MONTH)]} de ${cal.get(Calendar.YEAR)}"
}

fun calcularTotal(fechaInicio: Long, fechaFin: Long): String {
    val ini = Calendar.getInstance(TZ_VE).apply { timeInMillis = fechaInicio }
    val fin = Calendar.getInstance(TZ_VE).apply { timeInMillis = fechaFin }

    var anios = fin.get(Calendar.YEAR) - ini.get(Calendar.YEAR)
    var meses = fin.get(Calendar.MONTH) - ini.get(Calendar.MONTH)
    var dias  = fin.get(Calendar.DAY_OF_MONTH) - ini.get(Calendar.DAY_OF_MONTH)

    if (dias < 0) {
        meses -= 1
        val mesAnterior = Calendar.getInstance(TZ_VE).apply {
            set(fin.get(Calendar.YEAR), fin.get(Calendar.MONTH), 0)
        }
        dias += mesAnterior.get(Calendar.DAY_OF_MONTH)
    }
    if (meses < 0) { anios -= 1; meses += 12 }

    val totalDias = ((fechaFin - fechaInicio) / (1000L * 60 * 60 * 24)).toInt()

    return when {
        anios > 0 -> "$anios año${if (anios > 1) "s" else ""}, $meses mes${if (meses != 1) "es" else ""} y $dias día${if (dias != 1) "s" else ""}"
        meses > 0 -> "$meses mes${if (meses > 1) "es" else ""} y $dias día${if (dias != 1) "s" else ""}"
        else      -> "$totalDias día${if (totalDias != 1) "s" else ""} juntos"
    }
}

fun generarHitosCompletos(ahora: Long, remotos: List<HitoRemoto>): List<Hito> {
    val locales = generarHitos(ahora)
    val remotosComoHitos = remotos.map { r -> Hito(r.fecha, r.contenido) }

    // Formateador para comparar días exactos en zona Venezuela
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    sdf.timeZone = TZ_VE
    
    // Fechas de los hitos remotos
    val fechasRemotas = remotosComoHitos.map { 
        sdf.format(java.util.Date(it.fecha)) 
    }.toSet()

    // Filtramos los locales: si ya existe uno remoto con la misma fecha, lo ignoramos
    val localesFiltrados = locales.filter { h ->
        val fechaStr = sdf.format(java.util.Date(h.fecha))
        !fechasRemotas.contains(fechaStr)
    }

    val todos = (localesFiltrados + remotosComoHitos)
        .filter { MODO_EDITOR || it.fecha <= ahora }
        .sortedBy { it.fecha }

    return todos
}
