package com.ups.mesaya.data.datasource

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva

/**
 * Contrato de almacenamiento local (extensible a Room/SQLite en versiones posteriores).
 */
interface LocalReservasDataSource {
    fun getAll(): List<Reserva>
    fun findById(id: String): Reserva?
    fun insert(reserva: Reserva): Reserva
    fun updateEstado(id: String, nuevoEstado: EstadoReserva): Boolean
}

/**
 * Implementación en memoria del origen de datos local.
 */
class InMemoryLocalReservasDataSource(
    initialData: List<Reserva> = emptyList()
) : LocalReservasDataSource {

    private val items = initialData.toMutableList()

    @Synchronized
    override fun getAll(): List<Reserva> = items.toList()

    @Synchronized
    override fun findById(id: String): Reserva? = items.find { it.id == id }

    @Synchronized
    override fun insert(reserva: Reserva): Reserva {
        items.add(0, reserva)
        return reserva
    }

    @Synchronized
    override fun updateEstado(id: String, nuevoEstado: EstadoReserva): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index == -1) return false
        items[index] = items[index].copy(estado = nuevoEstado)
        return true
    }
}
