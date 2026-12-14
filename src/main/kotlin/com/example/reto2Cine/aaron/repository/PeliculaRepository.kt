package com.example.reto2Cine.aaron.repository

import com.example.reto2Cine.aaron.model.Pelicula
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.github.doyaaaaaken.kotlincsv.dsl.csvWriter
import org.springframework.stereotype.Repository
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

/**
 * @author [Aarón García Juan]
 * Entidad: Peliculas
 */
@Repository
class PeliculaRepository {

    private val rutaAcceso: Path = Path.of("src/main/resources/data/peliculas.csv")
    private val peliculas = mutableListOf<Pelicula>()

    init {
        if (Files.exists(rutaAcceso)) {
            val archivo: File = rutaAcceso.toFile()
            val filas = csvReader { delimiter = ';' }.readAllWithHeader(archivo)
            filas.forEach { fila ->
                peliculas.add(
                    Pelicula(
                        id = fila["id_pelicula"]?.toInt() ?: 0,
                        titulo = fila["titulo"] ?: "",
                        director = fila["director"] ?: "",
                        duracion = fila["duracion"]?.toInt() ?: 0,
                        puntuacion = fila["puntuacion"]?.toDouble() ?: 0.0,
                        imagen = fila["imagen"] ?: ""
                    )
                )
            }
        }
    }

    private fun volcarDatos() {
        val archivo: File = rutaAcceso.toFile()
        archivo.parentFile.mkdirs()

        val filas = peliculas.map {
            listOf(it.id.toString(), it.titulo, it.director, it.duracion.toString(), it.puntuacion.toString(), it.imagen)
        }
        val cabeceras = listOf("id_pelicula", "titulo", "director", "duracion", "puntuacion", "imagen")

        csvWriter { delimiter = ';' }.writeAll(listOf(cabeceras) + filas, archivo)
    }

    fun leerTodos(): MutableList<Pelicula> = peliculas

    fun buscarPorId(id: Int): Pelicula? = peliculas.find { it.id == id }

    fun guardar(pelicula: Pelicula) {
        val index = peliculas.indexOfFirst { it.id == pelicula.id }
        if (index != -1) {
            peliculas[index] = pelicula
        } else {
            val nuevoId = (peliculas.maxOfOrNull { it.id } ?: 0) + 1
            peliculas.add(pelicula.copy(id = nuevoId))
        }
        volcarDatos()
    }

    fun borrarPorId(id: Int) {
        peliculas.removeAll { it.id == id }
        volcarDatos()
    }
}
