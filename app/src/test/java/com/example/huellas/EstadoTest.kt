package com.example.huellas

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EstadoTest {

    private val hoy = LocalDate.of(2026, 6, 1)

    private fun evento(fecha: LocalDate, repeticionDias: Int): Evento {
        return Evento(
            mascotaId = 1,
            tipo = "Vacuna",
            fecha = fecha.toEpochDay(),
            repeticionDias = repeticionDias
        )
    }

    @Test
    fun repetido_y_pasado_es_vencido() {
        val e = evento(LocalDate.of(2025, 1, 1), 365)
        assertEquals(Estado.VENCIDO, estadoDe(e, hoy))
    }

    @Test
    fun faltan_10_dias_es_proximo() {
        val e = evento(LocalDate.of(2025, 6, 11), 365)
        assertEquals(Estado.PROXIMO, estadoDe(e, hoy))
    }

    @Test
    fun faltan_100_dias_es_al_dia() {
        val e = evento(LocalDate.of(2025, 9, 9), 365)
        assertEquals(Estado.AL_DIA, estadoDe(e, hoy))
    }

    @Test
    fun sin_repeticion_y_pasado_es_al_dia() {
        val e = evento(LocalDate.of(2026, 5, 1), 0)
        assertEquals(Estado.AL_DIA, estadoDe(e, hoy))
    }

    @Test
    fun mascota_con_un_evento_vencido_es_vencida() {
        val alDia = evento(LocalDate.of(2025, 9, 9), 365)
        val vencido = evento(LocalDate.of(2025, 1, 1), 365)
        assertEquals(Estado.VENCIDO, estadoMascota(listOf(alDia, vencido), hoy))
    }

    @Test
    fun mascota_sin_eventos_no_tiene_estado() {
        assertEquals(null, estadoMascota(emptyList(), hoy))
    }
}