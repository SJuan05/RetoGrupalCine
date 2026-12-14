/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.repository

import com.example.reto2Cine.aaron.model.PeliculaPersonaje
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class PeliculaPersonajeRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<PeliculaPersonaje> =
        jdbcClient.sql("""
            SELECT pp.pelicula_id, p.titulo AS titulo_pelicula,
                   pp.personaje_id, pj.nombre AS nombre_personaje,
                   COALESCE(pp.papel_actor, '') AS papel_actor
            FROM peliculas_personajes pp
            INNER JOIN peliculas p ON pp.pelicula_id = p.id
            INNER JOIN personajes pj ON pp.personaje_id = pj.personaje_id
            ORDER BY p.titulo, pj.nombre
        """.trimIndent())
            .query { rs, _ ->
                PeliculaPersonaje(
                    peliculaId = rs.getInt("pelicula_id"),
                    personajeId = rs.getInt("personaje_id"),
                    papelActor = rs.getString("papel_actor"),
                    tituloPelicula = rs.getString("titulo_pelicula"),
                    nombrePersonaje = rs.getString("nombre_personaje")
                )
            }.list()

    fun findAllPersonajesSelect(): List<Map<String, Any?>> =
    jdbcClient.sql("SELECT personaje_id, nombre FROM personajes ORDER BY nombre")
    .query().listOfRows()

    fun findById(peliculaId: Int, personajeId: Int): PeliculaPersonaje? =
        jdbcClient.sql("""
            SELECT pp.pelicula_id, p.titulo AS titulo_pelicula,
                   pp.personaje_id, pj.nombre AS nombre_personaje,
                   COALESCE(pp.papel_actor, '') AS papel_actor
            FROM peliculas_personajes pp
            INNER JOIN peliculas p ON pp.pelicula_id = p.id
            INNER JOIN personajes pj ON pp.personaje_id = pj.personaje_id
            WHERE pp.pelicula_id = :peliculaId AND pp.personaje_id = :personajeId
        """.trimIndent())
            .param("peliculaId", peliculaId)
            .param("personajeId", personajeId)
            .query { rs, _ ->
                PeliculaPersonaje(
                    peliculaId = rs.getInt("pelicula_id"),
                    personajeId = rs.getInt("personaje_id"),
                    papelActor = rs.getString("papel_actor"),
                    tituloPelicula = rs.getString("titulo_pelicula"),
                    nombrePersonaje = rs.getString("nombre_personaje")
                )
            }.optional().orElse(null)

    fun save(rel: PeliculaPersonaje) {
        jdbcClient.sql("""
            INSERT INTO peliculas_personajes (pelicula_id, personaje_id, papel_actor)
            VALUES (:peliculaId, :personajeId, :papelActor)
        """.trimIndent())
            .param("peliculaId", rel.peliculaId)
            .param("personajeId", rel.personajeId)
            .param("papelActor", rel.papelActor)
            .update()
    }

    fun updateAtributo(rel: PeliculaPersonaje) {
        jdbcClient.sql("""
            UPDATE peliculas_personajes
            SET papel_actor = :papelActor
            WHERE pelicula_id = :peliculaId AND personaje_id = :personajeId
        """.trimIndent())
            .param("peliculaId", rel.peliculaId)
            .param("personajeId", rel.personajeId)
            .param("papelActor", rel.papelActor)
            .update()
    }

    fun delete(peliculaId: Int, personajeId: Int) {
        jdbcClient.sql("DELETE FROM peliculas_personajes WHERE pelicula_id = :peliculaId AND personaje_id = :personajeId")
            .param("peliculaId", peliculaId)
            .param("personajeId", personajeId)
            .update()
    }
}