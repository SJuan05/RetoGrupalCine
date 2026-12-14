package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.repository.FestivalRepository
import org.springframework.stereotype.Service

/**
 * @author [Julio Peris Mazuecos]
 * Entidad: Festivales
 */
@Service
class FestivalService(private val repository: FestivalRepository) {

    fun listar(): List<Festival> = repository.leerFestivales()

    fun buscar(id: Int): Festival? = repository.buscarPorID(id)

    fun guardar(festival: Festival) {
        if (festival.id == 0) {
            repository.crear(festival)
        } else {
            repository.actualizar(festival)
        }
    }

    fun borrar(id: Int) = repository.borrarPorId(id)
}
