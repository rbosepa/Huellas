package com.example.huellas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
fun FormularioEvento(
    onGuardar: (String, Long, Int, String) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tipo by rememberSaveable { mutableStateOf("Vacuna") }
    var dia by rememberSaveable { mutableStateOf("") }
    var mes by rememberSaveable { mutableStateOf("") }
    var anio by rememberSaveable { mutableStateOf("") }
    var repeticion by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Nuevo evento", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Tipo", fontSize = 15.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Vacuna", "Parásitos", "Otro").forEach { opcion ->
                val elegida = opcion == tipo
                Button(
                    onClick = { tipo = opcion },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (elegida) Verde else VerdeClaro,
                        contentColor = if (elegida) Color.White else Verde
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = opcion)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Fecha", fontSize = 15.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dia,
                onValueChange = { dia = it },
                placeholder = { Text(text = "Día") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = mes,
                onValueChange = { mes = it },
                placeholder = { Text(text = "Mes") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = anio,
                onValueChange = { anio = it },
                placeholder = { Text(text = "Año") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1.3f)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Se repite cada (días)", fontSize = 15.sp, color = TextoSecundario)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = repeticion,
            onValueChange = { repeticion = it },
            placeholder = { Text(text = "Por ejemplo 365. Pon 0 si no se repite") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            placeholder = { Text(text = "Notas (opcional)") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (error != "") {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = error, fontSize = 14.sp, color = VencidoTexto)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val d = dia.toIntOrNull()
                val m = mes.toIntOrNull()
                val a = anio.toIntOrNull()
                val r = repeticion.toIntOrNull()
                if (d == null || m == null || a == null || d < 1 || d > 31 || m < 1 || m > 12 || a < 2000) {
                    error = "Revisa la fecha"
                } else if (r == null || r < 0) {
                    error = "Escribe cada cuántos días se repite (0 si no se repite)"
                } else {
                    val fecha = try {
                        LocalDate.of(a, m, d)
                    } catch (e: Exception) {
                        null
                    }
                    if (fecha == null) {
                        error = "Esa fecha no existe"
                    } else {
                        onGuardar(tipo, fecha.toEpochDay(), r, notas.trim())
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
fun FormularioEventoPreview() {
    HuellasTheme {
        FormularioEvento(onGuardar = { _, _, _, _ -> }, onCancelar = { })
    }
}