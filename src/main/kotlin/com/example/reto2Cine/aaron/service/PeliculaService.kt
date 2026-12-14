/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.service

import com.example.reto2Cine.aaron.model.Pelicula
import com.example.reto2Cine.aaron.repository.GeneroRepository
import com.example.reto2Cine.aaron.repository.PeliculaRepository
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
class PeliculaService(
    private val repository: PeliculaRepository,
    private val generoRepository: GeneroRepository
) {

    fun listarTodas(): List<Pelicula> = repository.findAll()

    fun buscarPorId(id: Int): Pelicula? = repository.findById(id)

    fun guardar(pelicula: Pelicula) {
        if (pelicula.id == null) repository.save(pelicula) else repository.update(pelicula)
    }

    fun eliminar(id: Int) = repository.deleteById(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/peliculas.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/peliculas.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val idCsv = (fila["id"] ?: fila["id_pelicula"])?.trim()?.toIntOrNull()
            val pelicula = Pelicula(
                id = idCsv,
                titulo = fila["titulo"]?.trim().orEmpty(),
                director = fila["director"]?.trim().orEmpty(),
                duracion = fila["duracion"]?.trim()?.toIntOrNull() ?: 0,
                puntuacion = fila["puntuacion"]?.trim()?.toDoubleOrNull() ?: 0.0,
                foto = fila["foto"]?.trim().takeUnless { it.isNullOrEmpty() } ?: "img.png"
            )
            repository.save(pelicula)
            total++
        }
        return total
    }

    fun generarInformePdf(): ByteArray {
        val filas = repository.obtenerDatosInformeCruzado()
        val totalGeneros = generoRepository.findAll().size
        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4.rotate(), 28f, 28f, 28f, 28f)
        PdfWriter.getInstance(document, out)
        document.open()

        // 1. Cabecera con logotipo (usa logo.png si existe; si no, goku.jpg como respaldo), título y autor
        val headerTable = PdfPTable(floatArrayOf(1.1f, 5.9f)).apply { widthPercentage = 100f }
        val logoPath = listOf(
            Paths.get("src/main/resources/static/fotos/logo.png"),
            Paths.get("src/main/resources/static/fotos/logo.jpg"),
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
            addElement(Paragraph("INFORME GENERAL DE PELÍCULAS, GÉNEROS Y PERSONAJES", titleFont))
            addElement(Paragraph("Autor: Aarón García Juan · Proyecto Grupal Reto2Cine", subFont))
        }
        headerTable.addCell(titleCell)
        document.add(headerTable)
        document.add(Paragraph(" "))

        // 2. Tabla cruzada con cabeceras coloreadas, miniaturas y filas alternas
        val table = PdfPTable(floatArrayOf(0.55f, 0.95f, 2.0f, 1.7f, 0.9f, 0.75f, 2.65f, 2.3f)).apply {
            widthPercentage = 100f
        }
        val thFont = Font(Font.HELVETICA, 9.5f, Font.BOLD, Color.WHITE)
        val thBg = Color(30, 58, 138)
        listOf("ID", "Foto", "Película", "Director", "Duración", "Nota", "Géneros y Popularidad (N:M)", "Personajes (N:M)").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, thFont)).apply {
                backgroundColor = thBg
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
                setPadding(6f)
            })
        }

        val rowFont = Font(Font.HELVETICA, 9f, Font.NORMAL, Color(15, 23, 42))
        val bgPar = Color(241, 245, 249)
        var duracionAcumulada = 0
        var sumaNotas = 0.0

        filas.forEachIndexed { idx, f ->
            val bg = if (idx % 2 == 0) Color.WHITE else bgPar
            val dur = (f["duracion"] as Number).toInt()
            val nota = (f["puntuacion"] as Number).toDouble()
            val fotoNombre = f["foto"]?.toString()?.trim().orEmpty()
            duracionAcumulada += dur
            sumaNotas += nota

            // Columna 0: ID
            table.addCell(PdfPCell(Phrase(f["id"].toString(), rowFont)).apply {
                backgroundColor = bg
                setPadding(5f)
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
            })

            // Columna 1: Miniatura de la película (solo PNG/JPG/GIF soportados por OpenPDF)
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

            // Columnas 2..7: Resto de datos cruzados
            val valoresTexto = listOf(
                f["titulo"].toString(),
                f["director"].toString(),
                "$dur min",
                String.format(Locale.US, "%.1f", nota),
                f["generos"].toString(),
                f["personajes"].toString()
            )
            valoresTexto.forEachIndexed { colIdx, v ->
                table.addCell(PdfPCell(Phrase(v, rowFont)).apply {
                    backgroundColor = bg
                    setPadding(5f)
                    verticalAlignment = Element.ALIGN_MIDDLE
                    horizontalAlignment = if (colIdx in listOf(2, 3)) Element.ALIGN_CENTER else Element.ALIGN_LEFT
                })
            }
        }
        document.add(table)
        document.add(Paragraph(" "))

        // 3. Resumen estadístico al pie
        val media = if (filas.isNotEmpty()) sumaNotas / filas.size else 0.0
        val statsFont = Font(Font.HELVETICA, 10.5f, Font.BOLD, Color(30, 58, 138))
        document.add(
            Paragraph(
                String.format(
                    Locale.US,
                    "Resumen estadístico: Películas: %d  |  Géneros catalogados: %d  |  Duración total: %d min  |  Puntuación media: %.2f / 10",
                    filas.size,
                    totalGeneros,
                    duracionAcumulada,
                    media
                ),
                statsFont
            )
        )
        document.close()
        return out.toByteArray()
    }
}