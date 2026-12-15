/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.controller

import com.example.reto2Cine.manel.model.Personaje
import com.example.reto2Cine.manel.service.PersonajeService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class PersonajeController(private val service: PersonajeService) {

    @GetMapping("/personajes")
    fun listar(model: Model): String {
        model.addAttribute("personajes", service.listarTodas())
        return "manel/personajes"
    }

    @GetMapping("/personaje/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val personaje = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el personaje con ID $id.")
            return "manel/errorActor"
        }
        model.addAttribute("personaje", personaje)
        return "manel/detallePersonaje"
    }

    @GetMapping("/personajes/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("personaje", Personaje())
        model.addAttribute("esEdicion", false)
        return "manel/formPersonaje"
    }

    @GetMapping("/personajes/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val personaje = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el personaje con ID $id.")
            return "manel/errorActor"
        }
        model.addAttribute("personaje", personaje)
        model.addAttribute("esEdicion", true)
        return "manel/formPersonaje"
    }

    @PostMapping("/personajes/guardar")
    fun guardar(@ModelAttribute personaje: Personaje, redirectAttributes: RedirectAttributes): String {
        service.guardar(personaje)
        redirectAttributes.addFlashAttribute("mensajeOk", "Personaje guardado correctamente.")
        return "redirect:/personajes"
    }

    @PostMapping("/personajes/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Personaje eliminado correctamente.")
        return "redirect:/personajes"
    }

    @PostMapping("/personajes/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n personajes desde personajes.csv.")
            "redirect:/personajes"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/personajes"
        }
    }

    @PostMapping("/personajes/reimportar")
    fun reimportar(redirectAttributes: RedirectAttributes): String = importar(redirectAttributes)
}
