/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.repository.FestivalRepository
import com.example.reto2Cine.julio.repository.PremioRepository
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
class FestivalService(
    private val repository: FestivalRepository,
    private val premioRepository: PremioRepository
) {

    fun listarTodas(): List<Festival> = repository.findAll()
    fun listar(): List<Festival> = listarTodas()

    fun buscarPorId(id: Int): Festival? = repository.findById(id)
    fun buscar(id: Int): Festival? = buscarPorId(id)

    fun guardar(festival: Festival) {
        if (festival.id == null) {
            repository.save(festival)
        } else {
            repository.update(festival)
        }
    }

    fun eliminar(id: Int) = repository.deleteById(id)
    fun borrar(id: Int) = eliminar(id)

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/festivales.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/festivales.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.deleteAllClean()
        var total = 0
        for (fila in filas) {
            val festival = Festival(
                id = fila["id"]?.trim()?.toIntOrNull(),
                nombre = fila["nombre"]?.trim().orEmpty(),
                ciudad = fila["ciudad"]?.trim().orEmpty(),
                mes = fila["mes"]?.trim().orEmpty(),
                edicion = fila["edicion"]?.trim()?.toIntOrNull() ?: 0,
                cartel = fila["cartel"]?.trim().orEmpty(),
                foto = fila["foto"]?.trim().orEmpty(),
                dotacionAcumulada = fila["dotacion_acumulada"]?.trim()?.toDoubleOrNull() ?: 0.0
            )
            repository.save(festival)
            total++
        }
        return total
    }

    fun generarInformePdf(): ByteArray {
        val filas = repository.obtenerDatosInformeCruzado()
        val totalPremios = premioRepository.findAll().size
        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4.rotate(), 28f, 28f, 28f, 28f)
        PdfWriter.getInstance(document, out)
        document.open()

        // 1. Cabecera con logotipo, título y autor
        val headerTable = PdfPTable(floatArrayOf(1.1f, 5.9f)).apply { widthPercentage = 100f }
        val logoPath = listOf(
            Paths.get("src/main/resources/static/fotos/premio.jpeg"),
            Paths.get("src/main/resources/static/fotos/img.png"),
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
            addElement(Paragraph("INFORME GENERAL DE FESTIVALES, GÉNEROS Y PREMIOS", titleFont))
            addElement(Paragraph("Autor: Julio Peris Mazuecos · Proyecto Grupal Reto2Cine", subFont))
        }
        headerTable.addCell(titleCell)
        document.add(headerTable)
        document.add(Paragraph(" "))

        // 2. Tabla cruzada
        val table = PdfPTable(floatArrayOf(0.55f, 0.95f, 2.0f, 1.5f, 0.9f, 0.8f, 2.7f, 2.6f)).apply {
            widthPercentage = 100f
        }
        val thFont = Font(Font.HELVETICA, 9.5f, Font.BOLD, Color.WHITE)
        val thBg = Color(30, 58, 138)
        listOf("ID", "Foto", "Festival", "Ciudad", "Mes", "Edición", "Géneros y Pesos (N:M)", "Premios y Concesiones (N:M)").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, thFont)).apply {
                backgroundColor = thBg
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
                setPadding(6f)
            })
        }

        val rowFont = Font(Font.HELVETICA, 9f, Font.NORMAL, Color(15, 23, 42))
        val bgPar = Color(241, 245, 249)
        var dotacionAcumuladaTotal = 0.0

        filas.forEachIndexed { idx, f ->
            val bg = if (idx % 2 == 0) Color.WHITE else bgPar
            val dotacion = (f["dotacion_acumulada"] as Number).toDouble()
            val fotoNombre = f["foto"]?.toString()?.trim().orEmpty()
            dotacionAcumuladaTotal += dotacion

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
                f["ciudad"].toString(),
                f["mes"].toString(),
                "${f["edicion"]}ª",
                String.format(Locale.US, "%.2f €", dotacion),
                f["generos"].toString(),
                f["premios"].toString()
            )
            valoresTexto.forEachIndexed { colIdx, v ->
                table.addCell(PdfPCell(Phrase(v, rowFont)).apply {
                    backgroundColor = bg
                    setPadding(5f)
                    verticalAlignment = Element.ALIGN_MIDDLE
                    horizontalAlignment = if (colIdx in listOf(2, 3, 4)) Element.ALIGN_CENTER else Element.ALIGN_LEFT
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
                    "Resumen estadístico: Festivales: %d  |  Premios catalogados: %d  |  Dotación acumulada total: %.2f €",
                    filas.size,
                    totalPremios,
                    dotacionAcumuladaTotal
                ),
                statsFont
            )
        )
        document.close()
        return out.toByteArray()
    }
}
