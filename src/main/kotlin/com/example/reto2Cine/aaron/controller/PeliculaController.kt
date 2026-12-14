package com.example.reto2Cine.aaron.controller

import com.example.reto2Cine.aaron.model.Pelicula
import com.example.reto2Cine.aaron.service.PeliculaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author [Aarón García Juan]
 * Entidad: Peliculas
 */
@Controller
class PeliculaController(private val peliculaService: PeliculaService) {

    @GetMapping("/peliculas")
    fun listarPeliculas(model: Model): String {
        model.addAttribute("peliculas", peliculaService.listar())
        return "peliculas"
    }

    @GetMapping("/peliculas/{id}")
    fun verPelicula(@PathVariable id: Int, model: Model): String {
        val pelicula = peliculaService.buscar(id) ?: return "errorPelicula"
        model.addAttribute("pelicula", pelicula)
        return "detallePelicula"
    }

    @GetMapping("/peliculas/nueva")
    fun nuevaPelicula(model: Model): String {
        val peliculaVacia = Pelicula(0, "", "", 0, 0.0, "")
        model.addAttribute("pelicula", peliculaVacia)
        model.addAttribute("titulo", "Añadir Nueva Película")
        return "formPelicula"
    }

    @GetMapping("/peliculas/editar/{id}")
    fun editarPelicula(@PathVariable id: Int, model: Model): String {
        val pelicula = peliculaService.buscar(id) ?: return "redirect:/peliculas"
        model.addAttribute("pelicula", pelicula)
        model.addAttribute("titulo", "Modificar Película")
        return "formPelicula"
    }

    @PostMapping("/peliculas/guardar")
    fun guardarPelicula(@ModelAttribute pelicula: Pelicula): String {
        peliculaService.guardar(pelicula)
        return "redirect:/peliculas"
    }

    @GetMapping("/peliculas/borrar/{id}")
    fun borrarPelicula(@PathVariable id: Int): String {
        peliculaService.borrar(id)
        return "redirect:/peliculas"
    }
}
