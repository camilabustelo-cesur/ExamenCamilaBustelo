package cbustelo.ExamenBustelo

object CuidadoMascotaProvider {
    fun cargarLista(): MutableList<CuidadoMascota> {
        return mutableListOf(
            CuidadoMascota(
                id = 1,
                nombreMascota = "Luna",
                tipoCuidado = "Paseo",
                notas = "Paseo por el parque y llevar su pelota favorita.",
                fecha = "12/12/2026",
                hora = "09:00",
                imagenRecurso = R.drawable.ilustracion_perro,
                realizado = false
            ),
            CuidadoMascota(
                id = 2,
                nombreMascota = "Milo",
                tipoCuidado = "Alimentación",
                notas = "Ración de comida húmeda y agua fresca.",
                fecha = "12/12/2026",
                hora = "13:30",
                imagenRecurso = R.drawable.ilustracion_gato,
                realizado = false
            ),
            CuidadoMascota(
                id = 3,
                nombreMascota = "Nube",
                tipoCuidado = "Veterinario",
                notas = "Revisión rutinaria. Llevar su cartilla.",
                fecha = "14/12/2026",
                hora = "17:00",
                imagenRecurso = R.drawable.ilustracion_conejo,
                realizado = false
            ),
            CuidadoMascota(
                id = 4,
                nombreMascota = "Luna",
                tipoCuidado = "Medicación",
                notas = "Dosis de ejemplo marcada como realizada.",
                fecha = "10/12/2026",
                hora = "08:00",
                imagenRecurso = R.drawable.ilustracion_perro,
                realizado = true
            ),
            CuidadoMascota(
                id = 5,
                nombreMascota = "Kiwi",
                tipoCuidado = "Alimentación",
                notas = "Fruta fresca y agua limpia para el loro.",
                fecha = "13/12/2026",
                hora = "10:15",
                imagenRecurso = R.drawable.ilustracion_loro,
                realizado = false
            ),
            CuidadoMascota(
                id = 6,
                nombreMascota = "Tina",
                tipoCuidado = "Higiene",
                notas = "Limpiar el terrario y comprobar la zona de calor.",
                fecha = "09/12/2026",
                hora = "19:00",
                imagenRecurso = R.drawable.ilustracion_tortuga,
                realizado = true
            ),
            CuidadoMascota(
                id = 7,
                nombreMascota = "Chispa",
                tipoCuidado = "Juego",
                notas = "Un rato de actividad en su espacio seguro.",
                fecha = "15/12/2026",
                hora = "18:45",
                imagenRecurso = R.drawable.ilustracion_hamster,
                realizado = false
            )
        )
    }
}
