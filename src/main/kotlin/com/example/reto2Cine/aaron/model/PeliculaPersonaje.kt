/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.model

data class PeliculaPersonaje(
    var peliculaId: Int = 0,
    var personajeId: Int = 0,
    var papelActor: String = "",
    val tituloPelicula: String = "",
    val nombrePersonaje: String = ""
)