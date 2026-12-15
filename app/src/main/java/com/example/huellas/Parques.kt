package com.example.huellas

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.huellas.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Parque(
    val nombre: String,
    val distanciaMetros: Int,
    val tipo: String,
    val latitud: Double,
    val longitud: Double
)

fun textoDistancia(metros: Int): String {
    return if (metros < 1000) {
        "$metros m"
    } else {
        String.format("%.1f km", metros / 1000.0)
    }
}

fun permisoConcedido(contexto: Context): Boolean {
    val precisa = ContextCompat.checkSelfPermission(
        contexto, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val aproximada = ContextCompat.checkSelfPermission(
        contexto, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return precisa || aproximada
}

fun abrirEnMapas(contexto: Context, parque: Parque) {
    val nombre = Uri.encode(parque.nombre)
    val direccion = Uri.parse(
        "geo:${parque.latitud},${parque.longitud}?q=${parque.latitud},${parque.longitud}($nombre)"
    )
    val intento = Intent(Intent.ACTION_VIEW, direccion)
    try {
        contexto.startActivity(intento)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(contexto, "No hay ninguna app de mapas instalada", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun PantallaParques(modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    var tienePermiso by remember { mutableStateOf(permisoConcedido(contexto)) }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        tienePermiso = resultado.values.any { it }
    }

    val ubicacion = ubicacionActual(tienePermiso)
    val ciudad = ciudadActual(ubicacion)
    val textoUbicacion = if (ubicacion == null) {
        "Buscando tu ubicación..."
    } else if (ciudad == null) {
        "Ubicación detectada"
    } else {
        "Cerca de $ciudad"
    }

    var parques by remember { mutableStateOf<List<Parque>>(emptyList()) }
    var mensaje by remember { mutableStateOf("Buscando parques...") }
    var hayError by remember { mutableStateOf(false) }
    var intento by remember { mutableStateOf(0) }
    var radioKm by rememberSaveable { mutableStateOf(2) }
    val tieneUbicacion = ubicacion != null

    LaunchedEffect(tieneUbicacion, intento, radioKm) {
        if (ubicacion != null) {
            hayError = false
            mensaje = "Buscando parques..."
            try {
                val encontrados = withContext(Dispatchers.IO) {
                    buscarParques(ubicacion.latitude, ubicacion.longitude, radioKm * 1000)
                }
                parques = encontrados
                mensaje = "No hay parques en un radio de $radioKm km."
            } catch (e: Exception) {
                Log.e("Huellas", "Error buscando parques", e)
                parques = emptyList()
                hayError = true
                mensaje = "No se pudieron cargar los parques. Comprueba tu conexión e inténtalo de nuevo."
            }
        }
    }

    var soloPerros by rememberSaveable { mutableStateOf(false) }

    val visibles = if (soloPerros) {
        parques.filter { it.tipo == "Para perros" }
    } else {
        parques
    }

    val mensajeVacio = if (soloPerros && parques.isNotEmpty()) {
        "No hay parques para perros cerca. Prueba a ampliar el radio."
    } else {
        mensaje
    }

    if (tienePermiso) {
        ListaParques(
            parques = visibles,
            textoUbicacion = textoUbicacion,
            mensajeVacio = mensajeVacio,
            hayError = hayError,
            onReintentar = { intento = intento + 1 },
            radioKm = radioKm,
            onCambiarRadio = { radioKm = it },
            soloPerros = soloPerros,
            onCambiarSolo = { soloPerros = it },
            onAbrir = { parque -> abrirEnMapas(contexto, parque) },
            modifier = modifier
        )
    } else {
        PantallaSinPermiso(
            onPedir = {
                pedirPermiso.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            modifier = modifier
        )
    }
}

@Composable
fun PantallaSinPermiso(onPedir: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxSize().padding(32.dp)
    ) {
        Text(
            text = "Necesitamos tu ubicación",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Solo la usamos para buscar parques cerca de ti. No la guardamos.",
            fontSize = 15.sp,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onPedir,
            colors = ButtonDefaults.buttonColors(containerColor = Verde)
        ) {
            Text(text = "Permitir ubicación")
        }
    }
}

@Composable
fun OpcionRadio(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Text(
        text = texto,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = if (seleccionado) Color.White else Verde,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (seleccionado) Verde else VerdeClaro)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
fun ListaParques(
    parques: List<Parque>,
    textoUbicacion: String,
    mensajeVacio: String,
    hayError: Boolean,
    onReintentar: () -> Unit,
    radioKm: Int,
    onCambiarRadio: (Int) -> Unit,
    soloPerros: Boolean,
    onCambiarSolo: (Boolean) -> Unit,
    onAbrir: (Parque) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Parques cercanos", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            text = if (parques.size == 1) "1 parque" else "${parques.size} parques",
            fontSize = 15.sp,
            color = TextoSecundario
        )
        Text(text = textoUbicacion, fontSize = 13.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Radio:", fontSize = 15.sp)
            for (km in listOf(2, 5, 10)) {
                OpcionRadio(
                    texto = "$km km",
                    seleccionado = km == radioKm,
                    onClick = { onCambiarRadio(km) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Solo parques para perros",
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = soloPerros,
                onCheckedChange = onCambiarSolo,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Verde,
                    checkedBorderColor = Verde,
                    uncheckedThumbColor = TextoSecundario,
                    uncheckedTrackColor = Color.White,
                    uncheckedBorderColor = TextoSecundario
                )
            )
        }
        Text(
            text = "Los datos sobre perros vienen de OpenStreetMap. Un parque sin etiqueta no significa que admita perros: comprueba la señalización.",
            fontSize = 12.sp,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (parques.isEmpty()) {
            Text(text = mensajeVacio, fontSize = 14.sp, color = TextoSecundario)
            if (hayError) {
                TextButton(onClick = onReintentar) {
                    Text(text = "Reintentar", color = Verde, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(parques) { parque ->
                val permitido = parque.tipo == "Para perros" ||
                        parque.tipo == "Admite perros" ||
                        parque.tipo == "Con correa"

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Borde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAbrir(parque) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = parque.nombre, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "A ${textoDistancia(parque.distanciaMetros)}",
                                fontSize = 14.sp,
                                color = TextoSecundario
                            )
                        }
                        if (parque.tipo != "Sin datos") {
                            Text(
                                text = parque.tipo,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (permitido) Verde else TextoSecundario,
                                modifier = Modifier
                                    .background(if (permitido) VerdeClaro else Borde, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListaParquesPreview() {
    HuellasTheme {
        ListaParques(
            parques = listOf(
                Parque("Parque de la Ribera", 350, "Para perros", 0.0, 0.0),
                Parque("Jardines del Mirador", 800, "Con correa", 0.0, 0.0),
                Parque("Parque Central", 1200, "Sin datos", 0.0, 0.0)
            ),
            textoUbicacion = "Cerca de Madrid",
            mensajeVacio = "",
            hayError = false,
            onReintentar = { },
            radioKm = 2,
            onCambiarRadio = { },
            soloPerros = false,
            onCambiarSolo = { },
            onAbrir = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaSinPermisoPreview() {
    HuellasTheme {
        PantallaSinPermiso(onPedir = { })
    }
}