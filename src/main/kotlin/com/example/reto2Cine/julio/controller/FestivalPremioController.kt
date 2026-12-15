/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.service.FestivalPremioService
import com.example.reto2Cine.julio.service.FestivalService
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
@RequestMapping("/festivales-premios")
class FestivalPremioController(
    private val service: FestivalPremioService,
    private val festivalService: FestivalService,
    private val premioService: PremioService
) {

    @GetMapping
    fun listar(
        @RequestParam(name = "idFestival", required = false) idFestival: Int?,
        model: Model
    ): String {
        val todas = service.listarTodas()
        val filtradas = if (idFestival != null) {
            todas.filter { it.festivalId == idFestival }
        } else {
            todas
        }

        model.addAttribute("relaciones", filtradas)
        model.addAttribute("festivales", festivalService.listarTodas())
        model.addAttribute("idFestivalSeleccionado", idFestival)
        return "julio/festivalesPremios"
    }

    @GetMapping("/nuevo")
    fun nueva(model: Model): String {
        model.addAttribute("relacion", FestivalPremio())
        model.addAttribute("festivales", festivalService.listarTodas())
        model.addAttribute("premios", premioService.listarTodas())
        model.addAttribute("esEdicion", false)
        return "julio/formFestivalPremio"
    }

    @GetMapping("/editar/{festivalId}/{premioId}")
    fun editar(
        @PathVariable festivalId: Int,
        @PathVariable premioId: Int,
        model: Model
    ): String {
        val rel = service.buscarPorId(festivalId, premioId) ?: run {
            model.addAttribute("alerta", "Relación Festival-Premio no encontrada.")
            return "julio/errorFestival"
        }
        model.addAttribute("relacion", rel)
        model.addAttribute("nombreFestival", rel.nombreFestival)
        model.addAttribute("nombrePremio", rel.nombrePremio)
        model.addAttribute("esEdicion", true)
        return "julio/editarFestivalPremio"
    }

    @PostMapping("/crear")
    fun guardar(
        @ModelAttribute relacion: FestivalPremio,
        @RequestParam(defaultValue = "false") esEdicion: Boolean,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            service.guardar(relacion, esEdicion)
            redirectAttributes.addFlashAttribute("mensaje", "Concesión de premio guardada correctamente.")
            "redirect:/festivales-premios"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("alerta", e.message ?: "No se pudo guardar la relación.")
            "redirect:/festivales-premios/nuevo"
        }
    }

    @PostMapping("/actualizar")
    fun actualizar(@ModelAttribute relacion: FestivalPremio, redirectAttributes: RedirectAttributes): String {
        service.guardar(relacion, true)
        redirectAttributes.addFlashAttribute("mensaje", "Año de concesión actualizado.")
        return "redirect:/festivales-premios"
    }

    @PostMapping("/borrar/{festivalId}/{premioId}")
    fun eliminarPost(
        @PathVariable festivalId: Int,
        @PathVariable premioId: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        service.eliminar(festivalId, premioId)
        redirectAttributes.addFlashAttribute("mensaje", "Concesión de premio eliminada.")
        return "redirect:/festivales-premios"
    }

    @GetMapping("/borrar/{festivalId}/{premioId}")
    fun eliminarGet(
        @PathVariable festivalId: Int,
        @PathVariable premioId: Int,
        redirectAttributes: RedirectAttributes
    ): String = eliminarPost(festivalId, premioId, redirectAttributes)
}
