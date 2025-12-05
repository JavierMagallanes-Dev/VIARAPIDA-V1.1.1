package com.viarapida.app.utils

import android.util.Patterns

object Validators {

    /**
     * Valida que un texto no esté vacío
     */
    fun isNotEmpty(text: String): Boolean {
        return text.trim().isNotEmpty()
    }

    /**
     * Valida formato de email
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Valida longitud mínima de contraseña (6 caracteres)
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    /**
     * Valida DNI peruano (8 dígitos numéricos)
     */
    fun isValidDNI(dni: String): Boolean {
        return dni.matches(Regex("^\\d{8}$"))
    }

    /**
     * Valida que origen y destino sean diferentes
     */
    fun areLocationsDifferent(origin: String, destination: String): Boolean {
        return origin != destination && origin.isNotEmpty() && destination.isNotEmpty()
    }

    /**
     * Valida nombre completo (mínimo 3 caracteres)
     */
    fun isValidName(name: String): Boolean {
        return name.trim().length >= 3
    }
}