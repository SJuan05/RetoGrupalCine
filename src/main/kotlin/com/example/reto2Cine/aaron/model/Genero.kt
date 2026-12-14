/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.model

data class Genero(
    var id: Int? = null,
    var nombre: String = "",
    var descripcion: String = "",
    var popularidad: Int = 50,
    var foto: String = "palma_oro.webp"
)