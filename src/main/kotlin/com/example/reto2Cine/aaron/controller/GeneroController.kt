/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.controller

import com.example.reto2Cine.aaron.model.Genero
import com.example.reto2Cine.aaron.service.GeneroService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/aaron/generos")
class GeneroController(private val service: GeneroService) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("generos", service.listarTodos())
        return "aaron/generos"
    }

    @GetMapping("/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val genero = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el género con ID $id.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("genero", genero)
        return "aaron/detalleGenero"
    }

    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("genero", Genero())
        model.addAttribute("esEdicion", false)
        return "aaron/formGenero"
    }

    @GetMapping("/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val genero = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe el género con ID $id.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("genero", genero)
        model.addAttribute("esEdicion", true)
        return "aaron/formGenero"
    }

    @PostMapping("/guardar")
    fun guardar(@ModelAttribute genero: Genero, redirectAttributes: RedirectAttributes): String {
        service.guardar(genero)
        redirectAttributes.addFlashAttribute("mensajeOk", "Género guardado correctamente.")
        return "redirect:/aaron/generos"
    }

    @PostMapping("/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Género eliminado correctamente.")
        return "redirect:/aaron/generos"
    }

    @PostMapping("/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importados $n géneros desde generos.csv.")
            "redirect:/aaron/generos"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/aaron/generos"
        }
    }
}