package com.jlara.ejemplorv26v2

import java.io.Serializable

data class Fruta(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val imagen: Int,
    val precioPorKilo: Double,
    val origen: String,
    val temporada: String,
    val color: String,
    val valorNutricional: String,
    // Indica si la fruta se añadió desde la app (no viene de FrutaProvider).
    val esNueva: Boolean = false,
    // Número usado para generar su nombre ("Nueva fruta N").
    val numeroNueva: Int = 0,
    // Si el usuario cambió el nombre a mano, no debe traducirse.
    val nombrePersonalizado: Boolean = false
): Serializable

