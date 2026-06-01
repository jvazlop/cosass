package org.iesra.model

/** Datos personales de un huesped del hotel. Se almacena en H2 (tabla clientes). */
data class Cliente(
    val id: String,
    var nombre: String,
    var email: String,
    var telefono: String
)
