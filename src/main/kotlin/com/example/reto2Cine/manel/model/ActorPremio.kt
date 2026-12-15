/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.model

data class ActorPremio(
    var actorId: Int = 0,
    var premioId: Int = 0,
    var cantidad: Int = 1,
    val nombreActor: String = "",
    val nombrePremio: String = ""
)
