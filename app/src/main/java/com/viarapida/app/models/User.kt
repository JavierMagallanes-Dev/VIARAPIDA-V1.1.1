package com.viarapida.app.models

import com.google.firebase.Timestamp

data class User(
    var id: String = "",
    val name: String = "",
    val email: String = "",
    val isAdmin: Boolean = false,
    val createdAt: Timestamp? = null
) {
    // Constructor vacío requerido por Firebase
    constructor() : this("", "", "", false, null)
}