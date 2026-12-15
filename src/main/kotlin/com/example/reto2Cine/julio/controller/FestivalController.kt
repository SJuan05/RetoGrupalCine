/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.service.FestivalGeneroService
import com.example.reto2Cine.julio.service.FestivalPremioService
import com.example.reto2Cine.julio.service.FestivalService
import com.example.reto2Cine.julio.service.PremioService
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/julio")
class FestivalController(
    private val service: FestivalService,
    private val premioService: PremioService,
    private val festivalGeneroService: FestivalGeneroService,
    private val festivalPremioService: FestivalPremioService
) {

    @GetMapping("", "/")
    fun panelJulio(model: Model): String {
        model.addAttribute("totalFestivales", service.listar().size)
        model.addAttribute("totalPremios", premioService.listar().size)
        model.addAttribute("totalFestivalesGeneros", festivalGeneroService.listar().size)
        model.addAttribute("totalFestivalesPremios", festivalPremioService.listar().size)
        return "julio/panelJulio"
    }

    @GetMapping("/informe-pdf")
    fun descargarPdf(): ResponseEntity<InputStreamResource> {
        val pdfStream = service.generarInformePdf()
        val headers = HttpHeaders()
        headers.add("Content-Disposition", "inline; filename=informe_julio.pdf")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }

    @GetMapping("/festivales")
    fun listar(model: Model): String {
        model.addAttribute("festivales", service.listar())
        return "julio/festivales"
    }

    @GetMapping("/festivales/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val festival = service.buscar(id) ?: run {
            model.addAttribute("mensajeError", "No existe el festival con ID $id.")
            return "julio/errorFestival"
        }
        model.addAttribute("festival", festival)
        return "julio/detalleFestival"
    }

    @GetMapping("/festivales/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("festival", Festival())
        model.addAttribute("esEdicion", false)
        return "julio/formFestival"
    }

    @GetMapping("/festivales/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val festival = service.buscar(id) ?: run {
            model.addAttribute("mensajeError", "No existe el festival con ID $id.")
            return "julio/errorFestival"
        }
        model.addAttribute("festival", festival)
        model.addAttribute("esEdicion", true)
        return "julio/formFestival"
    }

    @PostMapping("/festivales/guardar")
    fun guardar(@ModelAttribute festival: Festival, redirectAttributes: RedirectAttributes): String {
        service.guardar(festival)
        redirectAttributes.addFlashAttribute("mensajeOk", "Festival guardado correctamente.")
        return "redirect:/julio/festivales"
    }

    @GetMapping("/festivales/borrar/{id}")
    fun borrar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.borrar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Festival eliminado correctamente.")
        return "redirect:/julio/festivales"
    }

    @PostMapping("/festivales/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n festivales desde festivales.csv.")
            "redirect:/julio/festivales"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/julio/festivales"
        }
    }
}