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

    fun findAll(): List<Premio> =
        jdbcClient.sql("SELECT id, nombre, categoria, COALESCE(dotacion, 0.0) AS dotacion, organizador, COALESCE(foto, 'palma_oro.webp') AS foto FROM premios ORDER BY id")
            .query { rs, _ ->
                Premio(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre") ?: "",
                    categoria = rs.getString("categoria") ?: "",
                    dotacion = rs.getDouble("dotacion"),
                    organizador = rs.getString("organizador") ?: "",
                    foto = rs.getString("foto") ?: ""
                )
            }.list()

    fun findById(id: Int): Premio? =
        jdbcClient.sql("SELECT id, nombre, categoria, COALESCE(dotacion, 0.0) AS dotacion, organizador, COALESCE(foto, 'palma_oro.webp') AS foto FROM premios WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Premio(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre") ?: "",
                    categoria = rs.getString("categoria") ?: "",
                    dotacion = rs.getDouble("dotacion"),
                    organizador = rs.getString("organizador") ?: "",
                    foto = rs.getString("foto") ?: ""
                )
            }.optional().orElse(null)

    fun save(premio: Premio) {
        if (premio.id != null) {
            jdbcClient.sql("""
                INSERT INTO premios (id, nombre, categoria, dotacion, organizador, foto)
                VALUES (:id, :nombre, :categoria, :dotacion, :organizador, :foto)
            """.trimIndent())
                .param("id", premio.id)
                .param("nombre", premio.nombre)
                .param("categoria", premio.categoria)
                .param("dotacion", premio.dotacion)
                .param("organizador", premio.organizador)
                .param("foto", premio.foto)
                .update()
        } else {
            jdbcClient.sql("""
                INSERT INTO premios (nombre, categoria, dotacion, organizador, foto)
                VALUES (:nombre, :categoria, :dotacion, :organizador, :foto)
            """.trimIndent())
                .param("nombre", premio.nombre)
                .param("categoria", premio.categoria)
                .param("dotacion", premio.dotacion)
                .param("organizador", premio.organizador)
                .param("foto", premio.foto)
                .update()
        }
    }

    fun update(premio: Premio) {
        jdbcClient.sql("""
            UPDATE premios
            SET nombre = :nombre,
                categoria = :categoria,
                dotacion = :dotacion,
                organizador = :organizador,
                foto = :foto
            WHERE id = :id
        """.trimIndent())
            .param("id", premio.id)
            .param("nombre", premio.nombre)
            .param("categoria", premio.categoria)
            .param("dotacion", premio.dotacion)
            .param("organizador", premio.organizador)
            .param("foto", premio.foto)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios WHERE id_premio = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM premios WHERE id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios").update()
        jdbcClient.sql("DELETE FROM premios").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'premios'").update()
    }
}
