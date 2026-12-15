/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.repository.FestivalPremioRepository
import org.springframework.stereotype.Service

@Service
class FestivalPremioService(private val repository: FestivalPremioRepository) {

    fun listarTodas(): List<FestivalPremio> = repository.findAll()
    fun listar(): List<FestivalPremio> = listarTodas()

    fun buscarPorId(festivalId: Int, premioId: Int): FestivalPremio? =
        repository.findById(festivalId, premioId)
    fun buscar(festivalId: Int, premioId: Int): FestivalPremio? = buscarPorId(festivalId, premioId)

    fun guardar(rel: FestivalPremio, esEdicion: Boolean) {
        if (esEdicion) {
            repository.updateAtributo(rel)
        } else {
            if (repository.findById(rel.festivalId, rel.premioId) != null) {
                throw IllegalArgumentException("Ese premio ya está asignado a ese festival.")
            }
            repository.save(rel)
        }
    }

    fun crear(rel: FestivalPremio): Boolean {
        return try {
            guardar(rel, false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun actualizarAtributo(rel: FestivalPremio) = guardar(rel, true)

    fun eliminar(festivalId: Int, premioId: Int) = repository.delete(festivalId, premioId)
    fun borrar(festivalId: Int, premioId: Int) = eliminar(festivalId, premioId)
}
