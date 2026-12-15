/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.repository

import com.example.reto2Cine.manel.model.ActorPersonaje
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ActorPersonajeRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<ActorPersonaje> =
        jdbcClient.sql("""
            SELECT ap.actor_id, a.nombre AS nombre_actor,
                   ap.personaje_id, p.nombre AS nombre_personaje,
                   COALESCE(ap.anyo, 2026) AS anyo
            FROM actores_personajes ap
            INNER JOIN actores a ON ap.actor_id = a.actor_id
            INNER JOIN personajes p ON ap.personaje_id = p.personaje_id
            ORDER BY a.nombre, p.nombre
        """.trimIndent())
            .query { rs, _ ->
                ActorPersonaje(
                    actorId = rs.getInt("actor_id"),
                    personajeId = rs.getInt("personaje_id"),
                    anyo = rs.getInt("anyo"),
                    nombreActor = rs.getString("nombre_actor"),
                    nombrePersonaje = rs.getString("nombre_personaje")
                )
            }.list()

    fun findById(actorId: Int, personajeId: Int): ActorPersonaje? =
        jdbcClient.sql("""
            SELECT ap.actor_id, a.nombre AS nombre_actor,
                   ap.personaje_id, p.nombre AS nombre_personaje,
                   COALESCE(ap.anyo, 2026) AS anyo
            FROM actores_personajes ap
            INNER JOIN actores a ON ap.actor_id = a.actor_id
            INNER JOIN personajes p ON ap.personaje_id = p.personaje_id
            WHERE ap.actor_id = :actorId AND ap.personaje_id = :personajeId
        """.trimIndent())
            .param("actorId", actorId)
            .param("personajeId", personajeId)
            .query { rs, _ ->
                ActorPersonaje(
                    actorId = rs.getInt("actor_id"),
                    personajeId = rs.getInt("personaje_id"),
                    anyo = rs.getInt("anyo"),
                    nombreActor = rs.getString("nombre_actor"),
                    nombrePersonaje = rs.getString("nombre_personaje")
                )
            }.optional().orElse(null)

    fun save(rel: ActorPersonaje) {
        jdbcClient.sql("""
            INSERT INTO actores_personajes (actor_id, personaje_id, anyo)
            VALUES (:actorId, :personajeId, :anyo)
        """.trimIndent())
            .param("actorId", rel.actorId)
            .param("personajeId", rel.personajeId)
            .param("anyo", rel.anyo)
            .update()
    }

    fun updateAtributo(rel: ActorPersonaje) {
        jdbcClient.sql("""
            UPDATE actores_personajes
            SET anyo = :anyo
            WHERE actor_id = :actorId AND personaje_id = :personajeId
        """.trimIndent())
            .param("actorId", rel.actorId)
            .param("personajeId", rel.personajeId)
            .param("anyo", rel.anyo)
            .update()
    }

    fun delete(actorId: Int, personajeId: Int) {
        jdbcClient.sql("DELETE FROM actores_personajes WHERE actor_id = :actorId AND personaje_id = :personajeId")
            .param("actorId", actorId)
            .param("personajeId", personajeId)
            .update()
    }
}
