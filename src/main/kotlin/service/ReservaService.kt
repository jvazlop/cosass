package org.iesra.service

import org.iesra.exception.EntidadNoEncontradaException
import org.iesra.exception.ValidacionException
import org.iesra.model.Reserva
import org.iesra.repository.Repositorio
import org.iesra.repository.ReservaDao
import java.time.LocalDate

/** Logica de negocio para la gestion de reservas. Valida fechas y estados antes de delegar en el repositorio. */
class ReservaService(
    private val repositorio: Repositorio<Reserva, Int> = ReservaDao()
) {

    /** Crea una nueva reserva validando que las fechas no sean anteriores a hoy y que la salida sea posterior a la entrada. */
    fun crearReserva(idCliente: String, numeroHabitacion: Int, fechaEntrada: LocalDate, fechaSalida: LocalDate, pagadaAhora: Boolean = false, numPersonas: Int = 1, segundoHuesped: String = ""): Reserva {
        if (fechaEntrada.isBefore(LocalDate.now())) {
            throw ValidacionException("La fecha de entrada no puede ser anterior a hoy")
        }
        if (fechaSalida.isBefore(fechaEntrada) || fechaSalida.isEqual(fechaEntrada)) {
            throw ValidacionException("La fecha de salida debe ser posterior a la de entrada")
        }

        val reserva = Reserva(
            idCliente = idCliente,
            numeroHabitacion = numeroHabitacion,
            fechaEntrada = fechaEntrada,
            fechaSalida = fechaSalida,
            pagada = pagadaAhora,
            numPersonas = numPersonas,
            segundoHuesped = segundoHuesped
        )
        return repositorio.guardar(reserva)
    }

    /** Busca una reserva por su ID. Lanza excepcion si no existe. */
    fun buscarReserva(id: Int): Reserva {
        return repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
    }

    /** Devuelve todas las reservas. */
    fun listarReservas(): List<Reserva> {
        return repositorio.buscarTodos()
    }

    /** Devuelve las reservas de un cliente por su NIF. */
    fun listarReservasPorCliente(idCliente: String): List<Reserva> {
        val dao = repositorio as? ReservaDao
            ?: return repositorio.buscarTodos().filter { it.idCliente == idCliente }
        return dao.buscarPorCliente(idCliente)
    }

    /** Devuelve las reservas no canceladas cuya fecha de entrada es hoy. */
    fun listarPendientesHoy(): List<Reserva> {
        return repositorio.buscarTodos().filter {
            it.fechaEntrada == LocalDate.now() && it.estado != Reserva.ESTADO_CANCELADA
        }
    }

    /** Modifica las fechas de entrada y salida de una reserva. */
    fun modificarFechas(id: Int, nuevaEntrada: LocalDate, nuevaSalida: LocalDate): Reserva {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")

        if (nuevaEntrada.isBefore(LocalDate.now())) {
            throw ValidacionException("La nueva fecha de entrada no puede ser anterior a hoy")
        }
        if (nuevaSalida.isBefore(nuevaEntrada) || nuevaSalida.isEqual(nuevaEntrada)) {
            throw ValidacionException("La nueva fecha de salida debe ser posterior a la de entrada")
        }

        val actualizada = reserva.copy(fechaEntrada = nuevaEntrada, fechaSalida = nuevaSalida)
        return repositorio.actualizar(actualizada)
    }

    /** Marca una reserva como pagada. Lanza excepcion si ya lo estaba. */
    fun marcarComoPagada(id: Int): Reserva {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
        if (reserva.pagada) {
            throw ValidacionException("La reserva ya esta pagada")
        }
        val actualizada = reserva.copy(pagada = true)
        return repositorio.actualizar(actualizada)
    }

    /** Cambia el estado de una reserva a confirmada. */
    fun confirmarReserva(id: Int): Reserva {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
        val actualizada = reserva.copy(estado = Reserva.ESTADO_CONFIRMADA)
        return repositorio.actualizar(actualizada)
    }

    /** Cancela una reserva cambiando su estado a cancelada. */
    fun cancelarReserva(id: Int): Reserva {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
        val actualizada = reserva.copy(estado = Reserva.ESTADO_CANCELADA)
        return repositorio.actualizar(actualizada)
    }

    /** Finaliza una reserva (checkout). No se puede finalizar una ya cancelada. */
    fun finalizarReserva(id: Int): Reserva {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
        if (reserva.estado == Reserva.ESTADO_CANCELADA) {
            throw ValidacionException("No se puede finalizar una reserva cancelada")
        }
        val actualizada = reserva.copy(estado = Reserva.ESTADO_FINALIZADA)
        return repositorio.actualizar(actualizada)
    }

    /** Elimina una reserva de la base de datos. */
    fun eliminarReserva(id: Int): Boolean {
        val reserva = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Reserva con id $id no encontrada")
        return repositorio.eliminar(reserva.id)
    }


}
