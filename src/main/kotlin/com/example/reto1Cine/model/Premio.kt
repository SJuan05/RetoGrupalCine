package com.example.reto1Cine.model
/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class Premio(
    var id: Int = 0,
    var nombre: String = "",
    var categoria: String = "",
    var dotacion: Double = 0.0,
    var organizador: String = "",
    var foto: String = ""
)