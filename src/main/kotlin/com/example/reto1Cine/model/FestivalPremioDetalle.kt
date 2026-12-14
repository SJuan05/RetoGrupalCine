package com.example.reto1Cine.model
/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class FestivalPremioDetalle(
    val id_festival: Int,
    val id_premio: Int,
    val nombreFestival: String,
    val ciudadFestival: String,
    val nombrePremio: String,
    val categoriaPremio: String,
    val dotacion: Double,
    val anio_concesion: Int
)