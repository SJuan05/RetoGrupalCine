package com.example.reto2Cine.julio.controller

import com.example.reto2Cine.julio.model.FestivalGenero
import com.example.reto2Cine.julio.service.FestivalGeneroService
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
@RequestMapping("/festivales-generos")
class FestivalGeneroController(
    private val service: FestivalGeneroService,
    private val festivalService: FestivalService
) {

    //LISTADO CON JOIN
    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("relaciones", service.listar())
        return "julio/festivalesGeneros"
    }

    //FORMULARIO NUEVA RELACIÓN FESTIVAL - GÉNERO
    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("relacion", FestivalGenero())
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("generos", service.listarGeneros())
        return "julio/formFestivalGenero"
    }

    //PROCESAR ALTA
    @PostMapping("/crear")
    fun crear(
        @ModelAttribute relacion: FestivalGenero,
        redirectAttributes: RedirectAttributes
    ): String {
        val creado = service.crear(relacion)
        if (!creado) {
            redirectAttributes.addFlashAttribute("alerta", "Ese género ya está asociado a ese festival.")
        }
        return "redirect:/festivales-generos"
    }

    //FORMULARIO EDITAR SOLO EL ATRIBUTO PROPIO (peso_programacion)
    @GetMapping("/editar/{idFestival}/{idGenero}")
    fun editar(
        @PathVariable idFestival: Int,
        @PathVariable idGenero: Int,
        model: Model
    ): String {
        val relacion = service.buscar(idFestival, idGenero) ?: return "redirect:/festivales-generos"
        val festival = festivalService.buscar(idFestival)
        val genero = service.listarGeneros().find { it.id == idGenero }

        model.addAttribute("relacion", relacion)
        model.addAttribute("nombreFestival", festival?.nombre ?: "")
        model.addAttribute("nombreGenero", genero?.nombre ?: "")
        return "julio/editarFestivalGenero"
    }

    //PROCESAR ACTUALIZACIÓN DEL ATRIBUTO
    @PostMapping("/actualizar")
    fun actualizar(@ModelAttribute relacion: FestivalGenero): String {
        service.actualizarAtributo(relacion)
        return "redirect:/festivales-generos"
    }

    //BORRAR RELACIÓN
    @GetMapping("/borrar/{idFestival}/{idGenero}")
    fun borrar(
        @PathVariable idFestival: Int,
        @PathVariable idGenero: Int
    ): String {
        service.borrar(idFestival, idGenero)
        return "redirect:/festivales-generos"
    }
}