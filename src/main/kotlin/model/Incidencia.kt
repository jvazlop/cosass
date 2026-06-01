package org.iesra.model

import java.time.LocalDateTime

/** Incidencia reportada en una habitacion. Se almacena en MongoDB (coleccion incidencias). */
data class Incidencia(
    val id: String = "",
    val numeroHabitacion: Int,
    val descripcion: String,
    val fecha: LocalDateTime = LocalDateTime.now(),
    var resuelta: Boolean = false
)
