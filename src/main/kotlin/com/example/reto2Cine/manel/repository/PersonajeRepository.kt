/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.repository

import com.example.reto2Cine.manel.model.Personaje
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class PersonajeRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<Personaje> =
        jdbcClient.sql("SELECT personaje_id, nombre, rol, lineas_guion, foto, minutos_en_pantalla FROM personajes ORDER BY personaje_id")
            .query { rs, _ ->
                Personaje(
                    id = rs.getInt("personaje_id"),
                    nombre = rs.getString("nombre") ?: "",
                    rol = rs.getString("rol") ?: "",
                    lineasGuion = rs.getInt("lineas_guion"),
                    foto = rs.getString("foto") ?: "",
                    minutosPantalla = rs.getInt("minutos_en_pantalla")
                )
            }.list()

    fun findById(id: Int): Personaje? =
        jdbcClient.sql("SELECT personaje_id, nombre, rol, lineas_guion, foto, minutos_en_pantalla FROM personajes WHERE personaje_id = :id")
            .param("id", id)
            .query { rs, _ ->
                Personaje(
                    id = rs.getInt("personaje_id"),
                    nombre = rs.getString("nombre") ?: "",
                    rol = rs.getString("rol") ?: "",
                    lineasGuion = rs.getInt("lineas_guion"),
                    foto = rs.getString("foto") ?: "",
                    minutosPantalla = rs.getInt("minutos_en_pantalla")
                )
            }.optional().orElse(null)

    fun save(personaje: Personaje) {
        if (personaje.id != null) {
            jdbcClient.sql("""
                INSERT INTO personajes (personaje_id, nombre, rol, lineas_guion, foto, minutos_en_pantalla)
                VALUES (:id, :nombre, :rol, :lineasGuion, :foto, :minutosPantalla)
            """.trimIndent())
                .param("id", personaje.id)
                .param("nombre", personaje.nombre)
                .param("rol", personaje.rol)
                .param("lineasGuion", personaje.lineasGuion)
                .param("foto", personaje.foto)
                .param("minutosPantalla", personaje.minutosPantalla)
                .update()
        } else {
            jdbcClient.sql("""
                INSERT INTO personajes (nombre, rol, lineas_guion, foto, minutos_en_pantalla)
                VALUES (:nombre, :rol, :lineasGuion, :foto, :minutosPantalla)
            """.trimIndent())
                .param("nombre", personaje.nombre)
                .param("rol", personaje.rol)
                .param("lineasGuion", personaje.lineasGuion)
                .param("foto", personaje.foto)
                .param("minutosPantalla", personaje.minutosPantalla)
                .update()
        }
    }

    fun update(personaje: Personaje) {
        jdbcClient.sql("""
            UPDATE personajes
            SET nombre = :nombre,
                rol = :rol,
                lineas_guion = :lineasGuion,
                foto = :foto,
                minutos_en_pantalla = :minutosPantalla
            WHERE personaje_id = :id
        """.trimIndent())
            .param("id", personaje.id)
            .param("nombre", personaje.nombre)
            .param("rol", personaje.rol)
            .param("lineasGuion", personaje.lineasGuion)
            .param("foto", personaje.foto)
            .param("minutosPantalla", personaje.minutosPantalla)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM actores_personajes WHERE personaje_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM peliculas_personajes WHERE personaje_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM personajes WHERE personaje_id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM actores_personajes").update()
        jdbcClient.sql("DELETE FROM peliculas_personajes").update()
        jdbcClient.sql("DELETE FROM personajes").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'personajes'").update()
    }
}
