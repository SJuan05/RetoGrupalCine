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

    fun leerRelaciones(): MutableList<FestivalGenero?> {
        val sql = """
            SELECT fg.id_festival AS festival_id,
                   f.nombre AS nombre_festival,
                   fg.id_genero AS genero_id,
                   g.nombre AS nombre_genero,
                   COALESCE(fg.peso_programacion, 0.0) AS peso_programacion
            FROM festivales_generos fg
            INNER JOIN festivales f ON fg.id_festival = f.id
            INNER JOIN generos g ON fg.id_genero = g.id
            ORDER BY f.nombre, g.nombre
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(FestivalGenero::class.java)
            .list()
            .toMutableList()
    }

    fun leerGenerosSelect() =
    jdbcClient.sql("SELECT id, nombre FROM generos ORDER BY nombre")
    .query()
    .listOfRows()

    fun buscarPorID(festivalId: Int, generoId: Int): FestivalGenero? {
        val sql = """
            SELECT fg.id_festival AS festival_id,
                   f.nombre AS nombre_festival,
                   fg.id_genero AS genero_id,
                   g.nombre AS nombre_genero,
                   COALESCE(fg.peso_programacion, 0.0) AS peso_programacion
            FROM festivales_generos fg
            INNER JOIN festivales f ON fg.id_festival = f.id
            INNER JOIN generos g ON fg.id_genero = g.id
            WHERE fg.id_festival = :festivalId AND fg.id_genero = :generoId
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", festivalId)
            .param("generoId", generoId)
            .query(FestivalGenero::class.java)
            .optional()
            .orElse(null)
    }

    fun crear(relacion: FestivalGenero): Int {
        val sql = """
            INSERT INTO festivales_generos (id_festival, id_genero, peso_programacion)
            VALUES (:festivalId, :generoId, :pesoProgramacion)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", relacion.festivalId)
            .param("generoId", relacion.generoId)
            .param("pesoProgramacion", relacion.pesoProgramacion)
            .update()
    }

    fun actualizar(relacion: FestivalGenero): Int {
        val sql = """
            UPDATE festivales_generos
            SET peso_programacion = :pesoProgramacion
            WHERE id_festival = :festivalId AND id_genero = :generoId
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", relacion.festivalId)
            .param("generoId", relacion.generoId)
            .param("pesoProgramacion", relacion.pesoProgramacion)
            .update()
    }

    fun borrarPorId(festivalId: Int, generoId: Int): Int {
        val sql = "DELETE FROM festivales_generos WHERE id_festival = :festivalId AND id_genero = :generoId"
        return jdbcClient.sql(sql)
            .param("festivalId", festivalId)
            .param("generoId", generoId)
            .update()
    }
}