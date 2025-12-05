package com.viarapida.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.viarapida.app.R
import com.viarapida.app.models.Ticket

class TicketsAdapter(
    private var tickets: List<Ticket>,
    private val onTicketClick: (Ticket) -> Unit,
    private val isAdminMode: Boolean = false,
    private val onChangeStatus: ((Ticket) -> Unit)? = null
) : RecyclerView.Adapter<TicketsAdapter.TicketViewHolder>() {

    inner class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardTicket)
        private val tvTicketCode: TextView = itemView.findViewById(R.id.tvTicketCode)
        private val tvRoute: TextView = itemView.findViewById(R.id.tvRoute)
        private val tvPassengerName: TextView = itemView.findViewById(R.id.tvPassengerName)
        private val tvSeatNumber: TextView = itemView.findViewById(R.id.tvSeatNumber)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvPurchaseDate: TextView = itemView.findViewById(R.id.tvPurchaseDate)
        private val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
        private val btnChangeStatus: Button = itemView.findViewById(R.id.btnChangeStatus)

        fun bind(ticket: Ticket) {
            tvTicketCode.text = "Ticket: ${ticket.id.take(8)}"
            tvRoute.text = ticket.getRouteInfo()
            tvPassengerName.text = ticket.passengerName
            tvSeatNumber.text = "Asiento: ${ticket.seatNumber}"
            tvPrice.text = ticket.getFormattedPrice()
            tvStatus.text = ticket.status
            tvPurchaseDate.text = ticket.getFormattedPurchaseDate()

            // Color del estado
            if (ticket.isActive()) {
                tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                tvStatus.setTextColor(Color.parseColor("#F44336"))
            }

            // Modo administrador: mostrar botón de cambiar estado
            if (isAdminMode) {
                btnChangeStatus.visibility = if (ticket.isActive()) View.VISIBLE else View.GONE
                btnChangeStatus.setOnClickListener {
                    onChangeStatus?.invoke(ticket)
                }
            } else {
                btnChangeStatus.visibility = View.GONE
            }

            btnViewDetails.setOnClickListener {
                onTicketClick(ticket)
            }

            cardView.setOnClickListener {
                onTicketClick(ticket)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        holder.bind(tickets[position])
    }

    override fun getItemCount(): Int = tickets.size

    fun updateList(newTickets: List<Ticket>) {
        tickets = newTickets
        notifyDataSetChanged()
    }
}