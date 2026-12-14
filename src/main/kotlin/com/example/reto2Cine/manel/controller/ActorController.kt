package com.example.reto2Cine.manel.controller
/**
 * @author Manel Ortiz Queral
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
import com.example.reto2Cine.manel.model.Actor
import com.example.reto2Cine.manel.service.ActorService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import com.example.reto2Cine.manel.repository.ActorRepository

@Controller
class ActorController (private val actorService: ActorService){

// 1. LISTAR
    @GetMapping("/actores")
    fun listarActores(model: Model): String {
        model.addAttribute("actores", actorService.listar())
        return "manel/actores"
    }

// 2. DETALLE
    @GetMapping("/actor/{id_actor}")
    fun verActor(@PathVariable id_actor: Int, model: Model): String {
        val actor = actorService.buscar(id_actor) ?: return "manel/errorActor"
        model.addAttribute("actor", actor)
        return "manel/detalleActor"
    }

// 3. FORMULARIO NUEVO ACTOR (pasa un objeto vacío con ID 0)
    @GetMapping("/actores/nuevo")
    fun nuevoActor(model: Model): String {
        val actorVacio = Actor(0, "", "", 0, "", 0.0)
        model.addAttribute("actor", actorVacio)
        model.addAttribute("titulo", "Nuevo Actor")
        return "manel/formActor"
    }

// 4. FORMULARIO EDITAR ACTOR (pasa el objeto existente)
    @GetMapping("/actores/editar/{id_actor}")
    fun editarActor(@PathVariable id_actor: Int, model: Model): String {
        val actor = actorService.buscar(id_actor) ?: return "redirect:/actores"
        model.addAttribute("actor", actor)
        model.addAttribute("titulo", "Editar Actor")
        return "manel/formActor"
    }

// 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/actores/guardar")
    fun guardarActor(@ModelAttribute actor: Actor): String {
        actorService.guardar(actor)
        return "redirect:/actores"
    }

// 6. PROCESAR BORRADO
    @GetMapping("/actores/borrar/{id_actor}")
    fun borrarActor(@PathVariable id_actor: Int): String {
        actorService.borrar(id_actor)
        return "redirect:/actores"
    }
}
