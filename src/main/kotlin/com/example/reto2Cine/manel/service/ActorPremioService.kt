/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.service

import com.example.reto2Cine.manel.model.ActorPremio
import com.example.reto2Cine.manel.repository.ActorPremioRepository
import org.springframework.stereotype.Service

@Service
class ActorPremioService(private val repository: ActorPremioRepository) {

    fun listarTodas(): List<ActorPremio> = repository.findAll()
    fun listar(): List<ActorPremio> = listarTodas()

    fun buscarPorId(actorId: Int, premioId: Int): ActorPremio? =
        repository.findById(actorId, premioId)
    fun buscar(actorId: Int, premioId: Int): ActorPremio? = buscarPorId(actorId, premioId)

    fun guardar(rel: ActorPremio, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.actorId, rel.premioId) != null) {
                throw IllegalArgumentException("Ese premio ya está asignado a ese actor.")
            }
            repository.save(rel)
        }
    }

    fun crear(rel: ActorPremio): Boolean {
        return try {
            guardar(rel, false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun actualizarAtributo(rel: ActorPremio) = guardar(rel, true)

    fun eliminar(actorId: Int, premioId: Int) = repository.delete(actorId, premioId)
    fun borrar(actorId: Int, premioId: Int) = eliminar(actorId, premioId)
}
