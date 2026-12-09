package com.jlara.ejemplorv26v2

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.jlara.ejemplorv26v2.adapter.FrutaAdapter
import com.jlara.ejemplorv26v2.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val listaFrutas: MutableList<Fruta> = mutableListOf()

    private var frutasNuevas: MutableList<Fruta> = mutableListOf()
    private lateinit var adapter: FrutaAdapter
    private lateinit var layoutManager: LinearLayoutManager
    private var positionLongClicked: Int = -1

    private val detalleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val mensaje = result.data?.getStringExtra("mensaje")
            if (!mensaje.isNullOrEmpty()) display(mensaje)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Al cambiar de idioma la actividad se recrea: restauramos la lista tal
        // cual estaba (incluidas las frutas añadidas, editadas o eliminadas)
        // en lugar de volver a cargar siempre la lista inicial del provider.
        @Suppress("DEPRECATION")
        val frutasGuardadas = savedInstanceState
            ?.getSerializable(KEY_LISTA_FRUTAS) as? ArrayList<Fruta>
        if (frutasGuardadas != null) {
            // Regeneramos los textos en el idioma actual (las originales desde
            // FrutaProvider y las nuevas desde los recursos de "añadir fruta").
            listaFrutas.addAll(localizarFrutas(frutasGuardadas))
        } else {
            listaFrutas.addAll(FrutaProvider.cargarLista(this))
        }

        layoutManager = LinearLayoutManager(this)
        binding.rvFrutas.layoutManager = layoutManager
        binding.rvFrutas.setHasFixedSize(true)
        binding.rvFrutas.itemAnimator = DefaultItemAnimator()
       /* binding.rvFrutas.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )*/
        adapter = FrutaAdapter(
            onClickListener = { fruta -> onItemSelected(fruta) },
            onLongClickListener = { position -> positionLongClicked = position }
        )
        binding.rvFrutas.adapter = adapter
        adapter.submitList(listaFrutas.toList())

        setupSwipeRefresh()
    }

    /**
     * Reconstruye los textos localizados de una lista guardada, manteniendo las
     * frutas añadidas por el usuario. Las originales se toman de FrutaProvider
     * (ya en el idioma actual) y las nuevas se regeneran con los recursos
     * "add_fruta_*". Si el usuario renombró una fruta a mano, se respeta.
     */
    private fun localizarFrutas(frutas: List<Fruta>): List<Fruta> {
        val originales = FrutaProvider.cargarLista(this).associateBy { it.id }
        return frutas.map { fruta ->
            val localizada = if (fruta.esNueva) {
                fruta.copy(
                    nombre = getString(R.string.add_fruta_nombre, fruta.numeroNueva),
                    descripcion = getString(R.string.add_fruta_desc),
                    origen = getString(R.string.add_fruta_origen),
                    temporada = getString(R.string.add_fruta_temporada),
                    color = getString(R.string.add_fruta_color),
                    valorNutricional = getString(R.string.add_fruta_valor)
                )
            } else {
                originales[fruta.id] ?: fruta
            }
            if (fruta.nombrePersonalizado) localizada.copy(nombre = fruta.nombre) else localizada
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_LISTA_FRUTAS, ArrayList(listaFrutas))
    }



    private fun onItemSelected(fruta: Fruta) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra("fruta", fruta)
        //startActivity(intent)
        detalleLauncher.launch(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.addFruta -> {
                addFruta()
                true
            }
            R.id.delete -> {
                confirmarBorradoTotal()
                true
            }
            R.id.changeLanguage -> {
                cambiarIdioma()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun cambiarIdioma() {
        val idiomas = listOf("es", "en", "de", "fr", "it", "zh")
        val etiquetas = idiomas.map { tag ->
            Locale.forLanguageTag(tag).getDisplayName(Locale.forLanguageTag(tag))
                .replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }.toTypedArray()

        val actual = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            .substringBefore("-")
        val seleccionado = if (actual in idiomas) idiomas.indexOf(actual) else 0

        AlertDialog.Builder(this)
            .setTitle(R.string.cambiar_idioma)
            .setSingleChoiceItems(etiquetas, seleccionado) { dialog, which ->
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(idiomas[which])
                )
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun confirmarBorradoTotal() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_todas_frutas))
            .setMessage(getString(R.string.confirmar_eliminar_todas))
            .setNeutralButton(getString(R.string.cerrar), null)
            .setPositiveButton(getString(R.string.aceptar)) { _, _ -> limpiarConDeshacer() }
            .create()
            .show()
    }

    private fun limpiarConDeshacer() {
        val copia = listaFrutas.toList()
        frutasNuevas = copia.toMutableList()
        if (copia.isEmpty()) return
        listaFrutas.clear()
        adapter.submitList(listaFrutas.toList())
        Snackbar.make(binding.root, getString(R.string.todas_frutas_eliminadas), Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.deshacer)) {
                // Vaciamos por completo la lista y el adapter antes de recargar,
                // para evitar que se mezclen datos si la lista cambió mientras
                // el Snackbar estaba visible.
               // listaFrutas.clear()
                adapter.submitList(emptyList())
                listaFrutas.addAll(copia)
                adapter.submitList(listaFrutas.toList())
                binding.rvFrutas.scrollToPosition(0)
            }
            .show()
    }

    private fun addFruta() {
        val numeroNueva = listaFrutas.size + 1
        val nuevaFruta = Fruta(
            id = (listaFrutas.maxOfOrNull { it.id } ?: 0L) + 1,
            nombre = getString(R.string.add_fruta_nombre, numeroNueva),
            descripcion = getString(R.string.add_fruta_desc),
            imagen = R.drawable.plum_bg,
            precioPorKilo = 9.99,
            origen = getString(R.string.add_fruta_origen),
            temporada = getString(R.string.add_fruta_temporada),
            color = getString(R.string.add_fruta_color),
            valorNutricional = getString(R.string.add_fruta_valor),
            esNueva = true,
            numeroNueva = numeroNueva
        )
        listaFrutas.add(nuevaFruta)
        adapter.submitList(listaFrutas.toList()) {
            layoutManager.scrollToPosition(listaFrutas.size - 1)
        }
    }

    private fun display(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        if (positionLongClicked == -1 || positionLongClicked !in listaFrutas.indices)
            return super.onContextItemSelected(item)
        return when (item.itemId) {
            R.id.action_edit -> {
                editarFruta(positionLongClicked)
                true
            }
            R.id.action_delete -> {
                confirmarEliminarFruta(positionLongClicked)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun confirmarEliminarFruta(position: Int) {
        if (position !in listaFrutas.indices) return
        val fruta = listaFrutas[position]
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_fruta, fruta.nombre))
            .setMessage(getString(R.string.confirmar_eliminar_fruta, fruta.nombre))
            .setPositiveButton(getString(R.string.aceptar)) { _, _ ->
                eliminarFruta(position, fruta)
            }
            .setNegativeButton(getString(R.string.cancelar), null)
            .create()
            .show()
    }

    private fun eliminarFruta(position: Int, frutaAfectada: Fruta) {
        if (position !in listaFrutas.indices) return
        listaFrutas.removeAt(position)
        adapter.submitList(listaFrutas.toList())
        Snackbar.make(
            binding.root,
            getString(R.string.fruta_eliminada, frutaAfectada.nombre),
            Snackbar.LENGTH_LONG
        ).setAction(getString(R.string.deshacer)) {
            listaFrutas.add(position, frutaAfectada)
            adapter.submitList(listaFrutas.toList())
            binding.rvFrutas.scrollToPosition(position)
        }.show()
    }

    private fun editarFruta(position: Int) {
        if (position < 0 || position >= listaFrutas.size) return
        val frutaActual = listaFrutas[position]

        val editText = EditText(this).apply {
            hint = getString(R.string.nombre_fruta)
            setText(frutaActual.nombre)
            setSelection(text.length)
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.editar_fruta, frutaActual.nombre))
            .setView(editText)
            .setPositiveButton(getString(R.string.guardar)) { _, _ ->
                val nuevoNombre = editText.text.toString().trim()
                if (nuevoNombre.isNotEmpty()) {
                    listaFrutas[position] = frutaActual.copy(
                        nombre = nuevoNombre,
                        nombrePersonalizado = true
                    )
                    adapter.submitList(listaFrutas.toList())
                }
            }
            .setNegativeButton(getString(R.string.cancelar), null)
            .show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_red_dark,
            android.R.color.holo_green_dark,
            android.R.color.holo_blue_dark
        )
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(android.R.color.white)
        binding.swipeRefresh.setOnRefreshListener {
            // Al refrescar se recargan las frutas originales del provider, pero
            // conservamos las frutas nuevas creadas por el usuario.
            val nuevas = frutasNuevas.filter { it.esNueva }
            val originales = FrutaProvider.cargarLista(this@MainActivity)

            // Reasignamos ids a las nuevas para que no colisionen con los ids
            // de las originales (por ejemplo, si antes se habían borrado todas).
            var siguienteId = (originales.maxOfOrNull { it.id } ?: 0L) + 1
            val nuevasConId = nuevas.map { fruta -> fruta.copy(id = siguienteId++) }

            listaFrutas.clear()
            listaFrutas.addAll(originales)
            listaFrutas.addAll(nuevasConId)
            adapter.submitList(listaFrutas.toList())
            binding.swipeRefresh.isRefreshing = false
        }
    }

    companion object {
        private const val KEY_LISTA_FRUTAS = "lista_frutas"
    }
}


