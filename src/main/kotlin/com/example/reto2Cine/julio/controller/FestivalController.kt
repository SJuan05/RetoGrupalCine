package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.Festival
import com.example.reto2Cine.julio.service.FestivalService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Controller
class FestivalController(private val festivalService: FestivalService) {

    //LISTAR
    @GetMapping("/festivales")
    fun listarFestivales(model: Model): String {
        model.addAttribute("festivales", festivalService.listar())
        return "julio/festivales"
    }

    //DETALLE
    @GetMapping("/festival/{id}")
    fun verFestival(@PathVariable id: Int, model: Model): String {
        val festival = festivalService.buscar(id) ?: return "julio/errorFestival"
        model.addAttribute("festival", festival)
        return "julio/detalleFestival"
    }

    //FORMULARIO NUEVO FESTIVAL
    @GetMapping("/festivales/nuevo")
    fun nuevoFestival(model: Model): String {
        model.addAttribute("festival", Festival())
        model.addAttribute("titulo", "Nuevo Festival")
        return "julio/formFestival"
    }

    //FORMULARIO EDITAR FESTIVAL
    @GetMapping("/festivales/editar/{id}")
    fun editarFestival(@PathVariable id: Int, model: Model): String {
        val festival = festivalService.buscar(id) ?: return "redirect:/festivales"
        model.addAttribute("festival", festival)
        model.addAttribute("titulo", "Editar Festival")
        return "julio/formFestival"
    }

    //GUARDADO (Crear o Editar con patrón PRG)
    @PostMapping("/festivales/guardar")
    fun guardarFestival(@ModelAttribute festival: Festival): String {
        festivalService.guardar(festival)
        return "redirect:/festivales"
    }

    //BORRADO
    @GetMapping("/festivales/borrar/{id}")
    fun borrarFestival(@PathVariable id: Int): String {
        festivalService.borrar(id)
        return "redirect:/festivales"
    }

    //IMPORTAR DESDE CSV (solo si la tabla está vacía)
    @PostMapping("/festivales/importar")
    fun importarCsv(redirectAttributes: RedirectAttributes): String {
        val importado = festivalService.importarCsv()
        if (importado) {
            redirectAttributes.addFlashAttribute("mensaje", "Festivales importados correctamente desde festivales.csv.")
        } else {
            redirectAttributes.addFlashAttribute("alerta", "La tabla ya contiene datos. Usa 'Reimportar' si deseas sobrescribirlos.")
        }
        return "redirect:/festivales"
    }

    //REIMPORTAR DESDE CSV (borra y recarga desde cero)
    @PostMapping("/festivales/reimportar")
    fun reimportarCsv(redirectAttributes: RedirectAttributes): String {
        festivalService.reimportarCsv()
        redirectAttributes.addFlashAttribute("mensaje", "Datos reimportados limpiamente desde festivales.csv.")
        return "redirect:/festivales"
    }
}