/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.model

data class Pelicula(
    var id: Int? = null,
    var titulo: String = "",
    var director: String = "",
    var duracion: Int = 0,
    var puntuacion: Double = 0.0,
    var foto: String = "img.png"
)