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
@RequestMapping("/festivales-generos")
class FestivalGeneroController(
    private val service: FestivalGeneroService,
    private val festivalService: FestivalService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listarTodas())
        return "julio/festivalesGeneros"
    }

    @GetMapping("/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", FestivalGenero())
        model.addAttribute("festivales", festivalService.listarTodas())
        model.addAttribute("generos", service.listarGeneros())
        model.addAttribute("esEdicion", false)
        return "julio/formFestivalGenero"
    }

    @GetMapping("/editar/{festivalId}/{generoId}")
    fun editar(
        @PathVariable festivalId: Int,
        @PathVariable generoId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(festivalId, generoId) ?: run {
            model.addAttribute("alerta", "Relación Festival-Género no encontrada.")
            return "julio/errorFestival"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("nombreFestival", rel.nombreFestival)
        model.addAttribute("nombreGenero", rel.nombreGenero)
        model.addAttribute("esEdicion", true)
        return "julio/editarFestivalGenero"
    }

    @PostMapping("/crear")
    fun guardar(
        @ModelAttribute relacion: FestivalGenero,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensaje", "Relación Festival-Género guardada correctamente.")
            "redirect:/festivales-generos"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("alerta", e.message ?: "No se pudo guardar la relación.")
            "redirect:/festivales-generos/nuevo"
        }
    }

    @PostMapping("/actualizar")
    fun actualizar(@ModelAttribute relacion: FestivalGenero, redirectAttributes: RedirectAttributes): String {
        service.guardar(relacion, true)
        redirectAttributes.addFlashAttribute("mensaje", "Peso de programación actualizado.")
        return "redirect:/festivales-generos"
    }

    @PostMapping("/borrar/{festivalId}/{generoId}")
    fun eliminarPost(
        @PathVariable festivalId: Int,
        @PathVariable generoId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(festivalId, generoId)
        redirectAttributes.addFlashAttribute("mensaje", "Relación Festival-Género eliminada.")
        return "redirect:/festivales-generos"
    }

    @GetMapping("/borrar/{festivalId}/{generoId}")
    fun eliminarGet(
        @PathVariable festivalId: Int,
        @PathVariable generoId: Int,
        redirectAttributes: RedirectAttributes
    ): String = eliminarPost(festivalId, generoId, redirectAttributes)
}
