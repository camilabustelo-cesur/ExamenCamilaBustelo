package cbustelo.ExamenBustelo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import cbustelo.ExamenBustelo.CuidadoMascota
import cbustelo.ExamenBustelo.databinding.ItemCuidadomascotaBinding

class CuidadoMascotaAdapter(
    private val onClickListener: (CuidadoMascota) -> Unit
) : ListAdapter<CuidadoMascota, CuidadoMascotaViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CuidadoMascotaViewHolder {
        val binding = ItemCuidadomascotaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CuidadoMascotaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CuidadoMascotaViewHolder, position: Int) {
        holder.render(getItem(position), onClickListener)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CuidadoMascota>() {
            override fun areItemsTheSame(oldItem: CuidadoMascota, newItem: CuidadoMascota): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: CuidadoMascota, newItem: CuidadoMascota): Boolean =
                oldItem == newItem
        }
    }
}
