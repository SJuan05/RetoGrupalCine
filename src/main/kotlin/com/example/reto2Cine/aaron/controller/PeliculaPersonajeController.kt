/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.controller

import com.example.reto2Cine.aaron.model.PeliculaPersonaje
import com.example.reto2Cine.aaron.service.PeliculaPersonajeService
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
@RequestMapping("/aaron/peliculas-personajes")
class PeliculaPersonajeController(
    private val service: PeliculaPersonajeService,
    private val peliculaService: PeliculaService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listarTodas())
        return "aaron/peliculasPersonajes"
    }

    @GetMapping("/nueva")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", PeliculaPersonaje())
        model.addAttribute("peliculas", peliculaService.listarTodas())
        model.addAttribute("personajes", service.listarPersonajesSelect())
        model.addAttribute("esEdicion", false)
        return "aaron/formPeliculaPersonaje"
    }

    @GetMapping("/editar/{peliculaId}/{personajeId}")
    fun editar(
        @PathVariable peliculaId: Int,
        @PathVariable personajeId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(peliculaId, personajeId) ?: run {
            model.addAttribute("mensajeError", "Relación Película-Personaje no encontrada.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("peliculas", peliculaService.listarTodas())
        model.addAttribute("personajes", service.listarPersonajesSelect())
        model.addAttribute("esEdicion", true)
        return "aaron/formPeliculaPersonaje"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: PeliculaPersonaje,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Película-Personaje guardada.")
            "redirect:/aaron/peliculas-personajes"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message)
            "redirect:/aaron/peliculas-personajes/nueva"
        }
    }

    @PostMapping("/eliminar/{peliculaId}/{personajeId}")
    fun eliminar(
        @PathVariable peliculaId: Int,
        @PathVariable personajeId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(peliculaId, personajeId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Película-Personaje eliminada.")
        return "redirect:/aaron/peliculas-personajes"
    }
}