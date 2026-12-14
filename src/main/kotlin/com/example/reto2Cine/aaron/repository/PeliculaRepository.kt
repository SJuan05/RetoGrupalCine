/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.repository

import com.example.reto2Cine.aaron.model.Pelicula
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class PeliculaRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<Pelicula> =
        jdbcClient.sql("SELECT id, titulo, director, duracion, puntuacion, COALESCE(foto, 'img.png') AS foto FROM peliculas ORDER BY id")
            .query { rs, _ ->
                Pelicula(
                    id = rs.getInt("id"),
                    titulo = rs.getString("titulo"),
                    director = rs.getString("director") ?: "",
                    duracion = rs.getInt("duracion"),
                    puntuacion = rs.getDouble("puntuacion"),
                    foto = rs.getString("foto")
                )
            }.list()

    fun findById(id: Int): Pelicula? =
        jdbcClient.sql("SELECT id, titulo, director, duracion, puntuacion, COALESCE(foto, 'img.png') AS foto FROM peliculas WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Pelicula(
                    id = rs.getInt("id"),
                    titulo = rs.getString("titulo"),
                    director = rs.getString("director") ?: "",
                    duracion = rs.getInt("duracion"),
                    puntuacion = rs.getDouble("puntuacion"),
                    foto = rs.getString("foto")
                )
            }.optional().orElse(null)

    fun save(pelicula: Pelicula) {
        if (pelicula.id != null) {
            jdbcClient.sql("""
                INSERT INTO peliculas (id, titulo, director, duracion, puntuacion, foto)
                VALUES (:id, :titulo, :director, :duracion, :puntuacion, :foto)
            """.trimIndent())
                .param("id", pelicula.id)
                .param("titulo", pelicula.titulo)
                .param("director", pelicula.director)
                .param("duracion", pelicula.duracion)
                .param("puntuacion", pelicula.puntuacion)
                .param("foto", pelicula.foto)
                .update()
        } else {
            jdbcClient.sql("""
                INSERT INTO peliculas (titulo, director, duracion, puntuacion, foto)
                VALUES (:titulo, :director, :duracion, :puntuacion, :foto)
            """.trimIndent())
                .param("titulo", pelicula.titulo)
                .param("director", pelicula.director)
                .param("duracion", pelicula.duracion)
                .param("puntuacion", pelicula.puntuacion)
                .param("foto", pelicula.foto)
                .update()
        }
    }

    fun update(pelicula: Pelicula) {
        jdbcClient.sql("""
            UPDATE peliculas
            SET titulo = :titulo,
                director = :director,
                duracion = :duracion,
                puntuacion = :puntuacion,
                foto = :foto
            WHERE id = :id
        """.trimIndent())
            .param("id", pelicula.id)
            .param("titulo", pelicula.titulo)
            .param("director", pelicula.director)
            .param("duracion", pelicula.duracion)
            .param("puntuacion", pelicula.puntuacion)
            .param("foto", pelicula.foto)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM peliculas_generos WHERE pelicula_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM peliculas_personajes WHERE pelicula_id = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM peliculas WHERE id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM peliculas_generos").update()
        jdbcClient.sql("DELETE FROM peliculas_personajes").update()
        jdbcClient.sql("DELETE FROM peliculas").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'peliculas'").update()
    }

    fun obtenerDatosInformeCruzado(): List<Map<String, Any?>> =
    jdbcClient.sql("""
            SELECT p.id,
                   p.titulo,
                   COALESCE(p.director, '-') AS director,
                   COALESCE(p.duracion, 0) AS duracion,
                   COALESCE(p.puntuacion, 0.0) AS puntuacion,
                   COALESCE(p.foto, 'img.png') AS foto,
                   COALESCE(
                       (SELECT GROUP_CONCAT(
                           g.nombre || ' [Popularidad: ' || COALESCE(g.popularidad, 0) || '%]' ||
                           CASE WHEN pg.es_principal = 1 THEN ' (Principal)' ELSE '' END, ', '
                        )
                        FROM peliculas_generos pg
                        INNER JOIN generos g ON pg.genero_id = g.id
                        WHERE pg.pelicula_id = p.id),
                       'Sin género'
                   ) AS generos,
                   COALESCE(
                       (SELECT GROUP_CONCAT(pj.nombre || ' [' || COALESCE(pp.papel_actor, '-') || ']', ', ')
                        FROM peliculas_personajes pp
                        INNER JOIN personajes pj ON pp.personaje_id = pj.personaje_id
                        WHERE pp.pelicula_id = p.id),
                       'Sin personajes'
                   ) AS personajes
            FROM peliculas p
            ORDER BY p.id
        """.trimIndent()).query().listOfRows()
}