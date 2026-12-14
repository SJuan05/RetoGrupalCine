package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.repository.FestivalRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Service
class FestivalService(private val repository: FestivalRepository) {

    fun listar(): MutableList<Festival> = repository.leerFestivales()

    fun buscar(id: Int): Festival? = repository.buscarPorID(id)

    fun guardar(festival: Festival) {
        if (festival.id == 0) {
            repository.crear(festival)
        } else {
            repository.actualizar(festival)
        }
    }

    fun borrar(id: Int) {
        repository.borrarPorId(id)
    }

    // Importa desde festivales.csv solo si la tabla está vacía (evita duplicados)
    @Transactional
    fun importarCsv(): Boolean {
        if (repository.leerFestivales().isNotEmpty()) {
            return false
        }
        val listaCsv = repository.leerDesdeCsv()
        for (festival in listaCsv) {
            repository.crear(festival)
        }
        return true
    }

    // Borra los registros actuales y vuelve a cargar festivales.csv desde cero
    @Transactional
    fun reimportarCsv() {
        repository.borrarTodos()
        val listaCsv = repository.leerDesdeCsv()
        for (festival in listaCsv) {
            repository.crear(festival)
        }
    }
}