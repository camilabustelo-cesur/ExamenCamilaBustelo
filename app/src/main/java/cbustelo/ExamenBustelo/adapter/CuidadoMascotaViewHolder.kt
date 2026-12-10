package cbustelo.ExamenBustelo.adapter

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import cbustelo.ExamenBustelo.CuidadoMascota
import cbustelo.ExamenBustelo.R
import cbustelo.ExamenBustelo.databinding.ItemCuidadomascotaBinding

class CuidadoMascotaViewHolder(private val binding: ItemCuidadomascotaBinding) :
    ViewHolder(binding.root) {

    fun render(cuidadoMascota: CuidadoMascota, onClickListener: (CuidadoMascota) -> Unit) {
        val context = binding.root.context
        binding.tvNombre.text = cuidadoMascota.nombreMascota
        binding.tvTipoCuidado.text = cuidadoMascota.tipoCuidado
        binding.tvFecha.text = cuidadoMascota.fecha
        binding.tvHora.text = cuidadoMascota.hora

        // Colores de estado definidos en colors.xml
        val (texto, fondo, colorTexto) = if (cuidadoMascota.realizado) {
            Triple(R.string.estado_realizado, R.color.pet_done_container, R.color.pet_on_done_container)
        } else {
            Triple(R.string.estado_pendiente, R.color.pet_pending_container, R.color.pet_on_pending_container)
        }
        binding.tvEstado.text = context.getString(texto)
        binding.tvEstado.setTextColor(ContextCompat.getColor(context, colorTexto))
        binding.tvEstado.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, fondo))

        Glide.with(binding.ivCuidadoMascota.context)
            .load(cuidadoMascota.imagenModelo())
            .fitCenter()
            .placeholder(R.drawable.bg_thumb_placeholder)
            .error(R.drawable.no_imagen)
            .into(binding.ivCuidadoMascota)

        binding.root.setOnClickListener { onClickListener(cuidadoMascota) }
    }
}
