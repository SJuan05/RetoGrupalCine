/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.model

data class ActorPersonaje(
    var actorId: Int = 0,
    var personajeId: Int = 0,
    var anyo: Int = 2026,
    val nombreActor: String = "",
    val nombrePersonaje: String = ""
)
