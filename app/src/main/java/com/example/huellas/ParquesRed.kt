package com.example.huellas

import android.location.Location
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject

val servidoresOverpass = listOf(
    "https://overpass-api.de/api/interpreter",
    "https://z.overpass-api.de/api/interpreter",
    "https://overpass.private.coffee/api/interpreter",
    "https://overpass.kumi.systems/api/interpreter",
    "https://overpass.openstreetmap.fr/api/interpreter"
)

fun buscarParques(latitud: Double, longitud: Double, radio: Int = 2000): List<Parque> {
    val consulta = "[out:json][timeout:15];(" +
            "nwr[\"leisure\"=\"park\"](around:$radio,$latitud,$longitud);" +
            "nwr[\"leisure\"=\"dog_park\"](around:$radio,$latitud,$longitud);" +
            ");out center;"
    val datos = URLEncoder.encode(consulta, "UTF-8")

    val errores = mutableListOf<String>()

    for (servidor in servidoresOverpass) {
        val nombreServidor = servidor.substringAfter("https://").substringBefore("/")
        try {
            val direccion = URL("$servidor?data=$datos")
            val conexion = direccion.openConnection() as HttpURLConnection
            conexion.connectTimeout = 8000
            conexion.readTimeout = 20000
            conexion.setRequestProperty("User-Agent", "HuellasApp/1.0 (proyecto universitario)")

            try {
                val codigo = conexion.responseCode
                if (codigo != 200) {
                    throw Exception("HTTP $codigo")
                }
                val texto = conexion.inputStream.bufferedReader().use { it.readText() }
                return leerParques(texto, latitud, longitud)
            } finally {
                conexion.disconnect()
            }
        } catch (e: Exception) {
            errores.add("$nombreServidor: ${e.javaClass.simpleName} ${e.message}")
        }
    }

    throw Exception(errores.joinToString("\n"))
}

fun leerParques(texto: String, latitud: Double, longitud: Double): List<Parque> {
    val elementos = JSONObject(texto).getJSONArray("elements")
    val parques = mutableListOf<Parque>()

    for (i in 0 until elementos.length()) {
        val elemento = elementos.getJSONObject(i)
        val etiquetas = elemento.optJSONObject("tags") ?: continue

        val ocio = etiquetas.optString("leisure")
        var nombre = etiquetas.optString("name")
        if (nombre.isEmpty()) {
            if (ocio == "dog_park") {
                nombre = "Área para perros"
            } else {
                continue
            }
        }

        val punto = elemento.optJSONObject("center") ?: elemento
        val lat = punto.optDouble("lat", Double.NaN)
        val lon = punto.optDouble("lon", Double.NaN)
        if (lat.isNaN() || lon.isNaN()) continue

        val perros = etiquetas.optString("dog")
        val tipo = if (ocio == "dog_park") {
            "Para perros"
        } else if (perros == "yes") {
            "Admite perros"
        } else if (perros == "leashed") {
            "Con correa"
        } else if (perros == "no") {
            "No admite perros"
        } else {
            "Sin datos"
        }

        val resultado = FloatArray(1)
        Location.distanceBetween(latitud, longitud, lat, lon, resultado)

        parques.add(Parque(nombre, resultado[0].toInt(), tipo, lat, lon))
    }

    return parques.sortedBy { it.distanciaMetros }.distinctBy { it.nombre.trim().lowercase() }
}