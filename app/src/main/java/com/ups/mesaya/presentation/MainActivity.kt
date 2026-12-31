package com.ups.mesaya.presentation

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.ups.mesaya.MesaYaApplication
import com.ups.mesaya.R
import com.ups.mesaya.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * Pantalla mínima de MesaYa.
 *
 * Responsabilidad única: renderizar el estado emitido por [ReservasViewModel.uiState]
 * y reenviar eventos de usuario al ViewModel sin contener lógica de negocio ni acceso a datos.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ReservasAdapter

    private val viewModel: ReservasViewModel by viewModels {
        val app = application as MesaYaApplication
        ReservasViewModelFactory(app.reservasRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(
            TAG,
            "onCreate: actividad iniciada (recreadaPorRotacion=${savedInstanceState != null})"
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarLista()
        configurarFormulario()
        observarEstado()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: actividad visible y lista para interacción del usuario")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: actividad pasando a segundo plano o iniciando cambio de configuración")
    }

    private fun configurarLista() {
        adapter = ReservasAdapter { reservaId ->
            viewModel.cancelarReserva(reservaId)
        }
        binding.rvReservas.layoutManager = LinearLayoutManager(this)
        binding.rvReservas.adapter = adapter
    }

    private fun configurarFormulario() {
        binding.btnCrearReserva.setOnClickListener {
            val cliente = binding.etCliente.text?.toString().orEmpty()
            val personas = binding.etPersonas.text?.toString()?.toIntOrNull() ?: 0
            val horas = binding.etHorasAnticipacion.text?.toString()?.toIntOrNull() ?: 0

            viewModel.crearReserva(
                cliente = cliente,
                numeroPersonas = personas,
                horasAnticipacion = horas
            )

            if (cliente.isNotBlank() && personas in 1..12 && horas >= 1) {
                binding.etCliente.text?.clear()
            }
        }
    }

    private fun observarEstado() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.reservas)
                    renderizarMensaje(state)
                }
            }
        }
    }

    private fun renderizarMensaje(state: ReservasUiState) {
        val mensaje = state.mensajeEstado
        if (mensaje.isNullOrBlank()) {
            binding.tvMensajeEstado.visibility = View.GONE
            return
        }

        binding.tvMensajeEstado.visibility = View.VISIBLE
        binding.tvMensajeEstado.text = mensaje

        val bgColorRes = if (state.esError) {
            R.color.mesaya_banner_error_bg
        } else {
            R.color.mesaya_banner_ok_bg
        }
        val textColorRes = if (state.esError) {
            R.color.mesaya_status_cancelled
        } else {
            R.color.mesaya_status_active
        }
        binding.tvMensajeEstado.setBackgroundColor(ContextCompat.getColor(this, bgColorRes))
        binding.tvMensajeEstado.setTextColor(ContextCompat.getColor(this, textColorRes))
    }

    companion object {
        private const val TAG = "MesaYaLifecycle"
    }
}
