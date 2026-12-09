package com.jlara.ejemplorv26v2

import android.content.Context

object FrutaProvider {
    fun cargarLista(context: Context): MutableList<Fruta> {
        return mutableListOf(
            Fruta(
                id = 1,
                nombre = context.getString(R.string.fruta_fresas_nombre),
                descripcion = context.getString(R.string.fruta_fresas_desc),
                imagen = R.drawable.strawberry_bg,
                precioPorKilo = 5.99,
                origen = context.getString(R.string.fruta_fresas_origen),
                temporada = context.getString(R.string.fruta_fresas_temporada),
                color = context.getString(R.string.fruta_fresas_color),
                valorNutricional = context.getString(R.string.fruta_fresas_valor)
            ),
            Fruta(
                id = 2,
                nombre = context.getString(R.string.fruta_manzanas_nombre),
                descripcion = context.getString(R.string.fruta_manzanas_desc),
                imagen = R.drawable.apple_bg,
                precioPorKilo = 2.49,
                origen = context.getString(R.string.fruta_manzanas_origen),
                temporada = context.getString(R.string.fruta_manzanas_temporada),
                color = context.getString(R.string.fruta_manzanas_color),
                valorNutricional = context.getString(R.string.fruta_manzanas_valor)
            ),
            Fruta(
                id = 3,
                nombre = context.getString(R.string.fruta_peras_nombre),
                descripcion = context.getString(R.string.fruta_peras_desc),
                imagen = R.drawable.pear_bg,
                precioPorKilo = 2.89,
                origen = context.getString(R.string.fruta_peras_origen),
                temporada = context.getString(R.string.fruta_peras_temporada),
                color = context.getString(R.string.fruta_peras_color),
                valorNutricional = context.getString(R.string.fruta_peras_valor)
            ),
            Fruta(
                id = 4,
                nombre = context.getString(R.string.fruta_bananas_nombre),
                descripcion = context.getString(R.string.fruta_bananas_desc),
                imagen = R.drawable.banana_bg,
                precioPorKilo = 2.99,
                origen = context.getString(R.string.fruta_bananas_origen),
                temporada = context.getString(R.string.fruta_bananas_temporada),
                color = context.getString(R.string.fruta_bananas_color),
                valorNutricional = context.getString(R.string.fruta_bananas_valor)
            ),
            Fruta(
                id = 5,
                nombre = context.getString(R.string.fruta_cerezas_nombre),
                descripcion = context.getString(R.string.fruta_cerezas_desc),
                imagen = R.drawable.cherry_bg,
                precioPorKilo = 7.49,
                origen = context.getString(R.string.fruta_cerezas_origen),
                temporada = context.getString(R.string.fruta_cerezas_temporada),
                color = context.getString(R.string.fruta_cerezas_color),
                valorNutricional = context.getString(R.string.fruta_cerezas_valor)
            ),
            Fruta(
                id = 6,
                nombre = context.getString(R.string.fruta_naranjas_nombre),
                descripcion = context.getString(R.string.fruta_naranjas_desc),
                imagen = R.drawable.orange_bg,
                precioPorKilo = 1.99,
                origen = context.getString(R.string.fruta_naranjas_origen),
                temporada = context.getString(R.string.fruta_naranjas_temporada),
                color = context.getString(R.string.fruta_naranjas_color),
                valorNutricional = context.getString(R.string.fruta_naranjas_valor)
            ),
            Fruta(
                id = 7,
                nombre = context.getString(R.string.fruta_frambuesas_nombre),
                descripcion = context.getString(R.string.fruta_frambuesas_desc),
                imagen = R.drawable.raspberry_bg,
                precioPorKilo = 6.49,
                origen = context.getString(R.string.fruta_frambuesas_origen),
                temporada = context.getString(R.string.fruta_frambuesas_temporada),
                color = context.getString(R.string.fruta_frambuesas_color),
                valorNutricional = context.getString(R.string.fruta_frambuesas_valor)
            )
        )
    }
}
