/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.repository

import com.example.reto2Cine.julio.model.FestivalPremio
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class FestivalPremioRepository(private val jdbcClient: JdbcClient) {

    fun leerRelaciones(): MutableList<FestivalPremio?> {
        val sql = """
            SELECT fp.id_festival AS festival_id,
                   f.nombre AS nombre_festival,
                   fp.id_premio AS premio_id,
                   p.nombre AS nombre_premio,
                   COALESCE(fp.anio_concesion, 2026) AS anio_concesion
            FROM festivales_premios fp
            INNER JOIN festivales f ON fp.id_festival = f.id
            INNER JOIN premios p ON fp.id_premio = p.id
            ORDER BY f.nombre, p.nombre
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(FestivalPremio::class.java)
            .list()
            .toMutableList()
    }

    fun buscarPorID(festivalId: Int, premioId: Int): FestivalPremio? {
        val sql = """
            SELECT fp.id_festival AS festival_id,
                   f.nombre AS nombre_festival,
                   fp.id_premio AS premio_id,
                   p.nombre AS nombre_premio,
                   COALESCE(fp.anio_concesion, 2026) AS anio_concesion
            FROM festivales_premios fp
            INNER JOIN festivales f ON fp.id_festival = f.id
            INNER JOIN premios p ON fp.id_premio = p.id
            WHERE fp.id_festival = :festivalId AND fp.id_premio = :premioId
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", festivalId)
            .param("premioId", premioId)
            .query(FestivalPremio::class.java)
            .optional()
            .orElse(null)
    }

    fun crear(relacion: FestivalPremio): Int {
        val sql = """
            INSERT INTO festivales_premios (id_festival, id_premio, anio_concesion)
            VALUES (:festivalId, :premioId, :anioConcesion)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", relacion.festivalId)
            .param("premioId", relacion.premioId)
            .param("anioConcesion", relacion.anioConcesion)
            .update()
    }

    fun actualizar(relacion: FestivalPremio): Int {
        val sql = """
            UPDATE festivales_premios
            SET anio_concesion = :anioConcesion
            WHERE id_festival = :festivalId AND id_premio = :premioId
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", relacion.festivalId)
            .param("premioId", relacion.premioId)
            .param("anioConcesion", relacion.anioConcesion)
            .update()
    }

    fun borrarPorId(festivalId: Int, premioId: Int): Int {
        val sql = "DELETE FROM festivales_premios WHERE id_festival = :festivalId AND id_premio = :premioId"
        return jdbcClient.sql(sql)
            .param("festivalId", festivalId)
            .param("premioId", premioId)
            .update()
    }
}