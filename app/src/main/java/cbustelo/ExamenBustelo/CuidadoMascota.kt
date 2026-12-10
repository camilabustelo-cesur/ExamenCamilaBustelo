package cbustelo.ExamenBustelo

import java.io.Serializable

/*
 * Registro de un cuidado de mascota.
 * realizado = false -> pendiente; realizado = true -> realizado.
 * La imagen puede ser un recurso drawable (datos de ejemplo) o una Uri
 * elegida por el usuario en el formulario de alta (imagenUri).
 */
data class CuidadoMascota(
    val id: Long,
    val nombreMascota: String,
    val tipoCuidado: String,
    val notas: String,
    val fecha: String,
    val hora: String,
    val imagenRecurso: Int = 0,
    val imagenUri: String? = null,
    var realizado: Boolean = false,
) : Serializable {
    /** Lo que se le pasa a Glide: la Uri si existe, si no el recurso, y si no hay imagen una por defecto. */
    fun imagenModelo(): Any =
        imagenUri ?: imagenRecurso.takeIf { it != 0 } ?: R.drawable.no_imagen
}
