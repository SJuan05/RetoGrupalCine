package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Premio
import com.example.reto2Cine.julio.repository.PremioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Service
class PremioService(private val repository: PremioRepository) {

    fun listar(): MutableList<Premio> = repository.leerPremios()

    fun buscar(id: Int): Premio? = repository.buscarPorID(id)

    fun guardar(premio: Premio) {
        if (premio.id == 0) {
            repository.crear(premio)
        } else {
            repository.actualizar(premio)
        }
    }

    fun borrar(id: Int) {
        repository.borrarPorId(id)
    }

    @Transactional
    fun importarCsv(): Boolean {
        if (repository.leerPremios().isNotEmpty()) {
            return false
        }
        val listaCsv = repository.leerDesdeCsv()
        for (premio in listaCsv) {
            repository.crear(premio)
        }
        return true
    }

    @Transactional
    fun reimportarCsv() {
        repository.borrarTodos()
        val listaCsv = repository.leerDesdeCsv()
        for (premio in listaCsv) {
            repository.crear(premio)
        }
    }
}