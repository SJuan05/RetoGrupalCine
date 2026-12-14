package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.service.FestivalPremioService
import com.example.reto2Cine.julio.service.FestivalService
import com.example.reto2Cine.julio.service.PdfService
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Controller
class PdfController(
    private val pdfService: PdfService,
    private val festivalPremioService: FestivalPremioService,
    private val festivalService: FestivalService
) {

    @GetMapping("/festivales-premios/informe-pdf")
    fun descargarInformePdf(
        @RequestParam(name = "idFestival", required = false) idFestival: Int?
    ): ResponseEntity<InputStreamResource> {
        val todas = festivalPremioService.listar()
        val datosInforme = if (idFestival != null) {
            todas.filter { it.id_festival == idFestival }
        } else {
            todas
        }

        val nombreFiltro = idFestival?.let { festivalService.buscar(it)?.nombre }
        val pdfStream = pdfService.generarInformePremiosPorFestival(datosInforme, nombreFiltro)

        val nombreArchivo = if (idFestival != null) "informe_festival_$idFestival.pdf" else "informe_festivales_premios.pdf"
        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=$nombreArchivo")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }
}