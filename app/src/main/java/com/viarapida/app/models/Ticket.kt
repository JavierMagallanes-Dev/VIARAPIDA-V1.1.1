package com.viarapida.app.models

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

data class Ticket(
    var id: String = "",
    val userId: String = "",
    val userName: String = "",
    val routeId: String = "",
    val passengerName: String = "",
    val passengerDNI: String = "",
    val seatNumber: Int = 0,
    val origin: String = "",
    val destination: String = "",
    val departureTime: String = "",
    val price: Double = 0.0,
    val purchaseDate: Timestamp? = null,
    val status: String = "Activo" // "Activo" o "Usado"
) {
    // Constructor vacío requerido por Firebase
    constructor() : this("", "", "", "", "", "", 0, "", "", "", 0.0, null, "Activo")

    // Verificar si el ticket está activo
    fun isActive(): Boolean {
        return status == "Activo"
    }

    // Formatear fecha de compra
    fun getFormattedPurchaseDate(): String {
        return purchaseDate?.let {
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            sdf.format(it.toDate())
        } ?: "N/A"
    }

    // Formatear precio
    fun getFormattedPrice(): String {
        return "S/. %.2f".format(price)
    }

    // Obtener información completa de la ruta
    fun getRouteInfo(): String {
        return "$origin → $destination"
    }
}