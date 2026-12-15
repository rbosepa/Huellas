package com.example.huellas

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
@Composable
fun ubicacionActual(tienePermiso: Boolean): Location? {
    val contexto = LocalContext.current
    var ubicacion by remember { mutableStateOf<Location?>(null) }

    DisposableEffect(tienePermiso) {
        val gestor = contexto.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val oyente = LocationListener { nueva -> ubicacion = nueva }

        if (tienePermiso) {
            val proveedores = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER
            )
            for (proveedor in proveedores) {
                try {
                    if (gestor.isProviderEnabled(proveedor)) {
                        if (ubicacion == null) {
                            ubicacion = gestor.getLastKnownLocation(proveedor)
                        }
                        gestor.requestLocationUpdates(proveedor, 5000L, 10f, oyente)
                    }
                } catch (e: SecurityException) {
                    // No hay permiso para este proveedor: lo ignoramos
                }
            }
        }

        onDispose {
            gestor.removeUpdates(oyente)
        }
    }

    return ubicacion
}

@Composable
fun ciudadActual(ubicacion: Location?): String? {
    val contexto = LocalContext.current
    var ciudad by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ubicacion) {
        if (ubicacion != null) {
            val encontrada = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(contexto, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val direcciones = geocoder.getFromLocation(
                        ubicacion.latitude, ubicacion.longitude, 1
                    )
                    val direccion = direcciones?.firstOrNull()
                    val lugar = direccion?.locality ?: direccion?.subLocality
                    val provincia = direccion?.subAdminArea ?: direccion?.adminArea
                    if (lugar != null && provincia != null && !lugar.contains(provincia)) {
                        "$lugar, $provincia"
                    } else {
                        lugar ?: provincia
                    }
                } catch (e: Exception) {
                    null
                }
            }
            if (encontrada != null) {
                ciudad = encontrada
            }
        }
    }

    return ciudad
}