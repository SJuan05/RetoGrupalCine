/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.Premio
import com.example.reto2Cine.julio.service.PremioService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class PremioController(private val service: PremioService) {

    @GetMapping("/premios")
    fun listar(model: Model): String {
        model.addAttribute("premios", service.listarTodas())
        return "julio/premios"
    }

    @GetMapping("/premio/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val premio = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el premio con ID $id.")
            return "julio/errorPremio"
        }
        model.addAttribute("premio", premio)
        return "julio/detallePremio"
    }

    @GetMapping("/premios/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("premio", Premio())
        model.addAttribute("esEdicion", false)
        return "julio/formPremio"
    }

    @GetMapping("/premios/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val premio = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el premio con ID $id.")
            return "julio/errorPremio"
        }
        model.addAttribute("premio", premio)
        model.addAttribute("esEdicion", true)
        return "julio/formPremio"
    }

    @PostMapping("/premios/guardar")
    fun guardar(@ModelAttribute premio: Premio, redirectAttributes: RedirectAttributes): String {
        service.guardar(premio)
        redirectAttributes.addFlashAttribute("mensaje", "Premio guardado correctamente.")
        return "redirect:/premios"
    }

    @PostMapping("/premios/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensaje", "Premio eliminado correctamente.")
        return "redirect:/premios"
    }

    @GetMapping("/premios/borrar/{id}")
    fun borrarGet(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensaje", "Premio eliminado correctamente.")
        return "redirect:/premios"
    }

    @PostMapping("/premios/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val total = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensaje", "Se han importado $total premios desde premios.csv.")
            "redirect:/premios"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("alerta", "Error al importar CSV: ${e.message}")
            "redirect:/premios"
        }
    }

    @PostMapping("/premios/reimportar")
    fun reimportar(redirectAttributes: RedirectAttributes): String = importar(redirectAttributes)
}
