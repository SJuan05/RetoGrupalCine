package com.example.reto1Cine.repository

import com.example.reto1Cine.model.Festival
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Repository
class FestivalRepository(private val jdbcClient: JdbcClient) {

    private val rutaCsv: Path = Path.of("src/main/resources/data/festivales.csv")

    //Listar todos los festivales
    fun leerFestivales(): MutableList<Festival> {
        val sql = "SELECT id, nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada FROM festivales ORDER BY id ASC"
        return jdbcClient.sql(sql)
            .query(Festival::class.java)
            .list()
            .filterNotNull()
            .toMutableList()
    }

    //Buscar por ID usando parámetros nombrados (:id)
    fun buscarPorID(id: Int): Festival? {
        val sql = "SELECT id, nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada FROM festivales WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Festival::class.java)
            .optional()
            .orElse(null)
    }

    //Crear un festival nuevo
    fun crear(festival: Festival): Int {
        val sql = """
            INSERT INTO festivales (nombre, ciudad, mes, edicion, cartel, foto, dotacion_acumulada)
            VALUES (:nombre, :ciudad, :mes, :edicion, :cartel, :foto, :dotacion_acumulada)
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("mes", festival.mes)
            .param("edicion", festival.edicion)
            .param("cartel", festival.cartel)
            .param("foto", festival.foto)
            .param("dotacion_acumulada", festival.dotacion_acumulada)
            .update()
    }

    //Modificar un festival existente (sin alterar el ID)
    fun actualizar(festival: Festival): Int {
        val sql = """
            UPDATE festivales
            SET nombre = :nombre, ciudad = :ciudad, mes = :mes, edicion = :edicion,
                cartel = :cartel, foto = :foto, dotacion_acumulada = :dotacion_acumulada
            WHERE id = :id
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("mes", festival.mes)
            .param("edicion", festival.edicion)
            .param("cartel", festival.cartel)
            .param("foto", festival.foto)
            .param("dotacion_acumulada", festival.dotacion_acumulada)
            .param("id", festival.id)
            .update()
    }

    //Borrar por ID (el ON DELETE CASCADE limpia tablas intermedias)
    fun borrarPorId(id: Int): Int {
        val sql = "DELETE FROM festivales WHERE id = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }

    //Leer registros desde festivales.csv con Kotlin-CSV y java.nio.file
    fun leerDesdeCsv(): List<Festival> {
        if (!Files.exists(rutaCsv)) return emptyList()
        val filas = csvReader { delimiter = ';' }.readAllWithHeader(rutaCsv.toFile())
        return filas.map { fila ->
            Festival(
                id = fila["id"]?.toIntOrNull() ?: 0,
                nombre = fila["nombre"] ?: "",
                ciudad = fila["ciudad"] ?: "",
                mes = fila["mes"] ?: "",
                edicion = fila["edicion"]?.toIntOrNull() ?: 0,
                cartel = fila["cartel"] ?: "",
                foto = fila["foto"] ?: "",
                dotacion_acumulada = fila["dotacion_acumulada"]?.toDoubleOrNull() ?: 0.0
            )
        }
    }

    //Borrar todos los registros (para reimportación limpia sin huérfanos)
    fun borrarTodos(): Int {
        return jdbcClient.sql("DELETE FROM festivales").update()
    }
}