/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.service

import com.example.reto2Cine.manel.model.Personaje
import com.example.reto2Cine.manel.repository.PersonajeRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths

@Service
class PersonajeService(private val repository: PersonajeRepository) {

    fun listarTodas(): List<Personaje> = repository.findAll()
    fun listar(): List<Personaje> = listarTodas()

    fun buscarPorId(id: Int): Personaje? = repository.findById(id)
    fun buscar(id: Int): Personaje? = buscarPorId(id)

    fun guardar(personaje: Personaje) {
        if (personaje.id == null) {
            repository.save(personaje)
        } else {
            repository.update(personaje)
        }
    }

    fun eliminar(id: Int) = repository.deleteById(id)
    fun borrar(id: Int) = eliminar(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/personajes.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/personajes.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val personaje = Personaje(
                id = (fila["id"] ?: fila["personaje_id"])?.trim()?.toIntOrNull(),
                nombre = fila["nombre"]?.trim().orEmpty(),
                rol = fila["rol"]?.trim().orEmpty(),
                lineasGuion = fila["lineas_guion"]?.trim()?.toIntOrNull() ?: 0,
                foto = fila["foto"]?.trim().orEmpty(),
                minutosPantalla = fila["minutos_en_pantalla"]?.trim()?.toIntOrNull() ?: 0
            )
            repository.save(personaje)
            total++
        }
        return total
    }
}
