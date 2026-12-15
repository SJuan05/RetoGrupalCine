/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.FestivalGenero
import com.example.reto2Cine.julio.service.FestivalGeneroService
import com.example.reto2Cine.julio.service.FestivalService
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
@RequestMapping("/julio/festivales-generos")
class FestivalGeneroController(
    private val service: FestivalGeneroService,
    private val festivalService: FestivalService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listar())
        return "julio/festivalesGeneros"
    }

    @GetMapping("/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", FestivalGenero())
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("generos", service.listarGenerosSelect())
        model.addAttribute("esEdicion", false)
        return "julio/formFestivalGenero"
    }

    @GetMapping("/editar/{festivalId}/{generoId}")
    fun editar(
        @PathVariable festivalId: Int,
        @PathVariable generoId: Int,
        model: Model
    ): String {
        val rel = service.buscar(festivalId, generoId) ?: run {
            model.addAttribute("mensajeError", "Relación Festival-Género no encontrada.")
            return "julio/errorFestival"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("generos", service.listarGenerosSelect())
        model.addAttribute("esEdicion", true)
        return "julio/formFestivalGenero"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: FestivalGenero,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Festival-Género guardada.")
            "redirect:/julio/festivales-generos"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message)
            "redirect:/julio/festivales-generos/nuevo"
        }
    }

    @GetMapping("/borrar/{festivalId}/{generoId}")
    fun borrar(
        @PathVariable festivalId: Int,
        @PathVariable generoId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.borrar(festivalId, generoId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Festival-Género eliminada.")
        return "redirect:/julio/festivales-generos"
    }
}