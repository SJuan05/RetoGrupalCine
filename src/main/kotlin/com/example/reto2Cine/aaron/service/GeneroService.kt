/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.service

import com.example.reto2Cine.aaron.model.Genero
import com.example.reto2Cine.aaron.repository.GeneroRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths

@Service
class GeneroService(private val repository: GeneroRepository) {

    fun listarTodos(): List<Genero> = repository.findAll()

    fun buscarPorId(id: Int): Genero? = repository.findById(id)

    fun guardar(genero: Genero) {
        if (genero.id == null) repository.save(genero) else repository.update(genero)
    }

    fun eliminar(id: Int) = repository.deleteById(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/generos.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/generos.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val idCsv = (fila["id"] ?: fila["id_genero"])?.trim()?.toIntOrNull()
            val genero = Genero(
                id = idCsv,
                nombre = fila["nombre"]?.trim().orEmpty(),
                descripcion = fila["descripcion"]?.trim().orEmpty(),
                popularidad = fila["popularidad"]?.trim()?.toIntOrNull() ?: 50,
                foto = fila["foto"]?.trim().takeUnless { it.isNullOrEmpty() } ?: "palma_oro.webp"
            )
            repository.save(genero)
            total++
        }
        return total
    }
}