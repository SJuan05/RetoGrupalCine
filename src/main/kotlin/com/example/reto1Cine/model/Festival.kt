package com.example.reto1Cine.model
/**
 * @author Julio Peris Mazuecos
 * Entidades: Festivales, Premios, Festivales_Premios, Festivales_Generos
 */
data class Festival(
    var id: Int = 0,
    var nombre: String = "",
    var ciudad: String = "",
    var mes: String = "",
    var edicion: Int = 0,
    var cartel: String = "",
    var foto: String = "",
    var dotacion_acumulada: Double = 0.0
)