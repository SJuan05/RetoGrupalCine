/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.repository.FestivalGeneroRepository
import com.example.reto2Cine.julio.repository.FestivalPremioRepository
import com.example.reto2Cine.julio.repository.FestivalRepository
import com.example.reto2Cine.julio.repository.PremioRepository
import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.FontFactory
import com.lowagie.text.Image
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.util.Locale

@Service
class FestivalService(
    private val repository: FestivalRepository,
    private val premioRepository: PremioRepository,
    private val festivalGeneroRepository: FestivalGeneroRepository,
    private val festivalPremioRepository: FestivalPremioRepository
) {

    fun listar(): MutableList<Festival?> = repository.leerFestivales()

    fun buscar(id: Int): Festival? = repository.buscarPorID(id)

    fun guardar(festival: Festival) {
        if (festival.id == null) {
            repository.crear(festival)
        } else {
            repository.actualizar(festival)
        }
    }

    fun borrar(id: Int) {
        repository.borrarPorId(id)
    }

    fun importarDesdeCsv(): Int {
        val ruta = Paths.get("src/main/resources/data/festivales.csv")
        require(Files.exists(ruta)) { "No existe src/main/resources/data/festivales.csv" }

        val reader = csvReader { delimiter = ';' }
        val filas = Files.newInputStream(ruta).use { reader.readAllWithHeader(it) }

        repository.borrarTodoLimpio()
        var total = 0
        for (fila in filas) {
            val idCsv = (fila["id"] ?: fila["id_festival"])?.trim()?.toIntOrNull()
            val festival = Festival(
                id = idCsv,
                nombre = fila["nombre"]?.trim().orEmpty(),
                ciudad = fila["ciudad"]?.trim().orEmpty(),
                mes = fila["mes"]?.trim().orEmpty(),
                edicion = fila["edicion"]?.trim()?.toIntOrNull() ?: 0,
                cartel = fila["cartel"]?.trim().orEmpty(),
                foto = fila["foto"]?.trim().takeUnless { it.isNullOrEmpty() } ?: "img.png",
                dotacionAcumulada = fila["dotacion_acumulada"]?.trim()?.toDoubleOrNull() ?: 0.0
            )
            repository.crear(festival)
            total++
        }
        return total
    }

    fun generarInformePdf(): ByteArrayInputStream {
        val document = Document(PageSize.A4.rotate(), 28f, 28f, 28f, 28f)
        val out = ByteArrayOutputStream()

        try {
            PdfWriter.getInstance(document, out)
            document.open()

            // 1. ESTILOS Y COLORES
            val colorPrimario = Color(30, 58, 138)
            val colorAlterno = Color(241, 245, 249)
            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17f, Color(15, 23, 42))
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 10.5f, Color(71, 85, 105))
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color(15, 23, 42))

            // 2. ENCABEZADO CON LOGOTIPO + TÍTULO + AUTOR
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.1f, 5.9f))
            tablaCabecera.setSpacingAfter(14f)

            val logoPath = listOf(
                Paths.get("src/main/resources/static/fotos/logo.png"),
                Paths.get("src/main/resources/static/fotos/premio.jpeg"),
                Paths.get("src/main/resources/static/fotos/goku.jpg")
            ).firstOrNull { Files.exists(it) }

            val celdaImagen = PdfPCell()
            celdaImagen.border = Rectangle.NO_BORDER
            celdaImagen.verticalAlignment = Element.ALIGN_MIDDLE
            if (logoPath != null) {
                try {
                    val logo = Image.getInstance(logoPath.toAbsolutePath().toString())
                    logo.scaleToFit(65f, 65f)
                    celdaImagen.addElement(logo)
                } catch (_: Exception) {
                }
            }
            tablaCabecera.addCell(celdaImagen)

            val celdaTitulo = PdfPCell()
            celdaTitulo.border = Rectangle.NO_BORDER
            celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE
            celdaTitulo.addElement(Paragraph("INFORME GENERAL DE FESTIVALES, GÉNEROS Y PREMIOS", fuenteTitulo))
            val subtitulo = Paragraph("Autor: Julio Peris Mazuecos · Proyecto Grupal Reto2Cine", fuenteSubtitulo)
            subtitulo.spacingBefore = 4f
            celdaTitulo.addElement(subtitulo)
            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            // 3. TABLA DE DATOS CRUZADOS (9 COLUMNAS)
            val tabla = PdfPTable(9)
            tabla.widthPercentage = 100f
            tabla.setWidths(floatArrayOf(0.5f, 0.9f, 1.8f, 1.3f, 0.85f, 0.7f, 1.05f, 2.35f, 2.35f))
            tabla.setSpacingAfter(14f)

            val cabeceras = listOf(
                "ID", "Foto", "Festival", "Ciudad", "Mes", "Edición",
                "Dotación", "Géneros y Pesos (N:M)", "Premios y Concesiones (N:M)"
            )
            for (nombreCol in cabeceras) {
                val celda = PdfPCell(Phrase(nombreCol, fuenteCabecera))
                celda.backgroundColor = colorPrimario
                celda.horizontalAlignment = Element.ALIGN_CENTER
                celda.verticalAlignment = Element.ALIGN_MIDDLE
                celda.setPadding(6f)
                tabla.addCell(celda)
            }

            val festivales = repository.leerFestivales().filterNotNull()
            val totalPremios = premioRepository.leerPremios().size
            val relacionesGeneros = festivalGeneroRepository.leerRelaciones().filterNotNull()
            val relacionesPremios = festivalPremioRepository.leerRelaciones().filterNotNull()
            var dotacionAcumuladaTotal = 0.0

            for ((index, f) in festivales.withIndex()) {
                val fondoFila = if (index % 2 == 1) colorAlterno else Color.WHITE
                val fotoNombre = f.foto?.trim().orEmpty()
                dotacionAcumuladaTotal += f.dotacionAcumulada

                val textoGeneros = relacionesGeneros
                    .filter { it.festivalId == f.id }
                    .joinToString(", ") { "${it.nombreGenero} [Peso: ${it.pesoProgramacion}%]" }
                    .ifEmpty { "Sin géneros" }

                val textoPremios = relacionesPremios
                    .filter { it.festivalId == f.id }
                    .joinToString(", ") { "${it.nombrePremio} [${it.anioConcesion}]" }
                    .ifEmpty { "Sin premios" }

                val celdaId = PdfPCell(Phrase(f.id.toString(), fuenteCelda))
                celdaId.backgroundColor = fondoFila
                celdaId.horizontalAlignment = Element.ALIGN_CENTER
                celdaId.verticalAlignment = Element.ALIGN_MIDDLE
                celdaId.setPadding(5f)
                tabla.addCell(celdaId)

                val fotoPath = Paths.get("src/main/resources/static/fotos/$fotoNombre")
                val celdaFoto = if (fotoNombre.isNotEmpty() && Files.exists(fotoPath)) {
                    try {
                        val thumb = Image.getInstance(fotoPath.toAbsolutePath().toString())
                        thumb.scaleToFit(38f, 38f)
                        PdfPCell(thumb, false)
                    } catch (_: Exception) {
                        PdfPCell(Phrase("Sin foto", fuenteCelda))
                    }
                } else {
                    PdfPCell(Phrase("Sin foto", fuenteCelda))
                }
                celdaFoto.backgroundColor = fondoFila
                celdaFoto.horizontalAlignment = Element.ALIGN_CENTER
                celdaFoto.verticalAlignment = Element.ALIGN_MIDDLE
                celdaFoto.setPadding(4f)
                tabla.addCell(celdaFoto)

                val valoresTexto = listOf(
                    f.nombre,
                    f.ciudad.ifEmpty { "-" },
                    f.mes.ifEmpty { "-" },
                    "${f.edicion}ª",
                    String.format(Locale.US, "%.2f €", f.dotacionAcumulada),
                    textoGeneros,
                    textoPremios
                )
                for ((colIdx, texto) in valoresTexto.withIndex()) {
                    val celdaDato = PdfPCell(Phrase(texto, fuenteCelda))
                    celdaDato.backgroundColor = fondoFila
                    celdaDato.verticalAlignment = Element.ALIGN_MIDDLE
                    celdaDato.horizontalAlignment = if (colIdx in listOf(2, 3, 4)) Element.ALIGN_CENTER else Element.ALIGN_LEFT
                    celdaDato.setPadding(5f)
                    tabla.addCell(celdaDato)
                }
            }
            document.add(tabla)

            // 4. RESUMEN ESTADÍSTICO AL PIE
            val fuenteResumen = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, colorPrimario)
            val resumen = Paragraph(
                String.format(
                    Locale.US,
                    "Resumen estadístico: Festivales: %d  |  Premios catalogados: %d  |  Dotación acumulada total: %.2f €",
                    festivales.size,
                    totalPremios,
                    dotacionAcumuladaTotal
                ),
                fuenteResumen
            )
            resumen.alignment = Element.ALIGN_RIGHT
            document.add(resumen)

            document.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ByteArrayInputStream(out.toByteArray())
    }
}