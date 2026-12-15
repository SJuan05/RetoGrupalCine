/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.repository

import com.example.reto2Cine.manel.model.ActorPremio
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ActorPremioRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<ActorPremio> =
        jdbcClient.sql("""
            SELECT apr.actor_id, a.nombre AS nombre_actor,
                   apr.premio_id, pr.nombre AS nombre_premio,
                   COALESCE(apr.cantidad, 1) AS cantidad
            FROM actores_premios apr
            INNER JOIN actores a ON apr.actor_id = a.actor_id
            INNER JOIN premios pr ON apr.premio_id = pr.id
            ORDER BY a.nombre, pr.nombre
        """.trimIndent())
            .query { rs, _ ->
                ActorPremio(
                    actorId = rs.getInt("actor_id"),
                    premioId = rs.getInt("premio_id"),
                    cantidad = rs.getInt("cantidad"),
                    nombreActor = rs.getString("nombre_actor"),
                    nombrePremio = rs.getString("nombre_premio")
                )
            }.list()

    fun findById(actorId: Int, premioId: Int): ActorPremio? =
        jdbcClient.sql("""
            SELECT apr.actor_id, a.nombre AS nombre_actor,
                   apr.premio_id, pr.nombre AS nombre_premio,
                   COALESCE(apr.cantidad, 1) AS cantidad
            FROM actores_premios apr
            INNER JOIN actores a ON apr.actor_id = a.actor_id
            INNER JOIN premios pr ON apr.premio_id = pr.id
            WHERE apr.actor_id = :actorId AND apr.premio_id = :premioId
        """.trimIndent())
            .param("actorId", actorId)
            .param("premioId", premioId)
            .query { rs, _ ->
                ActorPremio(
                    actorId = rs.getInt("actor_id"),
                    premioId = rs.getInt("premio_id"),
                    cantidad = rs.getInt("cantidad"),
                    nombreActor = rs.getString("nombre_actor"),
                    nombrePremio = rs.getString("nombre_premio")
                )
            }.optional().orElse(null)

    fun save(rel: ActorPremio) {
        jdbcClient.sql("""
            INSERT INTO actores_premios (actor_id, premio_id, cantidad)
            VALUES (:actorId, :premioId, :cantidad)
        """.trimIndent())
            .param("actorId", rel.actorId)
            .param("premioId", rel.premioId)
            .param("cantidad", rel.cantidad)
            .update()
    }

    fun updateAtributo(rel: ActorPremio) {
        jdbcClient.sql("""
            UPDATE actores_premios
            SET cantidad = :cantidad
            WHERE actor_id = :actorId AND premio_id = :premioId
        """.trimIndent())
            .param("actorId", rel.actorId)
            .param("premioId", rel.premioId)
            .param("cantidad", rel.cantidad)
            .update()
    }

    fun delete(actorId: Int, premioId: Int) {
        jdbcClient.sql("DELETE FROM actores_premios WHERE actor_id = :actorId AND premio_id = :premioId")
            .param("actorId", actorId)
            .param("premioId", premioId)
            .update()
    }
}
