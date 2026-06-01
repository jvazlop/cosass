package org.iesra.repository

/** Interfaz generica que define el contrato CRUD para cualquier entidad del dominio. */
interface Repositorio<T, ID> {
    fun guardar(entidad: T): T
    fun buscarPorId(id: ID): T?
    fun buscarTodos(): List<T>
    fun actualizar(entidad: T): T
    fun eliminar(id: ID): Boolean
}
