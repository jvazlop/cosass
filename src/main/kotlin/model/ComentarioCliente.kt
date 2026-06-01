package org.iesra.model

import java.time.LocalDateTime

/** Comentario u opinion dejada por un cliente. Se almacena en MongoDB (coleccion comentarios_clientes). */
data class ComentarioCliente(
    val id: String = "",
    val nombreCliente: String,
    val fecha: LocalDateTime = LocalDateTime.now()
)
