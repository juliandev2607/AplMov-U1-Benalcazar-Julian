package com.ups.mesaya.domain.model

/**
 * Entidad de dominio que representa una reserva de mesa en MesaYa.
 * No depende de ninguna clase del framework de Android.
 */
data class Reserva(
    val id: String,
    val cliente: String,
    val numeroPersonas: Int,
    val fechaHoraEpochMillis: Long,
    val estado: EstadoReserva = EstadoReserva.ACTIVA
)
