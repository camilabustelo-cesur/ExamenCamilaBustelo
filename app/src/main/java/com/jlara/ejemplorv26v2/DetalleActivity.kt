package com.jlara.ejemplorv26v2

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jlara.ejemplorv26v2.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private var fruta: Fruta? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val frutaActual = intent.getSerializableExtra("fruta", Fruta::class.java) ?: return
        fruta = frutaActual

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = frutaActual.nombre

        binding.tvDetalle.text = frutaActual.nombre
        binding.ivFrutaElegida.setImageResource(frutaActual.imagen)
        binding.tvColor.text = getString(R.string.detalle_color, frutaActual.color)
        binding.tvOrigen.text = getString(R.string.detalle_origen, frutaActual.origen)
        binding.tvTemporada.text = getString(R.string.detalle_temporada, frutaActual.temporada)
        binding.tvPrecio.text =
            getString(R.string.detalle_precio, frutaActual.precioPorKilo.toString())
        binding.tvVNutricional.text =
            getString(R.string.detalle_valor_nutricional, frutaActual.valorNutricional)
        binding.tvDescripcion.text =
            getString(R.string.detalle_descripcion, frutaActual.descripcion)

        binding.btnVolver.setOnClickListener {
            devolverResultado(frutaActual)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                devolverResultado(frutaActual)
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            devolverResultado(fruta)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun devolverResultado(fruta: Fruta?) {
        if (fruta != null) {
            setResult(
                RESULT_OK,
                Intent().putExtra("mensaje", getString(R.string.detalle_visto, fruta.nombre))
            )
        }
        finish()
    }
}

