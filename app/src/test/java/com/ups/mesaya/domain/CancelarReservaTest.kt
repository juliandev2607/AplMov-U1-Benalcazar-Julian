package com.ups.mesaya.domain

import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import com.ups.mesaya.domain.usecase.CancelarReserva
import com.ups.mesaya.domain.usecase.ResultadoCancelacion
import com.ups.mesaya.fake.FakeReservasRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CancelarReservaTest {

    private val ahoraFijo = 1_700_000_000_000L
    private val unaHora = 60L * 60L * 1000L

    @Test
    fun cancelarReserva_cuandoFaltanMasDeDosHoras_retornaExitoYActualizaEstado() {
        val reserva = Reserva(
            id = "RES-001",
            cliente = "Ana Torres",
            numeroPersonas = 4,
            fechaHoraEpochMillis = ahoraFijo + 3 * unaHora
        )
        val fakeRepo = FakeReservasRepository(listOf(reserva))
        val casoDeUso = CancelarReserva(fakeRepo) { ahoraFijo }

        val resultado = casoDeUso("RES-001")

        assertTrue(resultado is ResultadoCancelacion.Exito)
        assertEquals(EstadoReserva.CANCELADA, fakeRepo.obtenerPorId("RES-001")?.estado)
    }

    @Test
    fun cancelarReserva_cuandoFaltanMenosDeDosHoras_retornaErrorYMantieneActiva() {
        val reserva = Reserva(
            id = "RES-002",
            cliente = "Luis Vega",
            numeroPersonas = 2,
            fechaHoraEpochMillis = ahoraFijo + 1 * unaHora
        )
        val fakeRepo = FakeReservasRepository(listOf(reserva))
        val casoDeUso = CancelarReserva(fakeRepo) { ahoraFijo }

        val resultado = casoDeUso("RES-002")

        assertTrue(resultado is ResultadoCancelacion.Error)
        assertEquals(EstadoReserva.ACTIVA, fakeRepo.obtenerPorId("RES-002")?.estado)
    }

    @Test
    fun cancelarReserva_cuandoFaltanExactamenteDosHoras_retornaErrorPorReglaEstricta() {
        val reserva = Reserva(
            id = "RES-003",
            cliente = "Elena Ruiz",
            numeroPersonas = 3,
            fechaHoraEpochMillis = ahoraFijo + 2 * unaHora
        )
        val fakeRepo = FakeReservasRepository(listOf(reserva))
        val casoDeUso = CancelarReserva(fakeRepo) { ahoraFijo }

        val resultado = casoDeUso("RES-003")

        assertTrue(resultado is ResultadoCancelacion.Error)
        assertEquals(EstadoReserva.ACTIVA, fakeRepo.obtenerPorId("RES-003")?.estado)
    }

    @Test
    fun cancelarReserva_cuandoNoExisteId_retornaError() {
        val fakeRepo = FakeReservasRepository()
        val casoDeUso = CancelarReserva(fakeRepo) { ahoraFijo }

        val resultado = casoDeUso("RES-INEXISTENTE")

        assertTrue(resultado is ResultadoCancelacion.Error)
    }
}
