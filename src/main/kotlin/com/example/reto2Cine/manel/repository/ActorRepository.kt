package com.example.reto2Cine.manel.repository
/**
 * @author Manel Ortiz Queral
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
import com.example.reto2Cine.manel.model.Actor
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardOpenOption

@Repository
class ActorRepository {
    private val dataDirPath: Path = Paths.get("src/main/resources/data")
    private val csvFilePath: Path = dataDirPath.resolve("actores.csv")

    init {
        inicializarFicheroCSV()
    }

    private fun inicializarFicheroCSV() {
        if (!Files.exists(dataDirPath)) {
            Files.createDirectories(dataDirPath)
        }
        if (!Files.exists(csvFilePath)) {
            val contenidoInicial = """
                id_actor;nombre;nacionalidad;edad;foto
                1;Robert De Niro;Estados Unidos;80;2.jpg
                2;Penélope Cruz;España;49;1.jpg
                3;Meryl Streep;Estados Unidos;74;3.jpg
                4;Ricardo Darín;Argentina;67;0.jpg
                5;Marion Cotillard;Francia;48;1.jpg
            """.trimIndent()
            Files.writeString(csvFilePath, contenidoInicial, StandardOpenOption.CREATE)
        }
    }

    fun obtenerTodos(): MutableList<Actor> {
        val lista = mutableListOf<Actor>()
        if (!Files.exists(csvFilePath)) return lista

        val lineas = Files.readAllLines(csvFilePath)
        if (lineas.isEmpty()) return lista

        // Se omite la cabecera (índice 0)
        for (i in 1 until lineas.size) {
            val linea = lineas[i].trim()
            if (linea.isEmpty()) continue
            val campos = linea.split(";")
            if (campos.size >= 5) {
                val actor = Actor(
                    id_actor = campos[0].toIntOrNull() ?: 0,
                    nombre = campos[1],
                    nacionalidad = campos[2],
                    edad = campos[3].toIntOrNull() ?: 0,
                    foto = campos[4],
                    cache = campos.getOrNull(5)?.toDoubleOrNull() ?: 0.0
                )
                lista.add(actor)
            }
        }
        return lista
    }

    fun buscarPorId(id: Int): Actor? {
        return obtenerTodos().find { it.id_actor == id }
    }

    fun guardar(actor: Actor) {
        val actores = obtenerTodos()
        val index = actores.indexOfFirst { it.id_actor == actor.id_actor }

        if (index != -1) {
            actores[index] = actor
        } else {
            val nuevoId = (actores.maxOfOrNull { it.id_actor } ?: 0) + 1
            actor.id_actor = nuevoId
            actores.add(actor)
        }
        volcarArchivo(actores)
    }

    fun borrarPorId(id: Int) {
        val actores = obtenerTodos()
        actores.removeAll { it.id_actor == id }
        volcarArchivo(actores)
    }

    private fun volcarArchivo(actores: List<Actor>) {
        val sb = StringBuilder()
        sb.append("id_actor;nombre;nacionalidad;edad;foto\n")
        for (a in actores) {
            sb.append("${a.id_actor};${a.nombre};${a.nacionalidad};${a.edad};${a.foto}\n")
        }
        Files.writeString(
            csvFilePath,
            sb.toString(),
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE
        )
    }

}
