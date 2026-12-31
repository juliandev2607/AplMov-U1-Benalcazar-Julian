package com.ups.mesaya.domain.repository

import com.ups.mesaya.domain.model.Reserva

/**
 * Contrato de acceso a datos para la gestión de reservas.
 * Pertenece a la capa de dominio para cumplir la regla de la dependencia
 * (inversión de dependencias): la capa de datos implementa esta interfaz.
 */
interface ReservasRepository {
    fun listarReservas(): List<Reserva>
    fun obtenerPorId(id: String): Reserva?
    fun crearReserva(reserva: Reserva): Reserva
    fun marcarComoCancelada(id: String): Boolean
}
