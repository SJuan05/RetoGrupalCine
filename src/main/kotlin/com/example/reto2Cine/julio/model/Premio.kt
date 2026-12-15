/**
 * @author: Julio Peris Mazuecos
 * Festivales, Premios, Festivales-Géneros, Festivales-Premios
 */
package com.example.reto2Cine.julio.model

data class Premio(
    var id: Int? = null,
    var nombre: String = "",
    var categoria: String = "",
    var dotacion: Double = 0.0,
    var organizador: String = "",
    var foto: String? = "premio.jpeg"
)