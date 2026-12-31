package com.ups.mesaya.domain.usecase

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Caso de uso de dominio encargado de cancelar una reserva aplicando la regla de negocio:
 * "solo se cancela si faltan más de dos horas" antes de la hora reservada.
 *
 * No importa clases de Android y recibe el repositorio y el proveedor de tiempo por constructor
 * para garantizar independencia del framework y facilidad de pruebas unitarias.
 */
class CancelarReserva(
    private val repository: ReservasRepository,
    private val ahoraProvider: () -> Long = { System.currentTimeMillis() }
) {
    operator fun invoke(reservaId: String): ResultadoCancelacion {
        val reserva = repository.obtenerPorId(reservaId)
            ?: return ResultadoCancelacion.Error("No se encontró la reserva solicitada.")

        if (reserva.estado == EstadoReserva.CANCELADA) {
            return ResultadoCancelacion.Error("La reserva ya se encuentra cancelada.")
        }

        val tiempoRestanteMillis = reserva.fechaHoraEpochMillis - ahoraProvider()
        if (tiempoRestanteMillis <= DOS_HORAS_EN_MILLIS) {
            return ResultadoCancelacion.Error(
                "Solo se puede cancelar una reserva si faltan más de dos horas."
            )
        }

        val cancelada = repository.marcarComoCancelada(reservaId)
        return if (cancelada) {
            ResultadoCancelacion.Exito(reservaId)
        } else {
            ResultadoCancelacion.Error("No fue posible actualizar el estado de la reserva.")
        }
    }

    companion object {
        const val DOS_HORAS_EN_MILLIS: Long = 2L * 60L * 60L * 1000L
    }
}
