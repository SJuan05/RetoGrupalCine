package com.example.reto2Cine.manel.service

import com.example.reto2Cine.manel.model.Actor
import com.example.reto2Cine.manel.repository.ActorRepository
import org.springframework.stereotype.Service

@Service
class ActorService (private val repository: ActorRepository){
    fun listar(): List<Actor> = repository.obtenerTodos()

    fun buscar(id: Int): Actor? = repository.buscarPorId(id)

    fun guardar(actor: Actor) = repository.guardar(actor)

    fun borrar(id_actor: Int) {
        repository.borrarPorId(id_actor)
    }
}
