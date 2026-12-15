/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Premio
import com.example.reto2Cine.julio.repository.FestivalRepository
import com.example.reto2Cine.julio.repository.PremioRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths

@Service
class PremioService(
    private val repository: PremioRepository,
    private val festivalRepository: FestivalRepository
) {

    fun listar(): MutableList<Premio?> = repository.leerPremios()

    fun buscar(id: Int): Premio? = repository.buscarPorID(id)

    fun guardar(premio: Premio) {
        if (premio.id == null) {
            repository.crear(premio)
        } else {
            repository.actualizar(premio)
            festivalRepository.recalcularTodasDotaciones()
        }
    }

    fun borrar(id: Int) {
        repository.borrarPorId(id)
        festivalRepository.recalcularTodasDotaciones()
    }

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/premios.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/premios.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.borrarTodoLimpio()
        var total = 0
        for (fila in filas) {
            val idCsv = (fila["id"] ?: fila["id_premio"])?.trim()?.toIntOrNull()
            val premio = Premio(
                id = idCsv,
                nombre = fila["nombre"]?.trim().orEmpty(),
                categoria = fila["categoria"]?.trim().orEmpty(),
                dotacion = fila["dotacion"]?.trim()?.toDoubleOrNull() ?: 0.0,
                organizador = fila["organizador"]?.trim().orEmpty(),
                foto = fila["foto"]?.trim().takeUnless { it.isNullOrEmpty() } ?: "palma_oro.webp"
            )
            repository.crear(premio)
            total++
        }
        festivalRepository.recalcularTodasDotaciones()
        return total
    }
}