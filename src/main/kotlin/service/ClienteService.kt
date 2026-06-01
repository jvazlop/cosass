package org.iesra.service

import org.iesra.exception.EntidadNoEncontradaException
import org.iesra.model.Cliente
import org.iesra.repository.ClienteDao
import org.iesra.repository.Repositorio
import org.iesra.validator.Validador

/** Logica de negocio para la gestion de clientes. Aplica validaciones antes de delegar en el repositorio. */
class ClienteService(private val repositorio: Repositorio<Cliente, String> = ClienteDao()) {

    /** Registra un nuevo cliente validando NIF, nombre, email y telefono. */
    fun registrarCliente(id: String, nombre: String, email: String, telefono: String): Cliente {
        Validador.comprobarNif(id)
        Validador.comprobarTextoNoVacio(nombre, "nombre")
        Validador.comprobarEmail(email)
        Validador.comprobarTelefono(telefono)

        val existente = repositorio.buscarPorId(id)
        if (existente != null) {
            throw IllegalArgumentException("Ya existe un cliente con el NIF $id")
        }

        val cliente = Cliente(id, nombre, email, telefono)
        return repositorio.guardar(cliente)
    }

    /** Busca un cliente por su NIF. Lanza excepcion si no existe. */
    fun buscarCliente(id: String): Cliente {
        return repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Cliente con NIF $id no encontrado")
    }

    /** Devuelve la lista completa de clientes. */
    fun listarClientes(): List<Cliente> {
        return repositorio.buscarTodos()
    }

    /** Actualiza los datos de un cliente existente validando nombre, email y telefono. */
    fun actualizarCliente(id: String, nombre: String, email: String, telefono: String): Cliente {
        Validador.comprobarTextoNoVacio(nombre, "nombre")
        Validador.comprobarEmail(email)
        Validador.comprobarTelefono(telefono)

        val clienteExistente = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Cliente con NIF $id no encontrado")

        val clienteActualizado = clienteExistente.copy(nombre = nombre, email = email, telefono = telefono)
        return repositorio.actualizar(clienteActualizado)
    }

    /** Elimina un cliente por su NIF. Lanza excepcion si no existe. */
    fun eliminarCliente(id: String): Boolean {
        val cliente = repositorio.buscarPorId(id)
            ?: throw EntidadNoEncontradaException("Cliente con NIF $id no encontrado")
        return repositorio.eliminar(cliente.id)
    }

    /** Comprueba si un cliente con ese NIF ya existe. */
    fun existeCliente(id: String): Boolean {
        return repositorio.buscarPorId(id) != null
    }

    /** Devuelve el cliente si existe, o lo crea si no. */
    fun obtenerOCrearCliente(id: String, nombre: String, email: String, telefono: String): Cliente {
        val existente = repositorio.buscarPorId(id)
        if (existente != null) {
            return existente
        }
        Validador.comprobarNif(id)
        Validador.comprobarTextoNoVacio(nombre, "nombre")
        Validador.comprobarEmail(email)
        Validador.comprobarTelefono(telefono)
        val cliente = Cliente(id, nombre, email, telefono)
        return repositorio.guardar(cliente)
    }
}
