package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalGenero
import com.example.reto2Cine.julio.model.FestivalGeneroDetalle
import com.example.reto2Cine.julio.model.GeneroOpcion
import com.example.reto2Cine.julio.repository.FestivalGeneroRepository
import org.springframework.stereotype.Service

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Service
class FestivalGeneroService(private val repository: FestivalGeneroRepository) {

    fun listarGeneros(): MutableList<GeneroOpcion> = repository.listarGeneros()

    fun listar(): MutableList<FestivalGeneroDetalle> = repository.listarConJoin()

    fun buscar(idFestival: Int, idGenero: Int): FestivalGenero? =
        repository.buscarPorIds(idFestival, idGenero)

    fun crear(fg: FestivalGenero): Boolean {
        if (repository.buscarPorIds(fg.id_festival, fg.id_genero) != null) {
            return false
        }
        repository.crear(fg)
        return true
    }

    fun actualizarAtributo(fg: FestivalGenero) {
        repository.actualizarAtributo(fg)
    }

    fun borrar(idFestival: Int, idGenero: Int) {
        repository.borrarPorIds(idFestival, idGenero)
    }
}