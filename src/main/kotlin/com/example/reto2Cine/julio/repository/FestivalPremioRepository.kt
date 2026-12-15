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

    fun findAll(): List<FestivalPremio> =
        jdbcClient.sql("""
            SELECT fp.id_festival, f.nombre AS nombre_festival,
                   fp.id_premio, p.nombre AS nombre_premio,
                   COALESCE(fp.anio_concesion, 2026) AS anio_concesion
            FROM festivales_premios fp
            INNER JOIN festivales f ON fp.id_festival = f.id
            INNER JOIN premios p ON fp.id_premio = p.id
            ORDER BY f.nombre, p.nombre
        """.trimIndent())
            .query { rs, _ ->
                FestivalPremio(
                    festivalId = rs.getInt("id_festival"),
                    premioId = rs.getInt("id_premio"),
                    anioConcesion = rs.getInt("anio_concesion"),
                    nombreFestival = rs.getString("nombre_festival"),
                    nombrePremio = rs.getString("nombre_premio")
                )
            }.list()

    fun findById(festivalId: Int, premioId: Int): FestivalPremio? =
        jdbcClient.sql("""
            SELECT fp.id_festival, f.nombre AS nombre_festival,
                   fp.id_premio, p.nombre AS nombre_premio,
                   COALESCE(fp.anio_concesion, 2026) AS anio_concesion
            FROM festivales_premios fp
            INNER JOIN festivales f ON fp.id_festival = f.id
            INNER JOIN premios p ON fp.id_premio = p.id
            WHERE fp.id_festival = :festivalId AND fp.id_premio = :premioId
        """.trimIndent())
            .param("festivalId", festivalId)
            .param("premioId", premioId)
            .query { rs, _ ->
                FestivalPremio(
                    festivalId = rs.getInt("id_festival"),
                    premioId = rs.getInt("id_premio"),
                    anioConcesion = rs.getInt("anio_concesion"),
                    nombreFestival = rs.getString("nombre_festival"),
                    nombrePremio = rs.getString("nombre_premio")
                )
            }.optional().orElse(null)

    fun save(rel: FestivalPremio) {
        jdbcClient.sql("""
            INSERT INTO festivales_premios (id_festival, id_premio, anio_concesion)
            VALUES (:festivalId, :premioId, :anioConcesion)
        """.trimIndent())
            .param("festivalId", rel.festivalId)
            .param("premioId", rel.premioId)
            .param("anioConcesion", rel.anioConcesion)
            .update()
    }

    fun updateAtributo(rel: FestivalPremio) {
        jdbcClient.sql("""
            UPDATE festivales_premios
            SET anio_concesion = :anioConcesion
            WHERE id_festival = :festivalId AND id_premio = :premioId
        """.trimIndent())
            .param("festivalId", rel.festivalId)
            .param("premioId", rel.premioId)
            .param("anioConcesion", rel.anioConcesion)
            .update()
    }

    fun delete(festivalId: Int, premioId: Int) {
        jdbcClient.sql("DELETE FROM festivales_premios WHERE id_festival = :festivalId AND id_premio = :premioId")
            .param("festivalId", festivalId)
            .param("premioId", premioId)
            .update()
    }
}
