package cbustelo.ExamenBustelo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import cbustelo.ExamenBustelo.adapter.CuidadoMascotaAdapter
import cbustelo.ExamenBustelo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val listaCuidadoMascotas: MutableList<CuidadoMascota> = mutableListOf()
    private lateinit var adapter: CuidadoMascotaAdapter
    private lateinit var layoutManager: LinearLayoutManager

    // Resultado del formulario de alta: recibe el nuevo cuidado y lo añade.
    private val nuevaMascotaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val nuevo = result.data?.getSerializableExtra(
                EXTRA_CUIDADO, CuidadoMascota::class.java
            ) ?: return@registerForActivityResult
            val conId = nuevo.copy(id = (listaCuidadoMascotas.maxOfOrNull { it.id } ?: 0L) + 1)
            listaCuidadoMascotas.add(conId)
            adapter.submitList(listaCuidadoMascotas.toList()) {
                layoutManager.scrollToPosition(listaCuidadoMascotas.size - 1)
            }
            display(getString(R.string.cuidado_creado, conId.nombreMascota))
        }
    }

    // Resultado del detalle: recibe el cuidado confirmado y lo guarda en la lista.
    private val detalleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val actualizado = result.data?.getSerializableExtra(
                EXTRA_CUIDADO, CuidadoMascota::class.java
            ) ?: return@registerForActivityResult
            val pos = listaCuidadoMascotas.indexOfFirst { it.id == actualizado.id }
            if (pos != -1) {
                listaCuidadoMascotas[pos] = actualizado
                adapter.submitList(listaCuidadoMascotas.toList())
                display(getString(R.string.cuidado_guardado, actualizado.nombreMascota))
            }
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

        // Si la actividad se recrea (p. ej. al girar) restauramos la lista tal cual estaba.
        val guardados = savedInstanceState?.getSerializable(
            KEY_LISTA_CUIDADOMASCOTAS, ArrayList::class.java
        )?.filterIsInstance<CuidadoMascota>()
        if (guardados != null) {
            listaCuidadoMascotas.addAll(guardados)
        } else {
            listaCuidadoMascotas.addAll(CuidadoMascotaProvider.cargarLista())
        }

        layoutManager = LinearLayoutManager(this)
        binding.rvCuidadoMascotas.layoutManager = layoutManager
        binding.rvCuidadoMascotas.setHasFixedSize(true)
        binding.rvCuidadoMascotas.itemAnimator = DefaultItemAnimator()

        adapter = CuidadoMascotaAdapter { cuidadoMascota -> onItemSelected(cuidadoMascota) }
        binding.rvCuidadoMascotas.adapter = adapter
        adapter.submitList(listaCuidadoMascotas.toList())

        binding.btnAddMascota.setOnClickListener {
            nuevaMascotaLauncher.launch(Intent(this, NuevaMascotaActivity::class.java))
        }

        setupSwipeRefresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_LISTA_CUIDADOMASCOTAS, ArrayList(listaCuidadoMascotas))
    }

    private fun onItemSelected(cuidadoMascota: CuidadoMascota) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(EXTRA_CUIDADO, cuidadoMascota)
        detalleLauncher.launch(intent)
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            R.color.pet_primary,
            R.color.pet_secondary,
            R.color.pet_done
        )
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.pet_surface)
        binding.swipeRefresh.setOnRefreshListener {
            // Primero los pendientes (realizado = false) y luego los realizados.
            // sortBy es estable: dentro de cada grupo se respeta el orden actual.
            listaCuidadoMascotas.sortBy { it.realizado }
            adapter.submitList(listaCuidadoMascotas.toList()) {
                layoutManager.scrollToPosition(0)
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun display(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_CUIDADO = "cuidadoMascota"
        private const val KEY_LISTA_CUIDADOMASCOTAS = "lista_cuidadoMascotas"
    }
}
