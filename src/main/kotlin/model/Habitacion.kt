package org.iesra.model

/** Informacion de una habitacion del hotel. Se almacena en H2 (tabla habitaciones). */
data class Habitacion(
    val numero: Int,
    var tipo: String,
    var precioNoche: Double,
    var disponible: Boolean = true
)
