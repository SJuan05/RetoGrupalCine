/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.service

import com.example.reto2Cine.manel.model.Actor
import com.example.reto2Cine.manel.repository.ActorRepository
import com.example.reto2Cine.manel.repository.PersonajeRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.Image
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.util.Locale

@Service
class ActorService(
    private val repository: ActorRepository,
    private val personajeRepository: PersonajeRepository
) {

    fun listarTodas(): List<Actor> = repository.findAll()
    fun listar(): List<Actor> = listarTodas()

    fun buscarPorId(id: Int): Actor? = repository.findById(id)
    fun buscar(id: Int): Actor? = buscarPorId(id)

    fun guardar(actor: Actor) {
        if (actor.id == null) {
            repository.save(actor)
        } else {
            repository.update(actor)
        }
    }

    fun eliminar(id: Int) = repository.deleteById(id)
    fun borrar(id: Int) = eliminar(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/actores.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/actores.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val actor = Actor(
                id = (fila["id"] ?: fila["actor_id"])?.trim()?.toIntOrNull(),
                nombre = fila["nombre"]?.trim().orEmpty(),
                nacionalidad = fila["nacionalidad"]?.trim().orEmpty(),
                edad = fila["edad"]?.trim()?.toIntOrNull() ?: 0,
                foto = fila["foto"]?.trim().orEmpty(),
                cache = fila["cache"]?.trim()?.toDoubleOrNull() ?: 0.0
            )
            repository.save(actor)
            total++
        }
        return total
    }

    fun generarInformePdf(): ByteArray {
        val filas = repository.obtenerDatosInformeCruzado()
        val totalPersonajes = personajeRepository.findAll().size
        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4.rotate(), 28f, 28f, 28f, 28f)
        PdfWriter.getInstance(document, out)
        document.open()

        // 1. Cabecera con logotipo, título y autor
        val headerTable = PdfPTable(floatArrayOf(1.1f, 5.9f)).apply { widthPercentage = 100f }
        val logoPath = listOf(
            Paths.get("src/main/resources/static/fotos/img.png"),
            Paths.get("src/main/resources/static/fotos/premio.jpeg"),
            Paths.get("src/main/resources/static/fotos/goku.jpg")
        ).firstOrNull { Files.exists(it) }

        val logoCell = PdfPCell().apply {
            border = PdfPCell.NO_BORDER
            verticalAlignment = Element.ALIGN_MIDDLE
            if (logoPath != null) {
                try {
                    val img = Image.getInstance(logoPath.toAbsolutePath().toString())
                    img.scaleToFit(65f, 65f)
                    addElement(img)
                } catch (_: Exception) {
                }
            }
        }
        headerTable.addCell(logoCell)

        val titleFont = Font(Font.HELVETICA, 17f, Font.BOLD, Color(15, 23, 42))
        val subFont = Font(Font.HELVETICA, 10.5f, Font.NORMAL, Color(71, 85, 105))
        val titleCell = PdfPCell().apply {
            border = PdfPCell.NO_BORDER
            verticalAlignment = Element.ALIGN_MIDDLE
            addElement(Paragraph("INFORME GENERAL DE ACTORES, PERSONAJES Y PREMIOS", titleFont))
            addElement(Paragraph("Autor: Manel Ortiz Queral · Proyecto Grupal Reto2Cine", subFont))
        }
        headerTable.addCell(titleCell)
        document.add(headerTable)
        document.add(Paragraph(" "))

        // 2. Tabla cruzada
        val table = PdfPTable(floatArrayOf(0.55f, 0.95f, 2.0f, 1.5f, 0.9f, 1.0f, 2.7f, 2.6f)).apply {
            widthPercentage = 100f
        }
        val thFont = Font(Font.HELVETICA, 9.5f, Font.BOLD, Color.WHITE)
        val thBg = Color(30, 58, 138)
        listOf("ID", "Foto", "Actor", "Nacionalidad", "Edad", "Caché", "Personajes e Interpretación (N:M)", "Premios y Galardones (N:M)").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, thFont)).apply {
                backgroundColor = thBg
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
                setPadding(6f)
            })
        }

        val rowFont = Font(Font.HELVETICA, 9f, Font.NORMAL, Color(15, 23, 42))
        val bgPar = Color(241, 245, 249)
        var cacheAcumuladoTotal = 0.0

        filas.forEachIndexed { idx, f ->
            val bg = if (idx % 2 == 0) Color.WHITE else bgPar
            val cache = (f["cache"] as Number).toDouble()
            val fotoNombre = f["foto"]?.toString()?.trim().orEmpty()
            cacheAcumuladoTotal += cache

            // Columna 0: ID
            table.addCell(PdfPCell(Phrase(f["id"].toString(), rowFont)).apply {
                backgroundColor = bg
                setPadding(5f)
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
            })

            // Columna 1: Miniatura
            val fotoPath = Paths.get("src/main/resources/static/fotos/$fotoNombre")
            val fotoCell = if (fotoNombre.isNotEmpty() && Files.exists(fotoPath)) {
                try {
                    val thumb = Image.getInstance(fotoPath.toAbsolutePath().toString())
                    thumb.scaleToFit(38f, 38f)
                    PdfPCell(thumb, false)
                } catch (_: Exception) {
                    PdfPCell(Phrase("Sin foto", rowFont))
                }
            } else {
                PdfPCell(Phrase("Sin foto", rowFont))
            }
            fotoCell.apply {
                backgroundColor = bg
                setPadding(4f)
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
            }
            table.addCell(fotoCell)

            // Columnas 2..7
            val valoresTexto = listOf(
                f["nombre"].toString(),
                f["nacionalidad"].toString(),
                f["edad"].toString(),
                String.format(Locale.US, "%.2f €", cache),
                f["personajes"].toString(),
                f["premios"].toString()
            )
            valoresTexto.forEachIndexed { colIdx, v ->
                table.addCell(PdfPCell(Phrase(v, rowFont)).apply {
                    backgroundColor = bg
                    setPadding(5f)
                    verticalAlignment = Element.ALIGN_MIDDLE
                    horizontalAlignment = if (colIdx in listOf(1, 2, 3)) Element.ALIGN_CENTER else Element.ALIGN_LEFT
                })
            }
        }
        document.add(table)
        document.add(Paragraph(" "))

        // 3. Resumen estadístico
        val statsFont = Font(Font.HELVETICA, 10.5f, Font.BOLD, Color(30, 58, 138))
        document.add(
            Paragraph(
                String.format(
                    Locale.US,
                    "Resumen estadístico: Actores: %d  |  Personajes catalogados: %d  |  Caché acumulado total: %.2f €",
                    filas.size,
                    totalPersonajes,
                    cacheAcumuladoTotal
                ),
                statsFont
            )
        )
        document.close()
        return out.toByteArray()
    }
}
