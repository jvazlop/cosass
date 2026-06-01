package org.iesra.exception

/** Se lanza cuando no se encuentra una entidad en la base de datos. */
class EntidadNoEncontradaException(mensaje: String) : Exception(mensaje)

/** Se lanza cuando un dato no supera las validaciones de formato. */
class ValidacionException(mensaje: String) : Exception(mensaje)

/** Se lanza cuando falla la conexion con la base de datos relacional (H2). */
class ConexionBaseDatosException(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa)

/** Se lanza cuando falla una operacion de lectura/escritura de ficheros. */
class FicheroException(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa)

/** Se lanza cuando falla una operacion con MongoDB. */
class MongoDBException(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa)
