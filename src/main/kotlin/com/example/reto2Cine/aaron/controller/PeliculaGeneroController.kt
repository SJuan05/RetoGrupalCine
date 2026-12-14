/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.controller

import com.example.reto2Cine.aaron.model.PeliculaGenero
import com.example.reto2Cine.aaron.service.GeneroService
import com.example.reto2Cine.aaron.service.PeliculaGeneroService
import com.example.reto2Cine.aaron.service.PeliculaService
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
@RequestMapping("/aaron/peliculas-generos")
class PeliculaGeneroController(
    private val service: PeliculaGeneroService,
    private val peliculaService: PeliculaService,
    private val generoService: GeneroService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listarTodas())
        return "aaron/peliculasGeneros"
    }

    @GetMapping("/nueva")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", PeliculaGenero())
        model.addAttribute("peliculas", peliculaService.listarTodas())
        model.addAttribute("generos", generoService.listarTodos())
        model.addAttribute("esEdicion", false)
        return "aaron/formPeliculaGenero"
    }

    @GetMapping("/editar/{peliculaId}/{generoId}")
    fun editar(
        @PathVariable peliculaId: Int,
        @PathVariable generoId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(peliculaId, generoId) ?: run {
            model.addAttribute("mensajeError", "Relación Película-Género no encontrada.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("peliculas", peliculaService.listarTodas())
        model.addAttribute("generos", generoService.listarTodos())
        model.addAttribute("esEdicion", true)
        return "aaron/formPeliculaGenero"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: PeliculaGenero,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Película-Género guardada.")
            "redirect:/aaron/peliculas-generos"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message)
            "redirect:/aaron/peliculas-generos/nueva"
        }
    }

    @PostMapping("/eliminar/{peliculaId}/{generoId}")
    fun eliminar(
        @PathVariable peliculaId: Int,
        @PathVariable generoId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(peliculaId, generoId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Película-Género eliminada.")
        return "redirect:/aaron/peliculas-generos"
    }
}