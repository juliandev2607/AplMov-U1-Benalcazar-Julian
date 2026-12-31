package com.ups.mesaya.data.repository

import com.ups.mesaya.data.datasource.InMemoryLocalReservasDataSource
import com.ups.mesaya.data.datasource.LocalReservasDataSource
import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Implementación de [ReservasRepository] respaldada por un [LocalReservasDataSource].
 * Permite sustituir la persistencia en memoria por Room o sincronización remota (Retrofit)
 * sin modificar el dominio ni la presentación.
 */
class InMemoryReservasRepository(
    ahoraProvider: () -> Long = { System.currentTimeMillis() },
    private val localDataSource: LocalReservasDataSource = InMemoryLocalReservasDataSource(
        crearDatosIniciales(ahoraProvider())
    )
) : ReservasRepository {

    override fun listarReservas(): List<Reserva> = localDataSource.getAll()

    override fun obtenerPorId(id: String): Reserva? = localDataSource.findById(id)

    override fun crearReserva(reserva: Reserva): Reserva = localDataSource.insert(reserva)

    override fun marcarComoCancelada(id: String): Boolean =
        localDataSource.updateEstado(id, EstadoReserva.CANCELADA)

    companion object {
        private const val UNA_HORA_EN_MILLIS = 60L * 60L * 1000L

        fun crearDatosIniciales(ahora: Long): List<Reserva> = listOf(
            Reserva(
                id = "RES-101",
                cliente = "Camila Paredes",
                numeroPersonas = 4,
                fechaHoraEpochMillis = ahora + 4 * UNA_HORA_EN_MILLIS,
                estado = EstadoReserva.ACTIVA
            ),
            Reserva(
                id = "RES-102",
                cliente = "Mateo Salazar",
                numeroPersonas = 2,
                fechaHoraEpochMillis = ahora + 1 * UNA_HORA_EN_MILLIS,
                estado = EstadoReserva.ACTIVA
            ),
            Reserva(
                id = "RES-103",
                cliente = "Sofía Andrade",
                numeroPersonas = 6,
                fechaHoraEpochMillis = ahora + 6 * UNA_HORA_EN_MILLIS,
                estado = EstadoReserva.ACTIVA
            )
        )
    }
}
