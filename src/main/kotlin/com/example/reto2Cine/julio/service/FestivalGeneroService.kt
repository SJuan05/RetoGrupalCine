/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalGenero
import com.example.reto2Cine.julio.repository.FestivalGeneroRepository
import org.springframework.stereotype.Service

@Service
class FestivalGeneroService(private val repository: FestivalGeneroRepository) {

    fun listarTodas(): List<FestivalGenero> = repository.findAll()
    fun listar(): List<FestivalGenero> = listarTodas()

    fun listarGeneros() = repository.listarGeneros()

    fun buscarPorId(festivalId: Int, generoId: Int): FestivalGenero? =
        repository.findById(festivalId, generoId)
    fun buscar(festivalId: Int, generoId: Int): FestivalGenero? = buscarPorId(festivalId, generoId)

    fun guardar(rel: FestivalGenero, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.festivalId, rel.generoId) != null) {
                throw IllegalArgumentException("Ese género ya está asignado a ese festival.")
            }
            repository.save(rel)
        }
    }

    fun crear(rel: FestivalGenero): Boolean {
        return try {
            guardar(rel, false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun actualizarAtributo(rel: FestivalGenero) = guardar(rel, true)

    fun eliminar(festivalId: Int, generoId: Int) = repository.delete(festivalId, generoId)
    fun borrar(festivalId: Int, generoId: Int) = eliminar(festivalId, generoId)
}
