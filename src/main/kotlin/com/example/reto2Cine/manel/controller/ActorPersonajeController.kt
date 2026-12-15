/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.controller

import com.example.reto2Cine.manel.model.ActorPersonaje
import com.example.reto2Cine.manel.service.ActorPersonajeService
import com.example.reto2Cine.manel.service.ActorService
import com.example.reto2Cine.manel.service.PersonajeService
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
@RequestMapping("/actores-personajes")
class ActorPersonajeController(
    private val service: ActorPersonajeService,
    private val actorService: ActorService,
    private val personajeService: PersonajeService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listarTodas())
        return "manel/actoresPersonajes"
    }

    @GetMapping("/nueva")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", ActorPersonaje())
        model.addAttribute("actores", actorService.listarTodas())
        model.addAttribute("personajes", personajeService.listarTodas())
        model.addAttribute("esEdicion", false)
        return "manel/formActorPersonaje"
    }

    @GetMapping("/editar/{actorId}/{personajeId}")
    fun editar(
        @PathVariable actorId: Int,
        @PathVariable personajeId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(actorId, personajeId) ?: run {
            model.addAttribute("mensajeError", "Relación Actor-Personaje no encontrada.")
            return "manel/errorActor"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("esEdicion", true)
        return "manel/formActorPersonaje"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: ActorPersonaje,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Actor-Personaje guardada correctamente.")
            "redirect:/actores-personajes"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message ?: "No se pudo guardar la relación.")
            "redirect:/actores-personajes/nueva"
        }
    }

    @PostMapping("/eliminar/{actorId}/{personajeId}")
    fun eliminar(
        @PathVariable actorId: Int,
        @PathVariable personajeId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(actorId, personajeId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Actor-Personaje eliminada.")
        return "redirect:/actores-personajes"
    }
}
