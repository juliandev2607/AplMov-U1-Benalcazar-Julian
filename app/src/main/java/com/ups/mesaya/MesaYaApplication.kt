package com.ups.mesaya

import android.app.Application
import com.ups.mesaya.data.repository.InMemoryReservasRepository
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Contenedor de dependencias manual a nivel de aplicación.
 * Mantiene la instancia única de [ReservasRepository] para sobrevivir
 * cambios de configuración y facilitar la inyección por constructor en el ViewModel.
 */
class MesaYaApplication : Application() {
    val reservasRepository: ReservasRepository by lazy {
        InMemoryReservasRepository()
    }
}
