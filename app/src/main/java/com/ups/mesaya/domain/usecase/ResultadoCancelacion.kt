package com.ups.mesaya.domain.usecase

/**
 * Resultado tipado de la ejecución del caso de uso [CancelarReserva].
 */
sealed class ResultadoCancelacion {
    data class Exito(val reservaId: String) : ResultadoCancelacion()
    data class Error(val motivo: String) : ResultadoCancelacion()
}
