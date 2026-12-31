package com.ups.mesaya.fake

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Repositorio falso en memoria para pruebas unitarias determinísticas sin dependencias de Android.
 */
class FakeReservasRepository(
    reservasIniciales: List<Reserva> = emptyList()
) : ReservasRepository {

    private val almacenamiento = reservasIniciales.toMutableList()

    override fun listarReservas(): List<Reserva> = almacenamiento.toList()

    override fun obtenerPorId(id: String): Reserva? = almacenamiento.find { it.id == id }

    override fun crearReserva(reserva: Reserva): Reserva {
        almacenamiento.add(0, reserva)
        return reserva
    }

    override fun marcarComoCancelada(id: String): Boolean {
        val index = almacenamiento.indexOfFirst { it.id == id }
        if (index == -1) return false
        almacenamiento[index] = almacenamiento[index].copy(estado = EstadoReserva.CANCELADA)
        return true
    }
}
