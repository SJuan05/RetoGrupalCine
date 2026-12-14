/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.service

import com.example.reto2Cine.aaron.model.PeliculaPersonaje
import com.example.reto2Cine.aaron.repository.PeliculaPersonajeRepository
import org.springframework.stereotype.Service

@Service
class PeliculaPersonajeService(private val repository: PeliculaPersonajeRepository) {

    fun listarTodas(): List<PeliculaPersonaje> = repository.findAll()

    fun listarPersonajesSelect(): List<Map<String, Any?>> = repository.findAllPersonajesSelect()

    fun buscarPorId(peliculaId: Int, personajeId: Int): PeliculaPersonaje? =
        repository.findById(peliculaId, personajeId)

    fun guardar(rel: PeliculaPersonaje, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.peliculaId, rel.personajeId) != null) {
                throw IllegalArgumentException("Ese personaje ya está asociado a esa película.")
            }
            repository.save(rel)
        }
    }

    fun eliminar(peliculaId: Int, personajeId: Int) = repository.delete(peliculaId, personajeId)
}