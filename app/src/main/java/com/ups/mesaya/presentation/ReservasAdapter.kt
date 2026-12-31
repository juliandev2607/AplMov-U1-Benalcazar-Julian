package com.ups.mesaya.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ups.mesaya.R
import com.ups.mesaya.databinding.ItemReservaBinding
import com.ups.mesaya.domain.model.EstadoReserva
import com.ups.mesaya.domain.model.Reserva
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adaptador de RecyclerView que renderiza la lista de reservas emitida por StateFlow.
 */
class ReservasAdapter(
    private val onCancelarClick: (String) -> Unit
) : ListAdapter<Reserva, ReservasAdapter.ReservaViewHolder>(ReservaDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservaViewHolder {
        val binding = ItemReservaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReservaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReservaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReservaViewHolder(
        private val binding: ItemReservaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        fun bind(reserva: Reserva) {
            binding.tvCliente.text = "${reserva.cliente} (${reserva.id})"
            val fechaFormateada = formatoFecha.format(Date(reserva.fechaHoraEpochMillis))
            binding.tvDetalle.text = "${reserva.numeroPersonas} personas · $fechaFormateada"

            val esActiva = reserva.estado == EstadoReserva.ACTIVA
            binding.tvEstado.text = if (esActiva) "ACTIVA" else "CANCELADA"
            val colorEstado = if (esActiva) {
                R.color.mesaya_status_active
            } else {
                R.color.mesaya_status_cancelled
            }
            binding.tvEstado.setTextColor(ContextCompat.getColor(binding.root.context, colorEstado))

            binding.btnCancelar.isEnabled = esActiva
            binding.btnCancelar.alpha = if (esActiva) 1.0f else 0.45f
            binding.btnCancelar.setOnClickListener {
                onCancelarClick(reserva.id)
            }
        }
    }

    private object ReservaDiffCallback : DiffUtil.ItemCallback<Reserva>() {
        override fun areItemsTheSame(oldItem: Reserva, newItem: Reserva): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Reserva, newItem: Reserva): Boolean =
            oldItem == newItem
    }
}
