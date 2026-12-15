package com.example.huellas

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class AgendaTest {

    private val hoy = LocalDate.now()

    private val mascotas = listOf(
        Mascota(1, "Luna", "Perro", 0L),
        Mascota(2, "Toby", "Gato", 0L)
    )

    private val eventos = listOf(
        // Vencido: repite cada 365 días y venció hace 35 días.
        Evento(1, 1, "Vacuna", hoy.minusDays(400).toEpochDay(), 365),
        // Próximo: le faltan 5 días.
        Evento(2, 1, "Parásitos", hoy.minusDays(360).toEpochDay(), 365),
        // Al día: le falta un año.
        Evento(3, 2, "Vacuna", hoy.toEpochDay(), 365),
        // Vencido: venció hace 10 días.
        Evento(4, 2, "Parásitos", hoy.minusDays(100).toEpochDay(), 90)
    )

    private fun ids(lista: List<ItemAgenda>): Set<Long> =
        lista.map { it.evento.id }.toSet()

    @Test
    fun sinFiltros_devuelveTodosLosEventos() {
        val todos = itemsAgenda(mascotas, eventos)
        val resultado = filtrarAgenda(todos, FiltroEstado.TODOS, null)
        assertEquals(setOf(1L, 2L, 3L, 4L), ids(resultado))
    }

    @Test
    fun filtroVencidos_devuelveSoloLosVencidos() {
        val todos = itemsAgenda(mascotas, eventos)
        val resultado = filtrarAgenda(todos, FiltroEstado.VENCIDOS, null)
        assertEquals(setOf(1L, 4L), ids(resultado))
    }

    @Test
    fun filtroMascota_devuelveSoloEsaMascota() {
        val todos = itemsAgenda(mascotas, eventos)
        val resultado = filtrarAgenda(todos, FiltroEstado.TODOS, 2L)
        assertEquals(setOf(3L, 4L), ids(resultado))
    }

    @Test
    fun filtroMascotaYEstado_secombinan() {
        val todos = itemsAgenda(mascotas, eventos)
        val resultado = filtrarAgenda(todos, FiltroEstado.VENCIDOS, 2L)
        assertEquals(setOf(4L), ids(resultado))
    }
}

