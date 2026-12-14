package com.example.reto1Cine.repository

import com.example.reto1Cine.model.FestivalGenero
import com.example.reto1Cine.model.FestivalGeneroDetalle
import com.example.reto1Cine.model.GeneroOpcion
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Repository
class FestivalGeneroRepository(private val jdbcClient: JdbcClient) {

    //Leer géneros de la tabla del compañero para el desplegable <select>
    fun listarGeneros(): MutableList<GeneroOpcion> {
        val sql = "SELECT id, nombre FROM generos ORDER BY nombre ASC"
        return jdbcClient.sql(sql)
            .query(GeneroOpcion::class.java)
            .list()
            .filterNotNull()
            .toMutableList()
    }

    fun listarConJoin(): MutableList<FestivalGeneroDetalle> {
        val sql = """
            SELECT
                fg.id_festival AS id_festival,
                fg.id_genero AS id_genero,
                f.nombre AS nombreFestival,
                g.nombre AS nombreGenero,
                fg.peso_programacion AS peso_programacion
            FROM festivales_generos fg
            INNER JOIN festivales f ON fg.id_festival = f.id
            INNER JOIN generos g ON fg.id_genero = g.id
            ORDER BY f.nombre ASC, g.nombre ASC
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(FestivalGeneroDetalle::class.java)
            .list()
            .filterNotNull()
            .toMutableList()
    }

    fun buscarPorIds(idFestival: Int, idGenero: Int): FestivalGenero? {
        val sql = """
            SELECT id_festival, id_genero, peso_programacion
            FROM festivales_generos
            WHERE id_festival = :idFestival AND id_genero = :idGenero
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("idFestival", idFestival)
            .param("idGenero", idGenero)
            .query(FestivalGenero::class.java)
            .optional()
            .orElse(null)
    }

    fun crear(fg: FestivalGenero): Int {
        val sql = """
            INSERT INTO festivales_generos (id_festival, id_genero, peso_programacion)
            VALUES (:idFestival, :idGenero, :pesoProgramacion)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("idFestival", fg.id_festival)
            .param("idGenero", fg.id_genero)
            .param("pesoProgramacion", fg.peso_programacion)
            .update()
    }

    //Modificar SOLO el atributo propio (peso_programacion), nunca los IDs relacionados
    fun actualizarAtributo(fg: FestivalGenero): Int {
        val sql = """
            UPDATE festivales_generos
            SET peso_programacion = :pesoProgramacion
            WHERE id_festival = :idFestival AND id_genero = :idGenero
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("pesoProgramacion", fg.peso_programacion)
            .param("idFestival", fg.id_festival)
            .param("idGenero", fg.id_genero)
            .update()
    }

    fun borrarPorIds(idFestival: Int, idGenero: Int): Int {
        val sql = "DELETE FROM festivales_generos WHERE id_festival = :idFestival AND id_genero = :idGenero"
        return jdbcClient.sql(sql)
            .param("idFestival", idFestival)
            .param("idGenero", idGenero)
            .update()
    }
}