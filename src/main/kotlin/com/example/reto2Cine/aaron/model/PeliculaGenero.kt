/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.model

data class PeliculaGenero(
    var peliculaId: Int = 0,
    var generoId: Int = 0,
    var esPrincipal: Int = 1,
    val tituloPelicula: String = "",
    val nombreGenero: String = ""
)