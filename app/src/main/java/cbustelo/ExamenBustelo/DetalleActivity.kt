package cbustelo.ExamenBustelo

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import cbustelo.ExamenBustelo.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private lateinit var cuidadoMascota: CuidadoMascota

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Recibe el cuidado seleccionado en el listado a través del Intent.
        val recibido = intent.getSerializableExtra(MainActivity.EXTRA_CUIDADO, CuidadoMascota::class.java)
        if (recibido == null) {
            finish()
            return
        }
        cuidadoMascota = recibido

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = cuidadoMascota.nombreMascota

        mostrarDatos()

        binding.btnConfirmar.setOnClickListener { confirmar() }
    }

    private fun mostrarDatos() {
        Glide.with(this)
            .load(cuidadoMascota.imagenModelo())
            .placeholder(R.drawable.bg_hero_placeholder)
            .error(R.drawable.no_imagen)
            .fitCenter()
            .into(binding.ivCuidadoMascotaElegida)

        binding.tvDetalle.text = cuidadoMascota.nombreMascota
        binding.tvNombreMascota.text = getString(R.string.nombre_valor, cuidadoMascota.nombreMascota)
        binding.tvTipoCuidado.text = getString(R.string.tipoCuidado, cuidadoMascota.tipoCuidado)
        binding.tvFecha.text = getString(R.string.fecha_valor, cuidadoMascota.fecha)
        binding.tvHora.text = getString(R.string.hora_valor, cuidadoMascota.hora)
        binding.tvNotas.text = getString(
            R.string.notas,
            cuidadoMascota.notas.ifBlank { getString(R.string.sin_notas) }
        )
        binding.tvRealizado.text = getString(R.string.status, estadoTexto())
        binding.btnConfirmar.text = getString(
            if (cuidadoMascota.realizado) R.string.marcar_pendiente else R.string.realizado
        )
    }

    private fun estadoTexto(): String =
        getString(if (cuidadoMascota.realizado) R.string.estado_realizado else R.string.estado_pendiente)

    /** El usuario confirma el cambio de estado y se vuelve a Main con el registro guardado. */
    private fun confirmar() {
        val nuevoEstado = !cuidadoMascota.realizado
        val mensaje = getString(
            if (nuevoEstado) R.string.confirmar_realizado else R.string.confirmar_pendiente,
            cuidadoMascota.nombreMascota
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.confirmar)
            .setMessage(mensaje)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val actualizado = cuidadoMascota.copy(realizado = nuevoEstado)
                setResult(RESULT_OK, Intent().putExtra(MainActivity.EXTRA_CUIDADO, actualizado))
                finish()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
