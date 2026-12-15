/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.model

data class Personaje(
    var id: Int? = null,
    var nombre: String = "",
    var rol: String = "",
    var lineasGuion: Int = 0,
    var foto: String = "",
    var minutosPantalla: Int = 0
)
