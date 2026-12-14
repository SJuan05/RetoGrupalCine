package com.example.reto1Cine.model
/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class FestivalPremio(
    var id_festival: Int = 0,
    var id_premio: Int = 0,
    var anio_concesion: Int = 2026
)