/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Premio
import com.example.reto2Cine.julio.repository.PremioRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths

@Service
class PremioService(private val repository: PremioRepository) {

    fun listarTodas(): List<Premio> = repository.findAll()
    fun listar(): List<Premio> = listarTodas()

    fun buscarPorId(id: Int): Premio? = repository.findById(id)
    fun buscar(id: Int): Premio? = buscarPorId(id)

    fun guardar(premio: Premio) {
        if (premio.id == null) {
            repository.save(premio)
        } else {
            repository.update(premio)
        }
    }

    fun eliminar(id: Int) = repository.deleteById(id)
    fun borrar(id: Int) = eliminar(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/premios.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/premios.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val premio = Premio(
                id = fila["id"]?.trim()?.toIntOrNull(),
                nombre = fila["nombre"]?.trim().orEmpty(),
                categoria = fila["categoria"]?.trim().orEmpty(),
                dotacion = fila["dotacion"]?.trim()?.toDoubleOrNull() ?: 0.0,
                organizador = fila["organizador"]?.trim().orEmpty(),
                foto = fila["foto"]?.trim().orEmpty()
            )
            repository.save(premio)
            total++
        }
        return total
    }
}
