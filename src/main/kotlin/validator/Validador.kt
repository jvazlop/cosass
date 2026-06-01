package org.iesra.validator

import org.iesra.exception.ValidacionException

/** Validaciones de formato mediante expresiones regulares. NIF, email y telefono. */
object Validador {

    private val REGEX_EMAIL = Regex("^[\\w.-]+@[\\w.-]+\\.\\w{2,}\$")
    private val REGEX_TELEFONO = Regex("^\\+?\\d{9,15}\$")
    private val REGEX_NIF = Regex("^\\d{8}[A-Z]\$")
    private val LETRAS_NIF = "TRWAGMYFPDXBNJZSQVHLCKE"

    /** Valida el formato del email con regex. */
    fun validarEmail(email: String): Boolean {
        return email.matches(REGEX_EMAIL)
    }

    /** Valida el formato del telefono (9-15 digitos, mas opcional). */
    fun validarTelefono(telefono: String): Boolean {
        return telefono.matches(REGEX_TELEFONO)
    }

    /** Valida formato del NIF (8 digitos + letra de control correcta segun algoritmo modulo 23). */
    fun validarNif(nif: String): Boolean {
        if (!nif.matches(REGEX_NIF)) return false
        val numero = nif.substring(0, 8).toInt()
        val letra = nif.last()
        return letra == LETRAS_NIF[numero % 23]
    }

    /** Comprueba el email y lanza excepcion si no es valido. */
    fun comprobarEmail(email: String) {
        if (!validarEmail(email)) {
            throw ValidacionException("El email '$email' no tiene un formato valido")
        }
    }

    /** Comprueba el telefono y lanza excepcion si no es valido. */
    fun comprobarTelefono(telefono: String) {
        if (!validarTelefono(telefono)) {
            throw ValidacionException("El telefono '$telefono' no tiene un formato valido (9-15 digitos)")
        }
    }

    /** Comprueba el NIF (formato + letra de control) y lanza excepcion si no es valido. */
    fun comprobarNif(nif: String) {
        if (!validarNif(nif)) {
            throw ValidacionException("El NIF '$nif' no es valido (8 digitos + letra de control correcta)")
        }
    }

    /** Comprueba que un campo de texto no este vacio. */
    fun comprobarTextoNoVacio(valor: String, campo: String) {
        if (valor.isBlank()) {
            throw ValidacionException("El campo '$campo' no puede estar vacio")
        }
    }
}
