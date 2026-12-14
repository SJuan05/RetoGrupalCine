/**
 * @author: Aarón García Juan
 * Películas, Géneros, Películas-Géneros, Películas-Personajes
 */
package com.example.reto2Cine.aaron.controller

import com.example.reto2Cine.aaron.model.Pelicula
import com.example.reto2Cine.aaron.service.GeneroService
import com.example.reto2Cine.aaron.service.PeliculaGeneroService
import com.example.reto2Cine.aaron.service.PeliculaPersonajeService
import com.example.reto2Cine.aaron.service.PeliculaService
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class PeliculaController(
    private val service: PeliculaService,
    private val generoService: GeneroService,
    private val peliculaGeneroService: PeliculaGeneroService,
    private val peliculaPersonajeService: PeliculaPersonajeService
) {

    @GetMapping("/aaron")
    fun panelAaron(model: Model): String {
        model.addAttribute("totalPeliculas", service.listarTodas().size)
        model.addAttribute("totalGeneros", generoService.listarTodos().size)
        model.addAttribute("totalPeliculasGeneros", peliculaGeneroService.listarTodas().size)
        model.addAttribute("totalPeliculasPersonajes", peliculaPersonajeService.listarTodas().size)
        return "aaron/panelAaron"
    }

    @GetMapping("/aaron/informe-pdf")
    fun descargarPdf(): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=informe_aaron.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.generarInformePdf())

    @GetMapping("/aaron/peliculas")
    fun listar(model: Model): String {
        model.addAttribute("peliculas", service.listarTodas())
        return "aaron/peliculas"
    }

    @GetMapping("/aaron/peliculas/{id}")
    fun detalle(@PathVariable id: Int, model: Model): String {
        val pelicula = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe la película con ID $id.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("pelicula", pelicula)
        return "aaron/detallePelicula"
    }

    @GetMapping("/aaron/peliculas/nueva")
    fun nueva(model: Model): String {
        model.addAttribute("pelicula", Pelicula())
        model.addAttribute("esEdicion", false)
        return "aaron/formPelicula"
    }

    @GetMapping("/aaron/peliculas/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model): String {
        val pelicula = service.buscarPorId(id) ?: run {
            model.addAttribute("mensajeError", "No existe la película con ID $id.")
            return "aaron/errorPelicula"
        }
        model.addAttribute("pelicula", pelicula)
        model.addAttribute("esEdicion", true)
        return "aaron/formPelicula"
    }

    @PostMapping("/aaron/peliculas/guardar")
    fun guardar(@ModelAttribute pelicula: Pelicula, redirectAttributes: RedirectAttributes): String {
        service.guardar(pelicula)
        redirectAttributes.addFlashAttribute("mensajeOk", "Película guardada correctamente.")
        return "redirect:/aaron/peliculas"
    }

    @PostMapping("/aaron/peliculas/eliminar/{id}")
    fun eliminar(@PathVariable id: Int, redirectAttributes: RedirectAttributes): String {
        service.eliminar(id)
        redirectAttributes.addFlashAttribute("mensajeOk", "Película eliminada correctamente.")
        return "redirect:/aaron/peliculas"
    }

    @PostMapping("/aaron/peliculas/importar")
    fun importar(redirectAttributes: RedirectAttributes): String {
        return try {
            val n = service.importarDesdeCsv()
            redirectAttributes.addFlashAttribute("mensajeOk", "Importadas $n películas desde peliculas.csv.")
            "redirect:/aaron/peliculas"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar CSV: ${e.message}")
            "redirect:/aaron/peliculas"
        }
    }
}