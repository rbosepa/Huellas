package com.example.huellas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellas.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FichaMascota(
    mascota: Mascota,
    eventos: List<Evento>,
    onVolver: () -> Unit,
    onNuevoEvento: () -> Unit,
    onBorrarEvento: (Evento) -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarConfirmacion by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onVolver) {
            Text(text = "Volver", color = Verde)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .background(Verde, CircleShape)
            ) {
                Text(
                    text = mascota.nombre.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = mascota.nombre, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${mascota.especie} · ${textoEdad(mascota.nacimiento)}",
                    fontSize = 15.sp,
                    color = TextoSecundario
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Eventos",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onNuevoEvento) {
                Text(text = "+ Añadir", color = Verde)
            }
        }
        if (eventos.isEmpty()) {
            Text(text = "Todavía no hay eventos.", fontSize = 14.sp, color = TextoSecundario)
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(eventos) { evento ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = evento.tipo, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            EtiquetaEstado(estado = estadoDe(evento))
                        }
                        Text(
                            text = "Fecha: ${fechaTexto(evento.fecha)}",
                            fontSize = 14.sp,
                            color = TextoSecundario
                        )
                        if (evento.repeticionDias > 0) {
                            Text(
                                text = "Próxima: ${fechaTexto(evento.fecha + evento.repeticionDias)}",
                                fontSize = 14.sp,
                                color = TextoSecundario
                            )
                        }
                        if (evento.notas.isNotBlank()) {
                            Text(
                                text = "Notas: ${evento.notas}",
                                fontSize = 14.sp,
                                color = TextoSecundario
                            )
                        }
                    }
                    TextButton(onClick = { onBorrarEvento(evento) }) {
                        Text(text = "Borrar", color = VencidoTexto)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Borde)
                )
            }
        }

        Button(
            onClick = { mostrarConfirmacion = true },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VencidoFondo,
                contentColor = VencidoTexto
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(text = "Eliminar mascota")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            title = { Text(text = "Eliminar mascota") },
            text = { Text(text = "Se borrará ${mascota.nombre} y todos sus eventos.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmacion = false
                    onEliminar()
                }) {
                    Text(text = "Eliminar", color = VencidoTexto)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacion = false }) {
                    Text(text = "Cancelar")
                }
            }
        )
    }
}

fun fechaTexto(dias: Long): String {
    return LocalDate.ofEpochDay(dias).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
}

@Preview(showBackground = true)
@Composable
fun FichaMascotaPreview() {
    HuellasTheme {
        FichaMascota(
            mascota = Mascota(1, "Luna", "Perro", LocalDate.now().minusYears(4).toEpochDay()),
            eventos = listOf(
                Evento(1, 1, "Vacuna", LocalDate.now().minusDays(100).toEpochDay(), 365)
            ),
            onVolver = { },
            onNuevoEvento = { },
            onBorrarEvento = { },
            onEliminar = { }
        )
    }
}