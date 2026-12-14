package com.example.reto1Cine.repository

import com.example.reto1Cine.model.Premio
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Repository
class PremioRepository(private val jdbcClient: JdbcClient) {

    private val rutaCsv: Path = Path.of("src/main/resources/data/premios.csv")

    fun leerPremios(): MutableList<Premio> {
        val sql = "SELECT id, nombre, categoria, dotacion, organizador, foto FROM premios ORDER BY id ASC"
        return jdbcClient.sql(sql)
            .query(Premio::class.java)
            .list()
            .filterNotNull()
            .toMutableList()
    }

    fun buscarPorID(id: Int): Premio? {
        val sql = "SELECT id, nombre, categoria, dotacion, organizador, foto FROM premios WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Premio::class.java)
            .optional()
            .orElse(null)
    }

    fun crear(premio: Premio): Int {
        val sql = """
            INSERT INTO premios (nombre, categoria, dotacion, organizador, foto)
            VALUES (:nombre, :categoria, :dotacion, :organizador, :foto)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("nombre", premio.nombre)
            .param("categoria", premio.categoria)
            .param("dotacion", premio.dotacion)
            .param("organizador", premio.organizador)
            .param("foto", premio.foto)
            .update()
    }

    fun actualizar(premio: Premio): Int {
        val sql = """
            UPDATE premios
            SET nombre = :nombre, categoria = :categoria, dotacion = :dotacion,
                organizador = :organizador, foto = :foto
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("nombre", premio.nombre)
            .param("categoria", premio.categoria)
            .param("dotacion", premio.dotacion)
            .param("organizador", premio.organizador)
            .param("foto", premio.foto)
            .param("id", premio.id)
            .update()
    }

    fun borrarPorId(id: Int): Int {
        val sql = "DELETE FROM premios WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }

    fun leerDesdeCsv(): List<Premio> {
        if (!Files.exists(rutaCsv)) return emptyList()
        val filas = csvReader { delimiter = ';' }.readAllWithHeader(rutaCsv.toFile())
        return filas.map { fila ->
            Premio(
                id = fila["id"]?.toIntOrNull() ?: 0,
                nombre = fila["nombre"] ?: "",
                categoria = fila["categoria"] ?: "",
                dotacion = fila["dotacion"]?.toDoubleOrNull() ?: 0.0,
                organizador = fila["organizador"] ?: "",
                foto = fila["foto"] ?: ""
            )
        }
    }

    fun borrarTodos(): Int {
        return jdbcClient.sql("DELETE FROM premios").update()
    }
}