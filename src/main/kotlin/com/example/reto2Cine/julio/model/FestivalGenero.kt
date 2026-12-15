/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.model

data class FestivalGenero(
    var festivalId: Int = 0,
    var generoId: Int = 0,
    var pesoProgramacion: Double = 0.0,
    val nombreFestival: String = "",
    val nombreGenero: String = ""
)
