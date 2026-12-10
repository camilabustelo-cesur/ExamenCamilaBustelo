package cbustelo.ExamenBustelo

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import cbustelo.ExamenBustelo.adapter.ImagenOpcion
import cbustelo.ExamenBustelo.adapter.ImagenOpcionAdapter
import cbustelo.ExamenBustelo.databinding.DialogSelectorImagenBinding
import cbustelo.ExamenBustelo.databinding.NuevaMascotaBinding
import java.util.Calendar
import java.util.Locale

class NuevaMascotaActivity : AppCompatActivity() {
    private lateinit var binding: NuevaMascotaBinding

    private var fecha: String? = null
    private var hora: String? = null
    // Imagen elegida: o una ilustración (recurso) o una imagen del dispositivo (Uri). Opcional.
    private var imagenRecurso: Int = 0
    private var imagenUri: Uri? = null

    private val ilustraciones = listOf(
        ImagenOpcion(R.drawable.ilustracion_perro, R.string.animal_perro),
        ImagenOpcion(R.drawable.ilustracion_gato, R.string.animal_gato),
        ImagenOpcion(R.drawable.ilustracion_conejo, R.string.animal_conejo),
        ImagenOpcion(R.drawable.ilustracion_loro, R.string.animal_loro),
        ImagenOpcion(R.drawable.ilustracion_tortuga, R.string.animal_tortuga),
        ImagenOpcion(R.drawable.ilustracion_hamster, R.string.animal_hamster),
    )

    // Selector de imágenes del sistema (galería del dispositivo).
    private val seleccionarImagenDispositivo = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // Pedimos permiso persistente para poder seguir mostrando la imagen después.
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            imagenUri = uri
            imagenRecurso = 0
            mostrarVistaPrevia()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = NuevaMascotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.nueva_cuidadomascota)

        savedInstanceState?.let {
            fecha = it.getString(KEY_FECHA)
            hora = it.getString(KEY_HORA)
            imagenUri = it.getString(KEY_URI)?.let(Uri::parse)
            imagenRecurso = it.getInt(KEY_RECURSO, 0)
        }
        fecha?.let { binding.tvFechaElegida.text = it }
        hora?.let { binding.tvHoraElegida.text = it }
        if (imagenUri != null || imagenRecurso != 0) mostrarVistaPrevia()

        binding.btnFecha.setOnClickListener { mostrarDatePicker() }
        binding.btnHora.setOnClickListener { mostrarTimePicker() }
        binding.btnSeleccionarImagen.setOnClickListener { mostrarSelectorImagen() }
        binding.btnGuardar.setOnClickListener { guardar() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_FECHA, fecha)
        outState.putString(KEY_HORA, hora)
        outState.putString(KEY_URI, imagenUri?.toString())
        outState.putInt(KEY_RECURSO, imagenRecurso)
    }

    /**
     * Diálogo con un grid de ilustraciones (perro, gato, conejo, loro, tortuga, hámster),
     * más las opciones "Elegir del dispositivo" y "Cancelar".
     */
    private fun mostrarSelectorImagen() {
        val dialogBinding = DialogSelectorImagenBinding.inflate(layoutInflater)
        lateinit var dialog: AlertDialog

        dialogBinding.rvImagenes.layoutManager = GridLayoutManager(this, 3)
        dialogBinding.rvImagenes.adapter = ImagenOpcionAdapter(ilustraciones) { opcion ->
            imagenRecurso = opcion.recurso
            imagenUri = null
            mostrarVistaPrevia()
            dialog.dismiss()
        }

        dialog = AlertDialog.Builder(this)
            .setTitle(R.string.elegir_imagen)
            .setView(dialogBinding.root)
            .setNeutralButton(R.string.desde_dispositivo) { _, _ ->
                seleccionarImagenDispositivo.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            .setNegativeButton(R.string.cancelar, null)
            .create()
        dialog.show()
    }

    private fun mostrarDatePicker() {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            fecha = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year)
            binding.tvFechaElegida.text = fecha
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun mostrarTimePicker() {
        val c = Calendar.getInstance()
        TimePickerDialog(this, { _, h, m ->
            hora = String.format(Locale.getDefault(), "%02d:%02d", h, m)
            binding.tvHoraElegida.text = hora
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
    }

    private fun mostrarVistaPrevia() {
        Glide.with(this)
            .load(imagenUri ?: imagenRecurso)
            .placeholder(R.drawable.bg_thumb_placeholder)
            .error(R.drawable.no_imagen)
            .fitCenter()
            .into(binding.ivVistaPrevia)
    }

    /**
     * Valida los datos obligatorios (nombre, tipo, fecha y hora); si falta alguno
     * no se crea el registro. Las notas y la imagen son opcionales.
     */
    private fun guardar() {
        val nombre = binding.etNombreMascota.text.toString().trim()
        val tipo = binding.etTipoCuidado.text.toString().trim()
        val notas = binding.etNotas.text.toString().trim()

        binding.tilNombreMascota.error = if (nombre.isEmpty()) getString(R.string.campo_obligatorio) else null
        binding.tilTipoCuidado.error = if (tipo.isEmpty()) getString(R.string.campo_obligatorio) else null

        val fechaSel = fecha
        val horaSel = hora
        if (nombre.isEmpty() || tipo.isEmpty() || fechaSel == null || horaSel == null) {
            Toast.makeText(this, R.string.faltan_datos, Toast.LENGTH_SHORT).show()
            return
        }

        val nuevo = CuidadoMascota(
            id = 0, // MainActivity le asigna el id definitivo
            nombreMascota = nombre,
            tipoCuidado = tipo,
            notas = notas,
            fecha = fechaSel,
            hora = horaSel,
            imagenRecurso = imagenRecurso,
            imagenUri = imagenUri?.toString(),
            realizado = false
        )
        setResult(RESULT_OK, Intent().putExtra(MainActivity.EXTRA_CUIDADO, nuevo))
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        private const val KEY_FECHA = "fecha"
        private const val KEY_HORA = "hora"
        private const val KEY_URI = "uri"
        private const val KEY_RECURSO = "recurso"
    }
}
