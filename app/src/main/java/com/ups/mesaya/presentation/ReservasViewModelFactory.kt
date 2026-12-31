package com.ups.mesaya.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ups.mesaya.domain.repository.ReservasRepository

/**
 * Fábrica de [ReservasViewModel] que inyecta [ReservasRepository] por constructor,
 * evitando instanciar implementaciones concretas dentro del ViewModel.
 */
class ReservasViewModelFactory(
    private val repository: ReservasRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReservasViewModel::class.java)) {
            return ReservasViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
