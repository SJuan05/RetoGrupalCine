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
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class FestivalController(
    private val service: FestivalService,
    private val premioService: PremioService,
    private val festivalGeneroService: FestivalGeneroService,
    private val festivalPremioService: FestivalPremioService
) {

    @GetMapping("/julio")
    fun panelJulio(model: Model): String {
        model.addAttribute("totalFestivales", service.listarTodas().size)
        model.addAttribute("totalPremios", premioService.listarTodas().size)
        model.addAttribute("totalFestivalesGeneros", festivalGeneroService.listarTodas().size)
        model.addAttribute("totalFestivalesPremios", festivalPremioService.listarTodas().size)
        return "julio/panelJulio"
    }

    @GetMapping("/julio/informe-pdf")
    fun descargarPdf(): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=informe_julio.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.generarInformePdf())

    @GetMapping("/festivales")
    fun listar(model: Model): String {
        model.addAttribute("festivales", service.listarTodas())
        return "julio/festivales"
    }

    @GetMapping("/festival/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val festival = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el festival con ID $id.")
            return "julio/errorFestival"
        }
        model.addAttribute("festival", festival)
        return "julio/detalleFestival"
    }

    @GetMapping("/festivales/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("festival", Festival())
        model.addAttribute("esEdicion", false)
        return "julio/formFestival"
    }

    @GetMapping("/festivales/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val festival = service.buscarPorId(id) ?: run {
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
        return "redirect:/festivales"
    }

    @PostMapping("/festivales/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Festival eliminado correctamente.")
        return "redirect:/festivales"
    }

    @PostMapping("/festivales/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n festivales desde festivales.csv.")
            "redirect:/festivales"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/festivales"
        }
    }
}
