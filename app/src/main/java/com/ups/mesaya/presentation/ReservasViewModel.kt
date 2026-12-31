package com.ups.mesaya.presentation

import androidx.lifecycle.ViewModel
import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.domain.repository.ReservasRepository
import com.ups.mesaya.domain.usecase.CancelarReserva
import com.ups.mesaya.domain.usecase.ResultadoCancelacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * ViewModel de la pantalla de reservas siguiendo el patrón MVVM y flujo unidireccional (UDF).
 *
 * Recibe [ReservasRepository] por constructor (inyección de dependencias) y expone
 * un [StateFlow] inmutable que sobrevive cambios de configuración como la rotación de pantalla.
 */
class ReservasViewModel(
    private val repository: ReservasRepository,
    private val ahoraProvider: () -> Long = { System.currentTimeMillis() },
    private val cancelarReservaUseCase: CancelarReserva = CancelarReserva(repository, ahoraProvider)
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ReservasUiState(reservas = repository.listarReservas())
    )
    val uiState: StateFlow<ReservasUiState> = _uiState.asStateFlow()

    fun cargarReservas() {
        _uiState.update { actual ->
            actual.copy(reservas = repository.listarReservas())
        }
    }

    fun crearReserva(cliente: String, numeroPersonas: Int, horasAnticipacion: Int): Boolean {
        val nombreLimpio = cliente.trim()
        if (nombreLimpio.isEmpty()) {
            _uiState.update {
                it.copy(
                    mensajeEstado = "Ingrese el nombre del cliente para registrar la reserva.",
                    esError = true
                )
            }
            return false
        }
        if (numeroPersonas !in 1..12) {
            _uiState.update {
                it.copy(
                    mensajeEstado = "El número de personas debe estar entre 1 y 12.",
                    esError = true
                )
            }
            return false
        }
        if (horasAnticipacion < 1) {
            _uiState.update {
                it.copy(
                    mensajeEstado = "La anticipación debe ser de al menos 1 hora.",
                    esError = true
                )
            }
            return false
        }

        val fechaHoraEpochMillis = ahoraProvider() + horasAnticipacion * UNA_HORA_EN_MILLIS
        val nuevaReserva = Reserva(
            id = "RES-${UUID.randomUUID().toString().take(6).uppercase()}",
            cliente = nombreLimpio,
            numeroPersonas = numeroPersonas,
            fechaHoraEpochMillis = fechaHoraEpochMillis,
            estado = EstadoReserva.ACTIVA
        )

        repository.crearReserva(nuevaReserva)
        _uiState.update {
            it.copy(
                reservas = repository.listarReservas(),
                mensajeEstado = "Reserva creada para $nombreLimpio ($numeroPersonas personas).",
                esError = false
            )
        }
        return true
    }

    fun cancelarReserva(reservaId: String) {
        when (val resultado = cancelarReservaUseCase(reservaId)) {
            is ResultadoCancelacion.Exito -> {
                _uiState.update {
                    it.copy(
                        reservas = repository.listarReservas(),
                        mensajeEstado = "Reserva ${resultado.reservaId} cancelada correctamente.",
                        esError = false
                    )
                }
            }
            is ResultadoCancelacion.Error -> {
                _uiState.update {
                    it.copy(
                        mensajeEstado = resultado.motivo,
                        esError = true
                    )
                }
            }
        }
    }

    companion object {
        private const val UNA_HORA_EN_MILLIS = 60L * 60L * 1000L
    }
}
