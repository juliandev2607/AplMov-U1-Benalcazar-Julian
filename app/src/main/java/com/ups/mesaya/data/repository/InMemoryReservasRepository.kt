package com.ups.mesaya.data.repository

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Implementación en memoria de [ReservasRepository] para la primera versión nativa de MesaYa.
 * Encapsula el almacenamiento local en memoria sin exponer detalles de persistencia al dominio.
 */
class InMemoryReservasRepository(
    ahoraProvider: () -> Long = { System.currentTimeMillis() }
) : ReservasRepository {

    private val reservas = mutableListOf<Reserva>()

    init {
        val ahora = ahoraProvider()
        val unaHora = 60L * 60L * 1000L
        reservas.addAll(
            listOf(
                Reserva(
                    id = "RES-101",
                    cliente = "Camila Paredes",
                    numeroPersonas = 4,
                    fechaHoraEpochMillis = ahora + 4 * unaHora,
                    estado = EstadoReserva.ACTIVA
                ),
                Reserva(
                    id = "RES-102",
                    cliente = "Mateo Salazar",
                    numeroPersonas = 2,
                    fechaHoraEpochMillis = ahora + 1 * unaHora,
                    estado = EstadoReserva.ACTIVA
                ),
                Reserva(
                    id = "RES-103",
                    cliente = "Sofía Andrade",
                    numeroPersonas = 6,
                    fechaHoraEpochMillis = ahora + 6 * unaHora,
                    estado = EstadoReserva.ACTIVA
                )
            )
        )
    }

    @Synchronized
    override fun listarReservas(): List<Reserva> = reservas.toList()

    @Synchronized
    override fun obtenerPorId(id: String): Reserva? = reservas.find { it.id == id }

    @Synchronized
    override fun crearReserva(reserva: Reserva): Reserva {
        reservas.add(0, reserva)
        return reserva
    }

    @Synchronized
    override fun marcarComoCancelada(id: String): Boolean {
        val indice = reservas.indexOfFirst { it.id == id }
        if (indice == -1) return false
        reservas[indice] = reservas[indice].copy(estado = EstadoReserva.CANCELADA)
        return true
    }
}
