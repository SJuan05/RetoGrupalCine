/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.controller

import com.example.reto2Cine.manel.model.Actor
import com.example.reto2Cine.manel.service.ActorPersonajeService
import com.example.reto2Cine.manel.service.ActorPremioService
import com.example.reto2Cine.manel.service.ActorService
import com.example.reto2Cine.manel.service.PersonajeService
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
class ActorController(
    private val service: ActorService,
    private val personajeService: PersonajeService,
    private val actorPersonajeService: ActorPersonajeService,
    private val actorPremioService: ActorPremioService
) {

    @GetMapping("/manel")
    fun panelManel(model: Model): String {
        model.addAttribute("totalActores", service.listarTodas().size)
        model.addAttribute("totalPersonajes", personajeService.listarTodas().size)
        model.addAttribute("totalActoresPersonajes", actorPersonajeService.listarTodas().size)
        model.addAttribute("totalActoresPremios", actorPremioService.listarTodas().size)
        return "manel/panelManel"
    }

    @GetMapping("/manel/informe-pdf")
    fun descargarPdf(): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=informe_manel.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.generarInformePdf())

    @GetMapping("/actores")
    fun listar(model: Model): String {
        model.addAttribute("actores", service.listarTodas())
        return "manel/actores"
    }

    @GetMapping("/actor/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val actor = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el actor con ID $id.")
            return "manel/errorActor"
        }
        model.addAttribute("actor", actor)
        return "manel/detalleActor"
    }

    @GetMapping("/actores/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("actor", Actor())
        model.addAttribute("esEdicion", false)
        return "manel/formActor"
    }

    @GetMapping("/actores/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val actor = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el actor con ID $id.")
            return "manel/errorActor"
        }
        model.addAttribute("actor", actor)
        model.addAttribute("esEdicion", true)
        return "manel/formActor"
    }

    @PostMapping("/actores/guardar")
    fun guardar(@ModelAttribute actor: Actor, redirectAttributes: RedirectAttributes): String {
        service.guardar(actor)
        redirectAttributes.addFlashAttribute("mensajeOk", "Actor guardado correctamente.")
        return "redirect:/actores"
    }

    @PostMapping("/actores/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Actor eliminado correctamente.")
        return "redirect:/actores"
    }

    @PostMapping("/actores/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n actores desde actores.csv.")
            "redirect:/actores"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/actores"
        }
    }

    @PostMapping("/actores/reimportar")
    fun reimportar(redirectAttributes: RedirectAttributes): String = importar(redirectAttributes)
}
