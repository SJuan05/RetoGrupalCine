/**
 * @author: Manel Ortiz Queral
 * Actores, Personajes, Actores-Personajes, Actores-Premios
 */
package com.example.reto2Cine.manel.controller

import com.example.reto2Cine.manel.model.ActorPremio
import com.example.reto2Cine.manel.service.ActorPremioService
import com.example.reto2Cine.manel.service.ActorService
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
@RequestMapping("/actores-premios")
class ActorPremioController(
    private val service: ActorPremioService,
    private val actorService: ActorService,
    private val premioService: PremioService
) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listarTodas())
        return "manel/actoresPremios"
    }

    @GetMapping("/nueva")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", ActorPremio())
        model.addAttribute("actores", actorService.listarTodas())
        model.addAttribute("premios", premioService.listarTodas())
        model.addAttribute("esEdicion", false)
        return "manel/formActorPremio"
    }

    @GetMapping("/editar/{actorId}/{premioId}")
    fun editar(
        @PathVariable actorId: Int,
        @PathVariable premioId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(actorId, premioId) ?: run {
            model.addAttribute("mensajeError", "Relación Actor-Premio no encontrada.")
            return "manel/errorActor"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("esEdicion", true)
        return "manel/formActorPremio"
    }

    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute relacion: ActorPremio,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensajeOk", "Relación Actor-Premio guardada correctamente.")
            "redirect:/actores-premios"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", e.message ?: "No se pudo guardar la relación.")
            "redirect:/actores-premios/nueva"
        }
    }

    @PostMapping("/eliminar/{actorId}/{premioId}")
    fun eliminar(
        @PathVariable actorId: Int,
        @PathVariable premioId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(actorId, premioId)
        redirectAttributes.addFlashAttribute("mensajeOk", "Relación Actor-Premio eliminada.")
        return "redirect:/actores-premios"
    }
}
