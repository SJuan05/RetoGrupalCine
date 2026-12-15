/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.model

data class Festival(
    var id: Int? = null,
    var nombre: String = "",
    var ciudad: String = "",
    var mes: String = "",
    var edicion: Int = 0,
    var cartel: String = "",
    var foto: String? = "img.png",
    var dotacionAcumulada: Double = 0.0
)