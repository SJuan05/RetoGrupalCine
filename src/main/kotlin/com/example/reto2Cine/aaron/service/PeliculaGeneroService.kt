/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.service

import com.example.reto2Cine.aaron.model.PeliculaGenero
import com.example.reto2Cine.aaron.repository.PeliculaGeneroRepository
import org.springframework.stereotype.Service

@Service
class PeliculaGeneroService(private val repository: PeliculaGeneroRepository) {

    fun listarTodas(): List<PeliculaGenero> = repository.findAll()

    fun buscarPorId(peliculaId: Int, generoId: Int): PeliculaGenero? =
        repository.findById(peliculaId, generoId)

    fun guardar(rel: PeliculaGenero, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.peliculaId, rel.generoId) != null) {
                throw IllegalArgumentException("Esa película ya tiene asignado ese género.")
            }
            repository.save(rel)
        }
    }

    fun eliminar(peliculaId: Int, generoId: Int) = repository.delete(peliculaId, generoId)
}