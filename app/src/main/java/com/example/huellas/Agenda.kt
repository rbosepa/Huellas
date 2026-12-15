package com.example.huellas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellas.ui.theme.*
import java.time.LocalDate

data class ItemAgenda(
    val nombreMascota: String,
    val mascotaId: Long,
    val evento: Evento
)

// Las opciones del filtro de estado.
enum class FiltroEstado(val texto: String) {
    TODOS("Todos"),
    VENCIDOS("Vencidos"),
    PROXIMOS("Próximos"),
    AL_DIA("Al día")
}

fun itemsAgenda(
    mascotas: List<Mascota>,
    eventos: List<Evento>,
    hoy: LocalDate = LocalDate.now()
): List<ItemAgenda> {
    return eventos
        .filter { it.repeticionDias > 0 || !proximaFecha(it).isBefore(hoy) }
        .sortedBy { proximaFecha(it).toEpochDay() }
        .mapNotNull { evento ->
            val mascota = mascotas.find { it.id == evento.mascotaId }
            if (mascota != null) {
                ItemAgenda(mascota.nombre, mascota.id, evento)
            } else {
                null
            }
        }
}

// Dice si un evento cumple el filtro de estado elegido.
// Si Android Studio marca en rojo alguno de estos tres nombres,
// solo hay que cambiarlo aquí por el nombre real de tu Estado.kt.
fun coincideConFiltro(evento: Evento, filtro: FiltroEstado): Boolean {
    return when (filtro) {
        FiltroEstado.TODOS -> true
        FiltroEstado.VENCIDOS -> estadoDe(evento) == Estado.VENCIDO
        FiltroEstado.PROXIMOS -> estadoDe(evento) == Estado.PROXIMO
        FiltroEstado.AL_DIA -> estadoDe(evento) == Estado.AL_DIA
    }
}

// Aplica los dos filtros a la vez: mascota (null = todas) y estado.
fun filtrarAgenda(
    items: List<ItemAgenda>,
    filtro: FiltroEstado,
    mascotaId: Long?
): List<ItemAgenda> {
    return items.filter { item ->
        (mascotaId == null || item.mascotaId == mascotaId) &&
                coincideConFiltro(item.evento, filtro)
    }
}

@Composable
fun PantallaAgenda(onAbrir: (Long) -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val db = (contexto.applicationContext as HuellasApp).db
    val flujoMascotas = remember { db.mascotaDao().observar() }
    val flujoEventos = remember { db.eventoDao().observarTodos() }
    val mascotas by flujoMascotas.collectAsState(initial = emptyList())
    val eventos by flujoEventos.collectAsState(initial = emptyList())

    // rememberSaveable: el filtro elegido sobrevive al girar la pantalla.
    var filtro by rememberSaveable { mutableStateOf(FiltroEstado.TODOS) }
    var mascotaElegida by rememberSaveable { mutableStateOf<Long?>(null) }

    // Si la mascota elegida se borra, volvemos a "Todas".
    val mascotaActiva = mascotaElegida?.takeIf { id -> mascotas.any { it.id == id } }

    val todos = itemsAgenda(mascotas, eventos)
    val filtrados = filtrarAgenda(todos, filtro, mascotaActiva)

    ListaAgenda(
        pendientes = filtrados,
        mascotas = mascotas,
        filtro = filtro,
        onCambiarFiltro = { filtro = it },
        mascotaElegida = mascotaActiva,
        onCambiarMascota = { mascotaElegida = it },
        hayEventos = todos.isNotEmpty(),
        onAbrir = onAbrir,
        modifier = modifier
    )
}

@Composable
fun ChipFiltro(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(forma)
            .background(if (seleccionado) Verde else Color.White)
            .border(1.dp, if (seleccionado) Verde else Borde, forma)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = texto,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (seleccionado) Color.White else TextoPrincipal
        )
    }
}

@Composable
fun ListaAgenda(
    pendientes: List<ItemAgenda>,
    mascotas: List<Mascota>,
    filtro: FiltroEstado,
    onCambiarFiltro: (FiltroEstado) -> Unit,
    mascotaElegida: Long?,
    onCambiarMascota: (Long?) -> Unit,
    hayEventos: Boolean,
    onAbrir: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Agenda", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            text = if (pendientes.size == 1) "1 evento" else "${pendientes.size} eventos",
            fontSize = 15.sp,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Fila 1: filtro por estado.
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            FiltroEstado.values().forEach { opcion ->
                ChipFiltro(
                    texto = opcion.texto,
                    seleccionado = filtro == opcion,
                    onClick = { onCambiarFiltro(opcion) }
                )
            }
        }

        // Fila 2: filtro por mascota (solo si hay más de una).
        if (mascotas.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                ChipFiltro(
                    texto = "Todas",
                    seleccionado = mascotaElegida == null,
                    onClick = { onCambiarMascota(null) }
                )
                mascotas.forEach { mascota ->
                    ChipFiltro(
                        texto = mascota.nombre,
                        seleccionado = mascotaElegida == mascota.id,
                        onClick = { onCambiarMascota(mascota.id) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (pendientes.isEmpty()) {
            Text(
                text = if (hayEventos) {
                    "No hay eventos con este filtro."
                } else {
                    "No hay eventos pendientes. Añade vacunas y desparasitaciones desde la ficha de una mascota."
                },
                fontSize = 14.sp,
                color = TextoSecundario
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(pendientes) { item ->
                val evento = item.evento

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Borde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAbrir(item.mascotaId) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = evento.tipo, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(text = item.nombreMascota, fontSize = 14.sp, color = TextoSecundario)
                            Text(
                                text = "Próxima: ${fechaTexto(proximaFecha(evento).toEpochDay())}",
                                fontSize = 14.sp,
                                color = TextoSecundario
                            )
                            if (evento.notas.isNotBlank()) {
                                Text(
                                    text = evento.notas,
                                    fontSize = 14.sp,
                                    color = TextoSecundario,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        EtiquetaEstado(estado = estadoDe(evento))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListaAgendaPreview() {
    val lista = listOf(
        ItemAgenda(
            "Luna", 1,
            Evento(1, 1, "Vacuna", LocalDate.now().minusDays(400).toEpochDay(), 365)
        ),
        ItemAgenda(
            "Toby", 2,
            Evento(2, 2, "Parásitos", LocalDate.now().minusDays(80).toEpochDay(), 90)
        ),
        ItemAgenda(
            "Miso", 3,
            Evento(3, 3, "Vacuna", LocalDate.now().minusDays(30).toEpochDay(), 365)
        )
    )
    HuellasTheme {
        ListaAgenda(
            pendientes = lista,
            mascotas = listOf(
                Mascota(1, "Luna", "Perro", LocalDate.of(2020, 1, 1).toEpochDay()),
                Mascota(2, "Toby", "Perro", LocalDate.of(2021, 5, 1).toEpochDay())
            ),
            filtro = FiltroEstado.TODOS,
            onCambiarFiltro = { },
            mascotaElegida = null,
            onCambiarMascota = { },
            hayEventos = true,
            onAbrir = { }
        )
    }
}