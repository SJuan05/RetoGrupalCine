/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.model

data class FestivalPremio(
    var festivalId: Int = 0,
    var premioId: Int = 0,
    var anioConcesion: Int = 2026,
    val nombreFestival: String = "",
    val nombrePremio: String = ""
)
