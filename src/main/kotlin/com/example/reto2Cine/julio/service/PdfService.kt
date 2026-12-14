package com.example.reto2Cine.julio.service

import com.example.reto2Cine.julio.model.FestivalPremioDetalle
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Service
class PdfService {

    fun generarInformePremiosPorFestival(
        lista: List<FestivalPremioDetalle>,
        filtroNombre: String?
    ): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()

        try {
            PdfWriter.getInstance(document, out)
            document.open()

            // 1. FUENTES Y COLORES (Ejemplo 5 de la teoría)
            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17f, Color(25, 55, 109))
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 10f, Color.DARK_GRAY)
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)
            val fuenteResumen = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, Color(25, 55, 109))

            // 2. ENCABEZADO CON IMAGEN + TÍTULO
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.2f, 4f))
            tablaCabecera.setSpacingAfter(15f)

            val celdaImagen = PdfPCell()
            celdaImagen.border = Rectangle.NO_BORDER
            celdaImagen.verticalAlignment = Element.ALIGN_MIDDLE
            celdaImagen.horizontalAlignment = Element.ALIGN_LEFT

            try {
                val recursoImagen = ClassPathResource("static/fotos/premio.jpeg")
                val logo = Image.getInstance(recursoImagen.inputStream.readAllBytes())
                logo.scaleToFit(65f, 65f)
                celdaImagen.addElement(logo)
            } catch (_: Exception) {
                // Si no se encuentra la imagen, deja la celda vacía sin romper el PDF
            }
            tablaCabecera.addCell(celdaImagen)

            val celdaTitulo = PdfPCell()
            celdaTitulo.border = Rectangle.NO_BORDER
            celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE

            val titulo = Paragraph("INFORME DE PREMIOS CONCEDIDOS POR FESTIVAL", fuenteTitulo)
            titulo.alignment = Element.ALIGN_LEFT
            celdaTitulo.addElement(titulo)

            val textoFiltro = if (!filtroNombre.isNullOrBlank()) "Festival filtrado: $filtroNombre" else "Todos los festivales"
            val subtitulo = Paragraph("$textoFiltro  |  Autor: Julio Peris Mazuecos", fuenteSubtitulo)
            subtitulo.alignment = Element.ALIGN_LEFT
            subtitulo.spacingBefore = 4f
            celdaTitulo.addElement(subtitulo)

            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            // 3. TABLA CON 5 COLUMNAS
            val tabla = PdfPTable(5)
            tabla.widthPercentage = 100f
            tabla.setWidths(floatArrayOf(2.4f, 2.2f, 2.0f, 1.0f, 1.5f))

            val columnas = listOf(
                "Festival" to Element.ALIGN_LEFT,
                "Premio" to Element.ALIGN_LEFT,
                "Categoría" to Element.ALIGN_LEFT,
                "Año" to Element.ALIGN_CENTER,
                "Dotación" to Element.ALIGN_RIGHT
            )

            val colorCabecera = Color(25, 55, 109)
            for ((nombreColumna, alineacion) in columnas) {
                val celda = PdfPCell(Phrase(nombreColumna, fuenteCabecera))
                celda.backgroundColor = colorCabecera
                celda.horizontalAlignment = alineacion
                celda.verticalAlignment = Element.ALIGN_MIDDLE
                celda.setPadding(6f)
                tabla.addCell(celda)
            }

            // 4. INSERTAR LOS DATOS CON FILAS EN COLORES ALTERNOS
            val colorFilaPar = Color(242, 246, 252)
            for ((index, item) in lista.withIndex()) {
                val fondo = if (index % 2 == 1) colorFilaPar else Color.WHITE

                val cFestival = PdfPCell(Phrase("${item.nombreFestival} (${item.ciudadFestival})", fuenteCelda))
                cFestival.backgroundColor = fondo
                cFestival.setPadding(5f)
                tabla.addCell(cFestival)

                val cPremio = PdfPCell(Phrase(item.nombrePremio, fuenteCelda))
                cPremio.backgroundColor = fondo
                cPremio.setPadding(5f)
                tabla.addCell(cPremio)

                val cCategoria = PdfPCell(Phrase(item.categoriaPremio, fuenteCelda))
                cCategoria.backgroundColor = fondo
                cCategoria.setPadding(5f)
                tabla.addCell(cCategoria)

                val cAnio = PdfPCell(Phrase(item.anio_concesion.toString(), fuenteCelda))
                cAnio.backgroundColor = fondo
                cAnio.horizontalAlignment = Element.ALIGN_CENTER
                cAnio.setPadding(5f)
                tabla.addCell(cAnio)

                val cDotacion = PdfPCell(Phrase(String.format("%.2f €", item.dotacion), fuenteCelda))
                cDotacion.backgroundColor = fondo
                cDotacion.horizontalAlignment = Element.ALIGN_RIGHT
                cDotacion.setPadding(5f)
                tabla.addCell(cDotacion)
            }

            document.add(tabla)

            // 5. RESUMEN ESTADÍSTICO AL PIE
            val totalRegistros = lista.size
            val totalDotacion = lista.sumOf { it.dotacion }
            val premioMasFrecuente = lista
                .groupingBy { it.nombrePremio }
                .eachCount()
                .maxByOrNull { it.value }
                ?.let { "${it.key} (${it.value} veces)" } ?: "Ninguno"

            val pTotal = Paragraph("\nTotal de premios concedidos: $totalRegistros", fuenteResumen)
            pTotal.alignment = Element.ALIGN_RIGHT
            document.add(pTotal)

            val pDotacion = Paragraph("Dotación económica total acumulada: ${String.format("%.2f €", totalDotacion)}", fuenteResumen)
            pDotacion.alignment = Element.ALIGN_RIGHT
            document.add(pDotacion)

            val pFrecuente = Paragraph("Premio más frecuente: $premioMasFrecuente", fuenteSubtitulo)
            pFrecuente.alignment = Element.ALIGN_RIGHT
            pFrecuente.spacingBefore = 4f
            document.add(pFrecuente)

            document.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ByteArrayInputStream(out.toByteArray())
    }
}