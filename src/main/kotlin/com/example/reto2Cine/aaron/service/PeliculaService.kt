package com.example.reto2Cine.aaron.service

import com.example.reto2Cine.aaron.model.Pelicula
import com.example.reto2Cine.aaron.repository.PeliculaRepository
import org.springframework.stereotype.Service

/**
 * @author [Aarón García Juan]
 * Entidad: Peliculas
 */
@Service
class PeliculaService(private val repository: PeliculaRepository) {

    fun listar(): List<Pelicula> = repository.leerTodos()

    fun buscar(id: Int): Pelicula? = repository.buscarPorId(id)

    fun guardar(pelicula: Pelicula) = repository.guardar(pelicula)

    fun borrar(id: Int) = repository.borrarPorId(id)
}
