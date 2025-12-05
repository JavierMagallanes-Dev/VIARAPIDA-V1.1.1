package com.viarapida.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.viarapida.app.R
import com.viarapida.app.models.Route

class RoutesAdapter(
    private var routes: List<Route>,
    private val onRouteSelected: (Route) -> Unit
) : RecyclerView.Adapter<RoutesAdapter.RouteViewHolder>() {

    inner class RouteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrigin: TextView = itemView.findViewById(R.id.tvOrigin)
        private val tvDestination: TextView = itemView.findViewById(R.id.tvDestination)
        private val tvDepartureTime: TextView = itemView.findViewById(R.id.tvDepartureTime)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvAvailableSeats: TextView = itemView.findViewById(R.id.tvAvailableSeats)
        private val btnSelect: Button = itemView.findViewById(R.id.btnSelect)

        fun bind(route: Route) {
            tvOrigin.text = route.origin
            tvDestination.text = route.destination
            tvDepartureTime.text = route.departureTime
            tvPrice.text = route.getFormattedPrice()
            tvAvailableSeats.text = "${route.getAvailableSeatsCount()} disponibles"

            btnSelect.setOnClickListener {
                onRouteSelected(route)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_route, parent, false)
        return RouteViewHolder(view)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        holder.bind(routes[position])
    }

    override fun getItemCount(): Int = routes.size

    fun updateList(newRoutes: List<Route>) {
        routes = newRoutes
        notifyDataSetChanged()
    }
}