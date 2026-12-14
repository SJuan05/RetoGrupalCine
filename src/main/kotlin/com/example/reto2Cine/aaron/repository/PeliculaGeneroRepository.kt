/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.repository

import com.example.reto2Cine.aaron.model.PeliculaGenero
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class PeliculaGeneroRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<PeliculaGenero> =
        jdbcClient.sql("""
            SELECT pg.pelicula_id, p.titulo AS titulo_pelicula,
                   pg.genero_id, g.nombre AS nombre_genero,
                   pg.es_principal
            FROM peliculas_generos pg
            INNER JOIN peliculas p ON pg.pelicula_id = p.id
            INNER JOIN generos g ON pg.genero_id = g.id
            ORDER BY p.titulo, g.nombre
        """.trimIndent())
            .query { rs, _ ->
                PeliculaGenero(
                    peliculaId = rs.getInt("pelicula_id"),
                    generoId = rs.getInt("genero_id"),
                    esPrincipal = rs.getInt("es_principal"),
                    tituloPelicula = rs.getString("titulo_pelicula"),
                    nombreGenero = rs.getString("nombre_genero")
                )
            }.list()

    fun findById(peliculaId: Int, generoId: Int): PeliculaGenero? =
        jdbcClient.sql("""
            SELECT pg.pelicula_id, p.titulo AS titulo_pelicula,
                   pg.genero_id, g.nombre AS nombre_genero,
                   pg.es_principal
            FROM peliculas_generos pg
            INNER JOIN peliculas p ON pg.pelicula_id = p.id
            INNER JOIN generos g ON pg.genero_id = g.id
            WHERE pg.pelicula_id = :peliculaId AND pg.genero_id = :generoId
        """.trimIndent())
            .param("peliculaId", peliculaId)
            .param("generoId", generoId)
            .query { rs, _ ->
                PeliculaGenero(
                    peliculaId = rs.getInt("pelicula_id"),
                    generoId = rs.getInt("genero_id"),
                    esPrincipal = rs.getInt("es_principal"),
                    tituloPelicula = rs.getString("titulo_pelicula"),
                    nombreGenero = rs.getString("nombre_genero")
                )
            }.optional().orElse(null)

    fun save(rel: PeliculaGenero) {
        jdbcClient.sql("""
            INSERT INTO peliculas_generos (pelicula_id, genero_id, es_principal)
            VALUES (:peliculaId, :generoId, :esPrincipal)
        """.trimIndent())
            .param("peliculaId", rel.peliculaId)
            .param("generoId", rel.generoId)
            .param("esPrincipal", rel.esPrincipal)
            .update()
    }

    fun updateAtributo(rel: PeliculaGenero) {
        jdbcClient.sql("""
            UPDATE peliculas_generos
            SET es_principal = :esPrincipal
            WHERE pelicula_id = :peliculaId AND genero_id = :generoId
        """.trimIndent())
            .param("peliculaId", rel.peliculaId)
            .param("generoId", rel.generoId)
            .param("esPrincipal", rel.esPrincipal)
            .update()
    }

    fun delete(peliculaId: Int, generoId: Int) {
        jdbcClient.sql("DELETE FROM peliculas_generos WHERE pelicula_id = :peliculaId AND genero_id = :generoId")
            .param("peliculaId", peliculaId)
            .param("generoId", generoId)
            .update()
    }
}