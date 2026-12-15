/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.repository.FestivalPremioRepository
import com.example.reto2Cine.julio.repository.FestivalRepository
import org.springframework.stereotype.Service

@Service
class FestivalPremioService(
    private val repository: FestivalPremioRepository,
    private val festivalRepository: FestivalRepository
) {

    fun listar(): MutableList<FestivalPremio?> = repository.leerRelaciones()

    fun buscar(festivalId: Int, premioId: Int): FestivalPremio? =
        repository.buscarPorID(festivalId, premioId)

    fun guardar(relacion: FestivalPremio, esEdicion: Boolean) {
        if (esEdicion) {
            repository.actualizar(relacion)
        } else {
            if (repository.buscarPorID(relacion.festivalId, relacion.premioId) != null) {
                throw IllegalArgumentException("Ese premio ya está asociado a ese festival.")
            }
            repository.crear(relacion)
            festivalRepository.recalcularDotacionAcumulada(relacion.festivalId)
        }
    }

    fun borrar(festivalId: Int, premioId: Int) {
        repository.borrarPorId(festivalId, premioId)
        festivalRepository.recalcularDotacionAcumulada(festivalId)
    }
}