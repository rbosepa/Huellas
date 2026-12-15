package com.example.huellas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellas.ui.theme.*

@Composable
fun EtiquetaEstado(estado: Estado) {
    val texto = when (estado) {
        Estado.VENCIDO -> "Vencido"
        Estado.PROXIMO -> "Próximo"
        Estado.AL_DIA -> "Al día"
    }
    val fondo = when (estado) {
        Estado.VENCIDO -> VencidoFondo
        Estado.PROXIMO -> ProximoFondo
        Estado.AL_DIA -> AlDiaFondo
    }
    val colorTexto = when (estado) {
        Estado.VENCIDO -> VencidoTexto
        Estado.PROXIMO -> ProximoTexto
        Estado.AL_DIA -> AlDiaTexto
    }

    Text(
        text = texto,
        color = colorTexto,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(fondo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

