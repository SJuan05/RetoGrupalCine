package com.example.reto2Cine.julio.repository

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.model.FestivalPremioDetalle
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Repository
class FestivalPremioRepository(private val jdbcClient: JdbcClient) {

    //Listado legible mediante INNER JOIN (muestra nombres reales de festival y premio)
    fun listarConJoin(): MutableList<FestivalPremioDetalle> {
        val sql = """
            SELECT
                fp.id_festival AS id_festival,
                fp.id_premio AS id_premio,
                f.nombre AS nombreFestival,
                f.ciudad AS ciudadFestival,
                p.nombre AS nombrePremio,
                p.categoria AS categoriaPremio,
                p.dotacion AS dotacion,
                fp.anio_concesion AS anio_concesion
            FROM festivales_premios fp
            INNER JOIN festivales f ON fp.id_festival = f.id
            INNER JOIN premios p ON fp.id_premio = p.id
            ORDER BY f.nombre ASC, fp.anio_concesion DESC
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(FestivalPremioDetalle::class.java)
            .list()
            .filterNotNull()
            .toMutableList()
    }

    //Buscar relación concreta por su clave primaria compuesta
    fun buscarPorIds(idFestival: Int, idPremio: Int): FestivalPremio? {
        val sql = """
            SELECT id_festival, id_premio, anio_concesion
            FROM festivales_premios
            WHERE id_festival = :idFestival AND id_premio = :idPremio
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("idFestival", idFestival)
            .param("idPremio", idPremio)
            .query(FestivalPremio::class.java)
            .optional()
            .orElse(null)
    }

    //Alta de relación
    fun crear(fp: FestivalPremio): Int {
        val sql = """
            INSERT INTO festivales_premios (id_festival, id_premio, anio_concesion)
            VALUES (:idFestival, :idPremio, :anioConcesion)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("idFestival", fp.id_festival)
            .param("idPremio", fp.id_premio)
            .param("anioConcesion", fp.anio_concesion)
            .update()
    }

    //Modificar el atributo propio (anio_concesion)
    fun actualizarAtributo(fp: FestivalPremio): Int {
        val sql = """
            UPDATE festivales_premios
            SET anio_concesion = :anioConcesion
            WHERE id_festival = :idFestival AND id_premio = :idPremio
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("anioConcesion", fp.anio_concesion)
            .param("idFestival", fp.id_festival)
            .param("idPremio", fp.id_premio)
            .update()
    }

    //Borrar relación por clave compuesta
    fun borrarPorIds(idFestival: Int, idPremio: Int): Int {
        val sql = "DELETE FROM festivales_premios WHERE id_festival = :idFestival AND id_premio = :idPremio"
        return jdbcClient.sql(sql)
            .param("idFestival", idFestival)
            .param("idPremio", idPremio)
            .update()
    }
}