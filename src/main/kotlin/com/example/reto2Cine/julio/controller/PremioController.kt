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
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/julio/premios")
class PremioController(private val service: PremioService) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("premios", service.listar())
        return "julio/premios"
    }

    @GetMapping("/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val premio = service.buscar(id) ?: run {
            model.addAttribute("mensajeError", "No existe el premio con ID $id.")
            return "julio/errorFestival"
        }
        model.addAttribute("premio", premio)
        return "julio/detallePremio"
    }

    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("premio", Premio())
        model.addAttribute("esEdicion", false)
        return "julio/formPremio"
    }

    @GetMapping("/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val premio = service.buscar(id) ?: run {
            model.addAttribute("mensajeError", "No existe el premio con ID $id.")
            return "julio/errorFestival"
        }
        model.addAttribute("premio", premio)
        model.addAttribute("esEdicion", true)
        return "julio/formPremio"
    }

    @PostMapping("/guardar")
    fun guardar(@ModelAttribute premio: Premio, redirectAttributes: RedirectAttributes): String {
        service.guardar(premio)
        redirectAttributes.addFlashAttribute("mensajeOk", "Premio guardado correctamente.")
        return "redirect:/julio/premios"
    }

    @GetMapping("/borrar/{id}")
    fun borrar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.borrar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Premio eliminado correctamente.")
        return "redirect:/julio/premios"
    }

    @PostMapping("/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n premios desde premios.csv.")
            "redirect:/julio/premios"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/julio/premios"
        }
    }
}