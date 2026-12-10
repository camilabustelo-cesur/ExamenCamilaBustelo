package cbustelo.ExamenBustelo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import cbustelo.ExamenBustelo.databinding.ItemImagenOpcionBinding

/** Una ilustración que se puede elegir en el selector de imagen. */
data class ImagenOpcion(@DrawableRes val recurso: Int, @StringRes val nombre: Int)

/** Adapter del grid de ilustraciones del selector de imagen. */
class ImagenOpcionAdapter(
    private val opciones: List<ImagenOpcion>,
    private val onClick: (ImagenOpcion) -> Unit
) : RecyclerView.Adapter<ImagenOpcionAdapter.OpcionViewHolder>() {

    class OpcionViewHolder(val binding: ItemImagenOpcionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OpcionViewHolder =
        OpcionViewHolder(
            ItemImagenOpcionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: OpcionViewHolder, position: Int) {
        val opcion = opciones[position]
        holder.binding.ivOpcion.setImageResource(opcion.recurso)
        holder.binding.tvOpcion.setText(opcion.nombre)
        holder.binding.ivOpcion.contentDescription = holder.itemView.context.getString(opcion.nombre)
        holder.binding.root.setOnClickListener { onClick(opcion) }
    }

    override fun getItemCount(): Int = opciones.size
}
