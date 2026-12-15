/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.service.FestivalPremioService
import com.example.reto2Cine.julio.service.FestivalService
import com.example.reto2Cine.julio.service.PremioService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/julio/festivales-premios")
class FestivalPremioController(
    private val service: FestivalPremioService,
    private val festivalService: FestivalService,
    private val premioService: PremioService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listar())
        return "julio/festivalesPremios"
    }

    @GetMapping("/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", FestivalPremio())
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("premios", premioService.listar())
        model.addAttribute("esEdicion", false)
        return "julio/formFestivalPremio"
    }

    @GetMapping("/editar/{festivalId}/{premioId}")
    fun editar(
        @PathVariable festivalId: Int,
        @PathVariable premioId: Int,
        model: Model
    ): String {
        val rel = service.buscar(festivalId, premioId) ?: run {
            model.addAttribute("mensajeError", "Relación Festival-Premio no encontrada.")
            return "julio/errorFestival"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("premios", premioService.listar())
        model.addAttribute("esEdicion", true)
        return "julio/formFestivalPremio"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: FestivalPremio,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Festival-Premio guardada.")
            "redirect:/julio/festivales-premios"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message)
            "redirect:/julio/festivales-premios/nuevo"
        }
    }

    @GetMapping("/borrar/{festivalId}/{premioId}")
    fun borrar(
        @PathVariable festivalId: Int,
        @PathVariable premioId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.borrar(festivalId, premioId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Festival-Premio eliminada.")
        return "redirect:/julio/festivales-premios"
    }
}