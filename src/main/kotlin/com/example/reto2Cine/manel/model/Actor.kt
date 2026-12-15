/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.model

data class Actor(
    var id: Int? = null,
    var nombre: String = "",
    var nacionalidad: String = "",
    var edad: Int = 0,
    var foto: String = "",
    var cache: Double = 0.0
)
