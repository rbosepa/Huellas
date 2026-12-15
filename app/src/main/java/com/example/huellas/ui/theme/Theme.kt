package com.example.huellas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaDeColores = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    background = Fondo,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    outline = Borde
)

@Composable
fun HuellasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaDeColores,
        typography = Typography,
        content = content
    )
}