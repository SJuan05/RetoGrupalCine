package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.Premio
import com.example.reto2Cine.julio.service.PremioService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
@Controller
class PremioController(private val premioService: PremioService) {

    //LISTAR
    @GetMapping("/premios")
    fun listarPremios(model: Model): String {
        model.addAttribute("premios", premioService.listar())
        return "julio/premios"
    }

    //DETALLE
    @GetMapping("/premio/{id}")
    fun verPremio(@PathVariable id: Int, model: Model): String {
        val premio = premioService.buscar(id) ?: return "julio/errorPremio"
        model.addAttribute("premio", premio)
        return "julio/detallePremio"
    }

    //FORMULARIO NUEVO PREMIO
    @GetMapping("/premios/nuevo")
    fun nuevoPremio(model: Model): String {
        model.addAttribute("premio", Premio())
        model.addAttribute("titulo", "Nuevo Premio")
        return "julio/formPremio"
    }

    //FORMULARIO EDITAR PREMIO
    @GetMapping("/premios/editar/{id}")
    fun editarPremio(@PathVariable id: Int, model: Model): String {
        val premio = premioService.buscar(id) ?: return "redirect:/premios"
        model.addAttribute("premio", premio)
        model.addAttribute("titulo", "Editar Premio")
        return "julio/formPremio"
    }

    //GUARDADO
    @PostMapping("/premios/guardar")
    fun guardarPremio(@ModelAttribute premio: Premio): String {
        premioService.guardar(premio)
        return "redirect:/premios"
    }

    //BORRADO
    @GetMapping("/premios/borrar/{id}")
    fun borrarPremio(@PathVariable id: Int): String {
        premioService.borrar(id)
        return "redirect:/premios"
    }

    //IMPORTAR DESDE CSV
    @PostMapping("/premios/importar")
    fun importarCsv(redirectAttributes: RedirectAttributes): String {
        val importado = premioService.importarCsv()
        if (importado) {
            redirectAttributes.addFlashAttribute("mensaje", "Premios importados correctamente desde premios.csv.")
        } else {
            redirectAttributes.addFlashAttribute("alerta", "La tabla ya contiene datos. Usa 'Reimportar' si deseas sobrescribirlos.")
        }
        return "redirect:/premios"
    }

    //REIMPORTAR DESDE CSV
    @PostMapping("/premios/reimportar")
    fun reimportarCsv(redirectAttributes: RedirectAttributes): String {
        premioService.reimportarCsv()
        redirectAttributes.addFlashAttribute("mensaje", "Datos reimportados limpiamente desde premios.csv.")
        return "redirect:/premios"
    }
}