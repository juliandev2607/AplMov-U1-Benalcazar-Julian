package com.ups.mesaya.presentation

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.fake.FakeReservasRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReservasViewModelTest {

    private val ahoraFijo = 1_700_000_000_000L
    private val unaHora = 60L * 60L * 1000L

    @Test
    fun estadoInicial_listaReservasDelRepositorioFalso() {
        val inicial = listOf(
            Reserva("RES-1", "Carlos Mora", 2, ahoraFijo + 4 * unaHora),
            Reserva("RES-2", "Paula León", 5, ahoraFijo + 1 * unaHora)
        )
        val viewModel = ReservasViewModel(
            repository = FakeReservasRepository(inicial),
            ahoraProvider = { ahoraFijo }
        )

        val state = viewModel.uiState.value

        assertEquals(2, state.reservas.size)
        assertEquals("Carlos Mora", state.reservas[0].cliente)
    }

    @Test
    fun crearReserva_validaYAgregaNuevaReservaAlStateFlow() {
        val viewModel = ReservasViewModel(
            repository = FakeReservasRepository(),
            ahoraProvider = { ahoraFijo }
        )

        val creada = viewModel.crearReserva(
            cliente = "Diego Paredes",
            numeroPersonas = 4,
            horasAnticipacion = 5
        )
        val state = viewModel.uiState.value

        assertTrue(creada)
        assertFalse(state.esError)
        assertEquals(1, state.reservas.size)
        assertEquals("Diego Paredes", state.reservas.first().cliente)
        assertEquals(EstadoReserva.ACTIVA, state.reservas.first().estado)
    }

    @Test
    fun cancelarReserva_respetaReglaDeDosHorasYActualizaUiState() {
        val inicial = listOf(
            Reserva("RES-OK", "Valeria Castro", 3, ahoraFijo + 4 * unaHora),
            Reserva("RES-TARDE", "Jorge Silva", 2, ahoraFijo + 1 * unaHora)
        )
        val viewModel = ReservasViewModel(
            repository = FakeReservasRepository(inicial),
            ahoraProvider = { ahoraFijo }
        )

        viewModel.cancelarReserva("RES-OK")
        assertFalse(viewModel.uiState.value.esError)
        assertEquals(
            EstadoReserva.CANCELADA,
            viewModel.uiState.value.reservas.first { it.id == "RES-OK" }.estado
        )

        viewModel.cancelarReserva("RES-TARDE")
        assertTrue(viewModel.uiState.value.esError)
        assertEquals(
            EstadoReserva.ACTIVA,
            viewModel.uiState.value.reservas.first { it.id == "RES-TARDE" }.estado
        )
    }

    @Test
    fun viewModel_conservaListaDeReservasEntreObservacionesTrasRotacion() {
        val viewModel = ReservasViewModel(
            repository = FakeReservasRepository(),
            ahoraProvider = { ahoraFijo }
        )

        viewModel.crearReserva("Lucía Méndez", 3, 4)

        // Simula una nueva vista reconectándose al mismo ViewModel sobreviviente tras rotar pantalla
        val estadoTrasRotacion = viewModel.uiState.value
        assertEquals(1, estadoTrasRotacion.reservas.size)
        assertEquals("Lucía Méndez", estadoTrasRotacion.reservas.first().cliente)
    }
}
