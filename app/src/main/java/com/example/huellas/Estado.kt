package com.example.huellas

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Estado { AL_DIA, PROXIMO, VENCIDO }

fun proximaFecha(evento: Evento): LocalDate {
    val fecha = LocalDate.ofEpochDay(evento.fecha)
    return if (evento.repeticionDias > 0) {
        fecha.plusDays(evento.repeticionDias.toLong())
    } else {
        fecha
    }
}

fun estadoDe(evento: Evento, hoy: LocalDate = LocalDate.now()): Estado {
    val proxima = proximaFecha(evento)
    val diasRestantes = ChronoUnit.DAYS.between(hoy, proxima)
    return if (diasRestantes < 0) {
        if (evento.repeticionDias > 0) Estado.VENCIDO else Estado.AL_DIA
    } else if (diasRestantes <= 14) {
        Estado.PROXIMO
    } else {
        Estado.AL_DIA
    }
}

fun estadoMascota(eventos: List<Evento>, hoy: LocalDate = LocalDate.now()): Estado? {
    if (eventos.isEmpty()) return null
    val estados = eventos.map { estadoDe(it, hoy) }
    return if (Estado.VENCIDO in estados) {
        Estado.VENCIDO
    } else if (Estado.PROXIMO in estados) {
        Estado.PROXIMO
    } else {
        Estado.AL_DIA
    }
}

