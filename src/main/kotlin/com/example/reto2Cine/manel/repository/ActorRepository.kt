/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.repository

import com.example.reto2Cine.manel.model.Actor
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ActorRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<Actor> =
        jdbcClient.sql("SELECT actor_id, nombre, nacionalidad, edad, foto, COALESCE(cache, 0.0) AS cache FROM actores ORDER BY actor_id")
            .query { rs, _ ->
                Actor(
                    id = rs.getInt("actor_id"),
                    nombre = rs.getString("nombre") ?: "",
                    nacionalidad = rs.getString("nacionalidad") ?: "",
                    edad = rs.getInt("edad"),
                    foto = rs.getString("foto") ?: "",
                    cache = rs.getDouble("cache")
                )
            }.list()

    fun findById(id: Int): Actor? =
        jdbcClient.sql("SELECT actor_id, nombre, nacionalidad, edad, foto, COALESCE(cache, 0.0) AS cache FROM actores WHERE actor_id = :id")
            .param("id", id)
            .query { rs, _ ->
                Actor(
                    id = rs.getInt("actor_id"),
                    nombre = rs.getString("nombre") ?: "",
                    nacionalidad = rs.getString("nacionalidad") ?: "",
                    edad = rs.getInt("edad"),
                    foto = rs.getString("foto") ?: "",
                    cache = rs.getDouble("cache")
                )
            }.optional().orElse(null)

    fun save(actor: Actor) {
        if (actor.id != null) {
            jdbcClient.sql("""
                INSERT INTO actores (actor_id, nombre, nacionalidad, edad, foto, cache)
                VALUES (:id, :nombre, :nacionalidad, :edad, :foto, :cache)
            """.trimIndent())
                .param("id", actor.id)
                .param("nombre", actor.nombre)
                .param("nacionalidad", actor.nacionalidad)
                .param("edad", actor.edad)
                .param("foto", actor.foto)
                .param("cache", actor.cache)
                .update()
        } else {
            jdbcClient.sql("""
                INSERT INTO actores (nombre, nacionalidad, edad, foto, cache)
                VALUES (:nombre, :nacionalidad, :edad, :foto, :cache)
            """.trimIndent())
                .param("nombre", actor.nombre)
                .param("nacionalidad", actor.nacionalidad)
                .param("edad", actor.edad)
                .param("foto", actor.foto)
                .param("cache", actor.cache)
                .update()
        }
    }

    fun update(actor: Actor) {
        jdbcClient.sql("""
            UPDATE actores
            SET nombre = :nombre,
                nacionalidad = :nacionalidad,
                edad = :edad,
                foto = :foto,
                cache = :cache
            WHERE actor_id = :id
        """.trimIndent())
            .param("id", actor.id)
            .param("nombre", actor.nombre)
            .param("nacionalidad", actor.nacionalidad)
            .param("edad", actor.edad)
            .param("foto", actor.foto)
            .param("cache", actor.cache)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM actores_personajes WHERE actor_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM actores_premios WHERE actor_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM actores WHERE actor_id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM actores_personajes").update()
        jdbcClient.sql("DELETE FROM actores_premios").update()
        jdbcClient.sql("DELETE FROM actores").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'actores'").update()
    }

    fun obtenerDatosInformeCruzado(): List<Map<String, Any?>> =
        jdbcClient.sql("""
            SELECT a.actor_id AS id,
                   a.nombre,
                   a.nacionalidad,
                   a.edad,
                   COALESCE(a.cache, 0.0) AS cache,
                   COALESCE(a.foto, 'img.png') AS foto,
                   COALESCE(
                       (SELECT GROUP_CONCAT(
                           p.nombre || ' [' || COALESCE(ap.anyo, 0) || ']', ', '
                        )
                        FROM actores_personajes ap
                        INNER JOIN personajes p ON ap.personaje_id = p.personaje_id
                        WHERE ap.actor_id = a.actor_id),
                       'Sin personajes'
                   ) AS personajes,
                   COALESCE(
                       (SELECT GROUP_CONCAT(
                           pr.nombre || ' (' || pr.categoria || ') [Cant: ' || apr.cantidad || ']', ', '
                        )
                        FROM actores_premios apr
                        INNER JOIN premios pr ON apr.premio_id = pr.id
                        WHERE apr.actor_id = a.actor_id),
                       'Sin premios'
                   ) AS premios
            FROM actores a
            ORDER BY a.actor_id
        """.trimIndent()).query().listOfRows()
}
