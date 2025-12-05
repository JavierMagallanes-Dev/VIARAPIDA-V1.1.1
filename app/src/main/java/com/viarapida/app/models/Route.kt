package com.viarapida.app.models

data class Route(
    var id: String = "",
    val origin: String = "",
    val destination: String = "",
    val departureTime: String = "",
    val price: Double = 0.0,
    val totalSeats: Int = 40,
    val occupiedSeats: List<Int> = emptyList()
) {
    // Constructor vacío requerido por Firebase
    constructor() : this("", "", "", "", 0.0, 40, emptyList())

    // Calcular asientos disponibles
    fun getAvailableSeatsCount(): Int {
        return totalSeats - occupiedSeats.size
    }

    // Verificar si un asiento está ocupado
    fun isSeatOccupied(seatNumber: Int): Boolean {
        return occupiedSeats.contains(seatNumber)
    }

    // Formatear precio con símbolo de moneda
    fun getFormattedPrice(): String {
        return "S/. %.2f".format(price)
    }
}