package org.iesra.service

import org.iesra.exception.EntidadNoEncontradaException
import org.iesra.exception.ValidacionException
import org.iesra.model.Incidencia
import org.iesra.repository.IncidenciaRepository
import org.iesra.repository.Repositorio

/** Logica de negocio para la gestion de incidencias. Se almacenan en MongoDB. */
class IncidenciaService(
    private val repositorio: Repositorio<Incidencia, String> = IncidenciaRepository()
) {
    /** Reporta una nueva incidencia validando que la descripcion no este vacia. */
    fun reportarIncidencia(numeroHabitacion: Int, descripcion: String): Incidencia {
        if (descripcion.isBlank()) {
            throw ValidacionException("La descripcion de la incidencia no puede estar vacia")
        }
        val incidencia = Incidencia(numeroHabitacion = numeroHabitacion, descripcion = descripcion)
        return repositorio.guardar(incidencia)
    }

    /** Busca una incidencia por su ID. Lanza excepcion si no existe. */
    fun buscarIncidencia(id: String): Incidencia {
        return repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Incidencia con id $id no encontrada")
    }

    /** Devuelve todas las incidencias. */
    fun listarIncidencias(): List<Incidencia> {
        return repositorio.buscarTodos()
    }

    /** Filtra incidencias por numero de habitacion. */
    fun listarIncidenciasPorHabitacion(numeroHabitacion: Int): List<Incidencia> {
        val repo = repositorio as? IncidenciaRepository
            ?: return repositorio.buscarTodos().filter { it.numeroHabitacion == numeroHabitacion }
        return repo.buscarPorHabitacion(numeroHabitacion)
    }

    /** Devuelve solo las incidencias que aun no estan resueltas. */
    fun listarIncidenciasNoResueltas(): List<Incidencia> {
        val repo = repositorio as? IncidenciaRepository
            ?: return repositorio.buscarTodos().filter { !it.resuelta }
        return repo.buscarNoResueltas()
    }

    /** Marca una incidencia como resuelta. */
    fun marcarComoResuelta(id: String): Incidencia {
        val incidencia = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Incidencia con id $id no encontrada")
        val actualizada = incidencia.copy(resuelta = true)
        return repositorio.actualizar(actualizada)
    }

    /** Elimina una incidencia por su ID. */
    fun eliminarIncidencia(id: String): Boolean {
        val incidencia = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Incidencia con id $id no encontrada")
        return repositorio.eliminar(incidencia.id)
    }
}
