package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.service.FestivalService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author [Julio Peris Mazuecos]
 * Entidad: Festivales
 */
@Controller
class FestivalController(private val festivalService: FestivalService) {

    @GetMapping("/festivales")
    fun listarFestivales(model: Model): String {
        model.addAttribute("festivales", festivalService.listar())
        return "festivales"
    }

    @GetMapping("/festivales/{id}")
    fun verFestival(@PathVariable id: Int, model: Model): String {
        val festival = festivalService.buscar(id) ?: return "errorFestival"
        model.addAttribute("festival", festival)
        return "detalleFestival"
    }

    @GetMapping("/festivales/nuevo")
    fun nuevoFestival(model: Model): String {
        val festivalVacio = Festival(0, "", "", "", 0, "")
        model.addAttribute("festival", festivalVacio)
        model.addAttribute("titulo", "Añadir Nuevo Festival")
        return "formFestival"
    }

    @GetMapping("/festivales/editar/{id}")
    fun editarFestival(@PathVariable id: Int, model: Model): String {
        val festival = festivalService.buscar(id) ?: return "redirect:/festivales"
        model.addAttribute("festival", festival)
        model.addAttribute("titulo", "Modificar Festival")
        return "formFestival"
    }

    @PostMapping("/festivales/guardar")
    fun guardarFestival(@ModelAttribute festival: Festival): String {
        festivalService.guardar(festival)
        return "redirect:/festivales"
    }

    @GetMapping("/festivales/borrar/{id}")
    fun borrarFestival(@PathVariable id: Int): String {
        festivalService.borrar(id)
        return "redirect:/festivales"
    }
}
