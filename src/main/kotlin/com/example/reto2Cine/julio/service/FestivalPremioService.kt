package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.model.FestivalPremioDetalle
import com.example.reto2Cine.julio.repository.FestivalPremioRepository
import com.example.reto2Cine.julio.repository.FestivalRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Service
class FestivalPremioService(
    private val repository: FestivalPremioRepository,
    private val festivalRepository: FestivalRepository
) {

    fun listar(): MutableList<FestivalPremioDetalle> = repository.listarConJoin()

    fun buscar(idFestival: Int, idPremio: Int): FestivalPremio? =
        repository.buscarPorIds(idFestival, idPremio)

    @Transactional
    fun crear(fp: FestivalPremio): Boolean {
        // Evitamos duplicar la misma combinación (id_festival, id_premio)
        if (repository.buscarPorIds(fp.id_festival, fp.id_premio) != null) {
            return false
        }
        repository.crear(fp)
        recalcularDotacionFestival(fp.id_festival)
        return true
    }

    fun actualizarAtributo(fp: FestivalPremio) {
        repository.actualizarAtributo(fp)
    }

    @Transactional
    fun borrar(idFestival: Int, idPremio: Int) {
        repository.borrarPorIds(idFestival, idPremio)
        recalcularDotacionFestival(idFestival)
    }

    // Actualiza el atributo derivado dotacion_acumulada del festival
    private fun recalcularDotacionFestival(idFestival: Int) {
        val festival = festivalRepository.buscarPorID(idFestival) ?: return
        val totalDotacion = repository.listarConJoin()
            .filter { it.id_festival == idFestival }
            .sumOf { it.dotacion }
        festivalRepository.actualizar(festival.copy(dotacion_acumulada = totalDotacion))
    }
}