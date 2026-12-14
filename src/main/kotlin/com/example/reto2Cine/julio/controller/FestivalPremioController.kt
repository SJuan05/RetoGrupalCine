package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.FestivalPremio
import com.example.reto2Cine.julio.service.FestivalPremioService
import com.example.reto2Cine.julio.service.FestivalService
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
@RequestMapping("/festivales-premios")
class FestivalPremioController(
    private val service: FestivalPremioService,
    private val festivalService: FestivalService,
    private val premioService: PremioService
) {

    //LISTADO CON JOIN Y FILTRO OPCIONAL POR FESTIVAL
    @GetMapping
    fun listar(
        @RequestParam(name = "idFestival", required = false) idFestival: Int?,
        model: Model
    ): String {
        val todas = service.listar()
        val filtradas = if (idFestival != null) {
            todas.filter { it.id_festival == idFestival }
        } else {
            todas
        }

        model.addAttribute("relaciones", filtradas)
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("idFestivalSeleccionado", idFestival)
        return "julio/festivalesPremios"
    }

    //FORMULARIO NUEVA CONCESIÓN DE PREMIO
    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("relacion", FestivalPremio())
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("premios", premioService.listar())
        return "julio/formFestivalPremio"
    }

    //PROCESAR ALTA
    @PostMapping("/crear")
    fun crear(
        @ModelAttribute relacion: FestivalPremio,
        redirectAttributes: RedirectAttributes
    ): String {
        val creado = service.crear(relacion)
        if (!creado) {
            redirectAttributes.addFlashAttribute("alerta", "Ese premio ya está asignado a ese festival.")
        }
        return "redirect:/festivales-premios"
    }

    //FORMULARIO EDITAR SOLO EL ATRIBUTO PROPIO (anio_concesion)
    @GetMapping("/editar/{idFestival}/{idPremio}")
    fun editar(
        @PathVariable idFestival: Int,
        @PathVariable idPremio: Int,
        model: Model
    ): String {
        val relacion = service.buscar(idFestival, idPremio) ?: return "redirect:/festivales-premios"
        val festival = festivalService.buscar(idFestival)
        val premio = premioService.buscar(idPremio)

        model.addAttribute("relacion", relacion)
        model.addAttribute("nombreFestival", festival?.nombre ?: "")
        model.addAttribute("nombrePremio", premio?.nombre ?: "")
        return "julio/editarFestivalPremio"
    }

    //PROCESAR ACTUALIZACIÓN DEL ATRIBUTO
    @PostMapping("/actualizar")
    fun actualizar(@ModelAttribute relacion: FestivalPremio): String {
        service.actualizarAtributo(relacion)
        return "redirect:/festivales-premios"
    }

    //BORRAR RELACIÓN
    @GetMapping("/borrar/{idFestival}/{idPremio}")
    fun borrar(
        @PathVariable idFestival: Int,
        @PathVariable idPremio: Int
    ): String {
        service.borrar(idFestival, idPremio)
        return "redirect:/festivales-premios"
    }
}