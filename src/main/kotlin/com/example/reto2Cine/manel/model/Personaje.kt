package com.example.reto2Cine.manel.model
/**
 * @author Manel Ortiz Queral
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class Personaje (
    var id_personaje: Int,
    var nombre: String,
    var rol: String,
    var lineas_guion: Int,
    var foto: String,
    var minutos_en_pantalla: Double
)
