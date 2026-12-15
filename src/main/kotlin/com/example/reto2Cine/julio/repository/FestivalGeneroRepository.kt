/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.repository

import com.example.reto2Cine.julio.model.FestivalGenero
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class FestivalGeneroRepository(private val jdbcClient: JdbcClient) {

    data class GeneroOpcion(val id: Int, val nombre: String)

    fun listarGeneros(): List<GeneroOpcion> {
        val sql = "SELECT id, nombre FROM generos ORDER BY nombre ASC"
        return jdbcClient.sql(sql)
            .query { rs, _ -> GeneroOpcion(rs.getInt("id"), rs.getString("nombre") ?: "") }
            .list()
    }

    fun findAll(): List<FestivalGenero> =
        jdbcClient.sql("""
            SELECT fg.id_festival, f.nombre AS nombre_festival,
                   fg.id_genero, g.nombre AS nombre_genero,
                   COALESCE(fg.peso_programacion, 0.0) AS peso_programacion
            FROM festivales_generos fg
            INNER JOIN festivales f ON fg.id_festival = f.id
            INNER JOIN generos g ON fg.id_genero = g.id
            ORDER BY f.nombre, g.nombre
        """.trimIndent())
            .query { rs, _ ->
                FestivalGenero(
                    festivalId = rs.getInt("id_festival"),
                    generoId = rs.getInt("id_genero"),
                    pesoProgramacion = rs.getDouble("peso_programacion"),
                    nombreFestival = rs.getString("nombre_festival"),
                    nombreGenero = rs.getString("nombre_genero")
                )
            }.list()

    fun findById(festivalId: Int, generoId: Int): FestivalGenero? =
        jdbcClient.sql("""
            SELECT fg.id_festival, f.nombre AS nombre_festival,
                   fg.id_genero, g.nombre AS nombre_genero,
                   COALESCE(fg.peso_programacion, 0.0) AS peso_programacion
            FROM festivales_generos fg
            INNER JOIN festivales f ON fg.id_festival = f.id
            INNER JOIN generos g ON fg.id_genero = g.id
            WHERE fg.id_festival = :festivalId AND fg.id_genero = :generoId
        """.trimIndent())
            .param("festivalId", festivalId)
            .param("generoId", generoId)
            .query { rs, _ ->
                FestivalGenero(
                    festivalId = rs.getInt("id_festival"),
                    generoId = rs.getInt("id_genero"),
                    pesoProgramacion = rs.getDouble("peso_programacion"),
                    nombreFestival = rs.getString("nombre_festival"),
                    nombreGenero = rs.getString("nombre_genero")
                )
            }.optional().orElse(null)

    fun save(rel: FestivalGenero) {
        jdbcClient.sql("""
            INSERT INTO festivales_generos (id_festival, id_genero, peso_programacion)
            VALUES (:festivalId, :generoId, :pesoProgramacion)
        """.trimIndent())
            .param("festivalId", rel.festivalId)
            .param("generoId", rel.generoId)
            .param("pesoProgramacion", rel.pesoProgramacion)
            .update()
    }

    fun updateAtributo(rel: FestivalGenero) {
        jdbcClient.sql("""
            UPDATE festivales_generos
            SET peso_programacion = :pesoProgramacion
            WHERE id_festival = :festivalId AND id_genero = :generoId
        """.trimIndent())
            .param("festivalId", rel.festivalId)
            .param("generoId", rel.generoId)
            .param("pesoProgramacion", rel.pesoProgramacion)
            .update()
    }

    fun delete(festivalId: Int, generoId: Int) {
        jdbcClient.sql("DELETE FROM festivales_generos WHERE id_festival = :festivalId AND id_genero = :generoId")
            .param("festivalId", festivalId)
            .param("generoId", generoId)
            .update()
    }
}
