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

    fun listar(): MutableList<FestivalGenero?> = repository.leerRelaciones()

    fun listarGenerosSelect() = repository.leerGenerosSelect()

    fun buscar(festivalId: Int, generoId: Int): FestivalGenero? =
        repository.buscarPorID(festivalId, generoId)

    fun guardar(relacion: FestivalGenero, esEdicion: Boolean) {
        if (esEdicion) {
            repository.actualizar(relacion)
        } else {
            if (repository.buscarPorID(relacion.festivalId, relacion.generoId) != null) {
                throw IllegalArgumentException("Ese festival ya tiene asignado ese género.")
            }
            repository.crear(relacion)
        }
    }

    fun borrar(festivalId: Int, generoId: Int) {
        repository.borrarPorId(festivalId, generoId)
    }
}