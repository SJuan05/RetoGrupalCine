/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.repository

import com.example.reto2Cine.aaron.model.Genero
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class GeneroRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<Genero> =
        jdbcClient.sql("SELECT id, nombre, descripcion, COALESCE(popularidad, 50) AS popularidad, COALESCE(foto, 'palma_oro.webp') AS foto FROM generos ORDER BY id")
            .query { rs, _ ->
                Genero(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre"),
                    descripcion = rs.getString("descripcion") ?: "",
                    popularidad = rs.getInt("popularidad"),
                    foto = rs.getString("foto")
                )
            }.list()

    fun findById(id: Int): Genero? =
        jdbcClient.sql("SELECT id, nombre, descripcion, COALESCE(popularidad, 50) AS popularidad, COALESCE(foto, 'palma_oro.webp') AS foto FROM generos WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Genero(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre"),
                    descripcion = rs.getString("descripcion") ?: "",
                    popularidad = rs.getInt("popularidad"),
                    foto = rs.getString("foto")
                )
            }.optional().orElse(null)

    fun save(genero: Genero) {
        if (genero.id != null) {
            jdbcClient.sql("INSERT INTO generos (id, nombre, descripcion, popularidad, foto) VALUES (:id, :nombre, :descripcion, :popularidad, :foto)")
                .param("id", genero.id)
                .param("nombre", genero.nombre)
                .param("descripcion", genero.descripcion)
                .param("popularidad", genero.popularidad)
                .param("foto", genero.foto)
                .update()
        } else {
            jdbcClient.sql("INSERT INTO generos (nombre, descripcion, popularidad, foto) VALUES (:nombre, :descripcion, :popularidad, :foto)")
                .param("nombre", genero.nombre)
                .param("descripcion", genero.descripcion)
                .param("popularidad", genero.popularidad)
                .param("foto", genero.foto)
                .update()
        }
    }

    fun update(genero: Genero) {
        jdbcClient.sql("UPDATE generos SET nombre = :nombre, descripcion = :descripcion, popularidad = :popularidad, foto = :foto WHERE id = :id")
            .param("id", genero.id)
            .param("nombre", genero.nombre)
            .param("descripcion", genero.descripcion)
            .param("popularidad", genero.popularidad)
            .param("foto", genero.foto)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM peliculas_generos WHERE genero_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM festivales_generos WHERE id_genero = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM generos WHERE id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM peliculas_generos").update()
        jdbcClient.sql("DELETE FROM festivales_generos").update()
        jdbcClient.sql("DELETE FROM generos").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'generos'").update()
    }
}