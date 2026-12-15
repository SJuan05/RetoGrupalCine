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

    // 1. SELECT: Obtener todos los festivales
    fun leerFestivales(): MutableList<Festival?> {
        val sql = """
            SELECT id, nombre, ciudad, mes, edicion, cartel,
                   COALESCE(foto, 'img.png') AS foto,
                   COALESCE(dotacion_acumulada, 0.0) AS dotacion_acumulada
            FROM festivales
            ORDER BY id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(Festival::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Festival? {
        val sql = """
            SELECT id, nombre, ciudad, mes, edicion, cartel,
                   COALESCE(foto, 'img.png') AS foto,
                   COALESCE(dotacion_acumulada, 0.0) AS dotacion_acumulada
            FROM festivales
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Festival::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear un nuevo festival (con ID explícito para CSV o autoincremental en alta web)
    fun crear(festival: Festival): Int {
        return if (festival.id != null) {
            val sql = """
                INSERT INTO festivales (id, nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada)
                VALUES (:id, :nombre, :ciudad, :mes, :edicion, :cartel, :foto, :dotacionAcumulada)
            """.trimIndent()

            jdbcClient.sql(sql)
                .param("id", festival.id)
                .param("nombre", festival.nombre)
                .param("ciudad", festival.ciudad)
                .param("mes", festival.mes)
                .param("edicion", festival.edicion)
                .param("cartel", festival.cartel)
                .param("foto", festival.foto ?: "img.png")
                .param("dotacionAcumulada", festival.dotacionAcumulada)
                .update()
        } else {
            val sql = """
                INSERT INTO festivales (nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada)
                VALUES (:nombre, :ciudad, :mes, :edicion, :cartel, :foto, :dotacionAcumulada)
            """.trimIndent()

            jdbcClient.sql(sql)
                .param("nombre", festival.nombre)
                .param("ciudad", festival.ciudad)
                .param("mes", festival.mes)
                .param("edicion", festival.edicion)
                .param("cartel", festival.cartel)
                .param("foto", festival.foto ?: "img.png")
                .param("dotacionAcumulada", festival.dotacionAcumulada)
                .update()
        }
    }

    // 4. UPDATE: Modificar un festival existente (sin alterar el ID)
    fun actualizar(festival: Festival): Int {
        val sql = """
            UPDATE festivales
            SET nombre = :nombre,
                ciudad = :ciudad,
                mes = :mes,
                edicion = :edicion,
                cartel = :cartel,
                foto = :foto,
                dotacion_acumulada = :dotacionAcumulada
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("id", festival.id)
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("mes", festival.mes)
            .param("edicion", festival.edicion)
            .param("cartel", festival.cartel)
            .param("foto", festival.foto ?: "img.png")
            .param("dotacionAcumulada", festival.dotacionAcumulada)
            .update()
    }

    // 5. DELETE: Borrar por ID (limpiando primero sus relaciones N:M)
    fun borrarPorId(id: Int): Int {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios WHERE id_festival = :id").param("id", id).update()
        jdbcClient.sql("DELETE FROM festivales_generos WHERE id_festival = :id").param("id", id).update()

        val sql = "DELETE FROM festivales WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }

    // 6. Limpiar tabla completa antes de reimportar CSV
    fun borrarTodoLimpio(): Int {
        jdbcClient.sql("PRAGMA foreign_keys = ON").update()
        jdbcClient.sql("DELETE FROM festivales_premios").update()
        jdbcClient.sql("DELETE FROM festivales_generos").update()
        val filas = jdbcClient.sql("DELETE FROM festivales").update()
        jdbcClient.sql("DELETE FROM sqlite_sequence WHERE name = 'festivales'").update()
        return filas
    }

    // 7. Recalcular dotación acumulada de un festival según sus premios asociados
    fun recalcularDotacionAcumulada(festivalId: Int): Int {
        val sql = """
            UPDATE festivales
            SET dotacion_acumulada = COALESCE(
                (SELECT SUM(p.dotacion)
                 FROM festivales_premios fp
                 INNER JOIN premios p ON fp.id_premio = p.id
                 WHERE fp.id_festival = :festivalId),
                0.0
            )
            WHERE id = :festivalId
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("festivalId", festivalId)
            .update()
    }

    // 8. Recalcular dotaciones de todos los festivales
    fun recalcularTodasDotaciones(): Int {
        val sql = """
            UPDATE festivales
            SET dotacion_acumulada = COALESCE(
                (SELECT SUM(p.dotacion)
                 FROM festivales_premios fp
                 INNER JOIN premios p ON fp.id_premio = p.id
                 WHERE fp.id_festival = festivales.id),
                0.0
            )
        """.trimIndent()

        return jdbcClient.sql(sql).update()
    }
}