/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.repository

import com.example.reto2Cine.julio.model.Premio
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class PremioRepository(private val jdbcClient: JdbcClient) {

    fun leerPremios(): MutableList<Premio?> {
        val sql = """
            SELECT id, nombre, categoria,
                   COALESCE(dotacion, 0.0) AS dotacion,
                   organizador,
                   COALESCE(foto, 'palma_oro.webp') AS foto
            FROM premios
            ORDER BY id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(Premio::class.java)
            .list()
            .toMutableList()
    }

    fun buscarPorID(id: Int): Premio? {
        val sql = """
            SELECT id, nombre, categoria,
                   COALESCE(dotacion, 0.0) AS dotacion,
                   organizador,
                   COALESCE(foto, 'palma_oro.webp') AS foto
            FROM premios
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Premio::class.java)
            .optional()
            .orElse(null)
    }

    fun crear(premio: Premio): Int {
        return if (premio.id != null) {
            val sql = """
                INSERT INTO premios (id, nombre, categoria, dotacion, organizador, foto)
                VALUES (:id, :nombre, :categoria, :dotacion, :organizador, :foto)
            """.trimIndent()

            jdbcClient.sql(sql)
                .param("id", premio.id)
                .param("nombre", premio.nombre)
                .param("categoria", premio.categoria)
                .param("dotacion", premio.dotacion)
                .param("organizador", premio.organizador)
                .param("foto", premio.foto ?: "palma_oro.webp")
                .update()
        } else {
            val sql = """
                INSERT INTO premios (nombre, categoria, dotacion, organizador, foto)
                VALUES (:nombre, :categoria, :dotacion, :organizador, :foto)
            """.trimIndent()

            jdbcClient.sql(sql)
                .param("nombre", premio.nombre)
                .param("categoria", premio.categoria)
                .param("dotacion", premio.dotacion)
                .param("organizador", premio.organizador)
                .param("foto", premio.foto ?: "palma_oro.webp")
                .update()
        }
    }

    fun actualizar(premio: Premio): Int {
        val sql = """
            UPDATE premios
            SET nombre = :nombre,
                categoria = :categoria,
                dotacion = :dotacion,
                organizador = :organizador,
                foto = :foto
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("id", premio.id)
            .param("nombre", premio.nombre)
            .param("categoria", premio.categoria)
            .param("dotacion", premio.dotacion)
            .param("organizador", premio.organizador)
            .param("foto", premio.foto ?: "palma_oro.webp")
            .update()
    }

    fun borrarPorId(id: Int): Int {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios WHERE id_premio = :id").param("id", id).update()

        val sql = "DELETE FROM premios WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }

    fun borrarTodoLimpio(): Int {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios").update()
        val filas = jdbcClient.sql("DELETE FROM premios").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'premios'").update()
        return filas
    }
}