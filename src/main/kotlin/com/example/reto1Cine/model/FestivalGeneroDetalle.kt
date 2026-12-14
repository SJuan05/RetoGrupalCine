package com.example.reto1Cine.model
/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class FestivalGeneroDetalle(
    val id_festival: Int,
    val id_genero: Int,
    val nombreFestival: String,
    val nombreGenero: String,
    val peso_programacion: Double
)

data class GeneroOpcion(
    val id: Int,
    val nombre: String
)