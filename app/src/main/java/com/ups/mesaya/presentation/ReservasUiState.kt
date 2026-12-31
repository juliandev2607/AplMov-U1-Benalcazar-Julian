package com.ups.mesaya.presentation

import com.ups.mesaya.domain.model.Reserva

/**
 * Estado inmutable de la pantalla principal de reservas.
 * Fluye unidireccionalmente desde [ReservasViewModel] hacia la vista mediante StateFlow.
 */
data class ReservasUiState(
    val reservas: List<Reserva> = emptyList(),
    val mensajeEstado: String? = null,
    val esError: Boolean = false
)
