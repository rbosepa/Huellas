package com.example.huellas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellas.ui.theme.Borde
import com.example.huellas.ui.theme.HuellasTheme
import com.example.huellas.ui.theme.TextoSecundario
import com.example.huellas.ui.theme.Verde
import com.example.huellas.ui.theme.VerdeClaro
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import com.example.huellas.ui.theme.*
import java.time.LocalDate
import java.time.Period


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HuellasTheme {
                HuellasNav()
            }
        }
    }
}

@Composable
fun PantallaMascotas(
    onNueva: () -> Unit,
    onAbrir: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val db = (contexto.applicationContext as HuellasApp).db
    val flujoMascotas = remember { db.mascotaDao().observar() }
    val flujoEventos = remember { db.eventoDao().observarTodos() }
    val mascotas by flujoMascotas.collectAsState(initial = emptyList())
    val eventos by flujoEventos.collectAsState(initial = emptyList())

    val estados = eventos
        .groupBy { it.mascotaId }
        .mapValues { entrada -> estadoMascota(entrada.value) }

    ListaMascotas(
        mascotas = mascotas,
        estados = estados,
        onNueva = onNueva,
        onAbrir = onAbrir,
        modifier = modifier
    )
}


fun textoEdad(nacimiento: Long): String {
    if (nacimiento == 0L) return "Edad desconocida"
    val periodo = Period.between(LocalDate.ofEpochDay(nacimiento), LocalDate.now())
    return if (periodo.years == 1) {
        "1 año"
    } else if (periodo.years > 1) {
        "${periodo.years} años"
    } else if (periodo.months == 1) {
        "1 mes"
    } else if (periodo.months > 1) {
        "${periodo.months} meses"
    } else {
        "Menos de 1 mes"
    }
}

@Composable
fun ListaMascotas(
    mascotas: List<Mascota>,
    estados: Map<Long, Estado?>,
    onNueva: () -> Unit,
    onAbrir: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Mis mascotas", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (mascotas.size == 1) "1 mascota" else "${mascotas.size} mascotas",
                    fontSize = 15.sp,
                    color = TextoSecundario
                )
            }
            Button(
                onClick = onNueva,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Text(text = "+", fontSize = 28.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mascotas) { mascota ->
                val estado = estados[mascota.id]

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Borde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAbrir(mascota.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .background(VerdeClaro, CircleShape)
                        ) {
                            Text(
                                text = mascota.nombre.take(1).uppercase(),
                                color = Verde,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = mascota.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${mascota.especie} · ${textoEdad(mascota.nacimiento)}",
                                fontSize = 14.sp,
                                color = TextoSecundario
                            )
                        }
                        if (estado != null) {
                            EtiquetaEstado(estado = estado)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ListaMascotasPreview() {
    HuellasTheme {
        ListaMascotas(
            mascotas = listOf(
                Mascota(1, "Luna", "Perro", LocalDate.now().minusYears(4).toEpochDay()),
                Mascota(2, "Toby", "Perro", LocalDate.now().minusMonths(9).toEpochDay()),
                Mascota(3, "Miso", "Gato", LocalDate.now().minusYears(2).toEpochDay())
            ),
            estados = mapOf(1L to Estado.VENCIDO, 2L to Estado.PROXIMO, 3L to Estado.AL_DIA),
            onNueva = { },
            onAbrir = { }
        )
    }
}


/*@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HuellasTheme {
        Greeting("Android")
    }
}*/

@Composable
fun Greeting(x0: String) {
    TODO("Not yet implemented")
}
/*
@Preview(showBackground = true)
@Composable
fun PantallaMascotasPreview() {
    HuellasTheme {
        PantallaMascotas()
    }
}*/