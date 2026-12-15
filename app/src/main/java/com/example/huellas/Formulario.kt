package com.example.huellas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellas.ui.theme.*
import java.time.LocalDate

@Composable
fun FormularioMascota(
    onGuardar: (String, String, Long) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("Perro") }
    var anio by rememberSaveable { mutableStateOf("") }
    var mes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Nueva mascota", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            placeholder = { Text(text = "Nombre") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Especie", fontSize = 15.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Perro", "Gato", "Otro").forEach { opcion ->
                val elegida = opcion == especie
                Button(
                    onClick = { especie = opcion },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (elegida) Verde else VerdeClaro,
                        contentColor = if (elegida) Color.White else Verde
                    )
                ) {
                    Text(text = opcion)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Nacimiento", fontSize = 15.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = anio,
                onValueChange = { anio = it },
                placeholder = { Text(text = "Año") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = mes,
                onValueChange = { mes = it },
                placeholder = { Text(text = "Mes (1-12)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        if (error != "") {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = error, fontSize = 14.sp, color = VencidoTexto)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val a = anio.toIntOrNull()
                val m = mes.toIntOrNull()
                if (nombre.isBlank()) {
                    error = "Escribe un nombre"
                } else if (a == null || m == null || m < 1 || m > 12 || a < 1990) {
                    error = "Revisa el año y el mes"
                } else {
                    val fecha = LocalDate.of(a, m, 1)
                    if (fecha.isAfter(LocalDate.now())) {
                        error = "La fecha no puede ser futura"
                    } else {
                        onGuardar(nombre.trim(), especie, fecha.toEpochDay())
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(text = "Guardar")
        }
        TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Cancelar")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun FormularioMascotaPreview() {
    HuellasTheme {
        FormularioMascota(onGuardar = { _, _, _ -> }, onCancelar = { })
    }
}