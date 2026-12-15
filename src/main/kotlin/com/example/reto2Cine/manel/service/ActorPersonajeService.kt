/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.service

import com.example.reto2Cine.manel.model.ActorPersonaje
import com.example.reto2Cine.manel.repository.ActorPersonajeRepository
import org.springframework.stereotype.Service

@Service
class ActorPersonajeService(private val repository: ActorPersonajeRepository) {

    fun listarTodas(): List<ActorPersonaje> = repository.findAll()
    fun listar(): List<ActorPersonaje> = listarTodas()

    fun buscarPorId(actorId: Int, personajeId: Int): ActorPersonaje? =
        repository.findById(actorId, personajeId)
    fun buscar(actorId: Int, personajeId: Int): ActorPersonaje? = buscarPorId(actorId, personajeId)

    fun guardar(rel: ActorPersonaje, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.actorId, rel.personajeId) != null) {
                throw IllegalArgumentException("Ese personaje ya está asignado a ese actor.")
            }
            repository.save(rel)
        }
    }

    fun crear(rel: ActorPersonaje): Boolean {
        return try {
            guardar(rel, false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun actualizarAtributo(rel: ActorPersonaje) = guardar(rel, true)

    fun eliminar(actorId: Int, personajeId: Int) = repository.delete(actorId, personajeId)
    fun borrar(actorId: Int, personajeId: Int) = eliminar(actorId, personajeId)
}
