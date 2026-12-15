/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.repository

import com.example.reto2Cine.julio.model.Festival
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class FestivalRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<Festival> =
        jdbcClient.sql("SELECT id, nombre, ciudad, mes, edicion, cartel, foto, COALESCE(dotacion_acumulada, 0.0) AS dotacion_acumulada FROM festivales ORDER BY id")
            .query { rs, _ ->
                Festival(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre") ?: "",
                    ciudad = rs.getString("ciudad") ?: "",
                    mes = rs.getString("mes") ?: "",
                    edicion = rs.getInt("edicion"),
                    cartel = rs.getString("cartel") ?: "",
                    foto = rs.getString("foto") ?: "",
                    dotacionAcumulada = rs.getDouble("dotacion_acumulada")
                )
            }.list()

    fun findById(id: Int): Festival? =
        jdbcClient.sql("SELECT id, nombre, ciudad, mes, edicion, cartel, foto, COALESCE(dotacion_acumulada, 0.0) AS dotacion_acumulada FROM festivales WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Festival(
                    id = rs.getInt("id"),
                    nombre = rs.getString("nombre") ?: "",
                    ciudad = rs.getString("ciudad") ?: "",
                    mes = rs.getString("mes") ?: "",
                    edicion = rs.getInt("edicion"),
                    cartel = rs.getString("cartel") ?: "",
                    foto = rs.getString("foto") ?: "",
                    dotacionAcumulada = rs.getDouble("dotacion_acumulada")
                )
            }.optional().orElse(null)

    fun save(festival: Festival) {
        if (festival.id != null) {
            jdbcClient.sql("""
                INSERT INTO festivales (id, nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada)
                VALUES (:id, :nombre, :ciudad, :mes, :edicion, :cartel, :foto, :dotacionAcumulada)
            """.trimIndent())
                .param("id", festival.id)
                .param("nombre", festival.nombre)
                .param("ciudad", festival.ciudad)
                .param("mes", festival.mes)
                .param("edicion", festival.edicion)
                .param("cartel", festival.cartel)
                .param("foto", festival.foto)
                .param("dotacionAcumulada", festival.dotacionAcumulada)
                .update()
        } else {
            jdbcClient.sql("""
                INSERT INTO festivales (nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada)
                VALUES (:nombre, :ciudad, :mes, :edicion, :cartel, :foto, :dotacionAcumulada)
            """.trimIndent())
                .param("nombre", festival.nombre)
                .param("ciudad", festival.ciudad)
                .param("mes", festival.mes)
                .param("edicion", festival.edicion)
                .param("cartel", festival.cartel)
                .param("foto", festival.foto)
                .param("dotacionAcumulada", festival.dotacionAcumulada)
                .update()
        }
    }

    fun update(festival: Festival) {
        jdbcClient.sql("""
            UPDATE festivales
            SET nombre = :nombre,
                ciudad = :ciudad,
                mes = :mes,
                edicion = :edicion,
                cartel = :cartel,
                foto = :foto,
                dotacion_acumulada = :dotacionAcumulada
            WHERE id = :id
        """.trimIndent())
            .param("id", festival.id)
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("mes", festival.mes)
            .param("edicion", festival.edicion)
            .param("cartel", festival.cartel)
            .param("foto", festival.foto)
            .param("dotacionAcumulada", festival.dotacionAcumulada)
            .update()
    }

    fun deleteById(id: Int) {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios WHERE id_festival = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM festivales_generos WHERE id_festival = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM festivales WHERE id = :id").param("id", id).update()
    }

    fun deleteAllClean() {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios").update()
        jdbcClient.sql("DELETE FROM festivales_generos").update()
        jdbcClient.sql("DELETE FROM festivales").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'festivales'").update()
    }

    fun obtenerDatosInformeCruzado(): List<Map<String, Any?>> =
        jdbcClient.sql("""
            SELECT f.id,
                   f.nombre,
                   f.ciudad,
                   f.mes,
                   f.edicion,
                   COALESCE(f.dotacion_acumulada, 0.0) AS dotacion_acumulada,
                   COALESCE(f.foto, 'img.png') AS foto,
                   COALESCE(
                       (SELECT GROUP_CONCAT(
                           g.nombre || ' [Peso: ' || COALESCE(fg.peso_programacion, 0.0) || ']', ', '
                        )
                        FROM festivales_generos fg
                        INNER JOIN generos g ON fg.id_genero = g.id
                        WHERE fg.id_festival = f.id),
                       'Sin géneros'
                   ) AS generos,
                   COALESCE(
                       (SELECT GROUP_CONCAT(
                           p.nombre || ' (' || p.categoria || ') [' || fp.anio_concesion || ']', ', '
                        )
                        FROM festivales_premios fp
                        INNER JOIN premios p ON fp.id_premio = p.id
                        WHERE fp.id_festival = f.id),
                       'Sin premios'
                   ) AS premios
            FROM festivales f
            ORDER BY f.id
        """.trimIndent()).query().listOfRows()
}
