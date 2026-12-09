package com.jlara.ejemplorv26v2.adapter

import android.view.ContextMenu
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.jlara.ejemplorv26v2.Fruta
import com.jlara.ejemplorv26v2.R
import com.jlara.ejemplorv26v2.databinding.ItemFrutaBinding

class FrutaViewHolder(private val binding: ItemFrutaBinding) :
    ViewHolder(binding.root), View.OnCreateContextMenuListener {

    private lateinit var fruta: Fruta
    private var onLongClickListener: ((Int) -> Unit)? = null

    fun render(
        fruta: Fruta,
        onClickListener: (Fruta) -> Unit,
        onLongClickListener: (Int) -> Unit
    ) {
        this.fruta = fruta
        this.onLongClickListener = onLongClickListener
        binding.tvFrutaNombre.text = fruta.nombre
        binding.tvDescripcion.text = fruta.descripcion
        Glide.with(binding.ivFruta.context)
            .load(fruta.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_fruta_placeholder)
            .error(R.drawable.ic_fruta_error)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.ivFruta)

        binding.root.setOnClickListener {
            onClickListener(fruta)
        }
        binding.root.setOnCreateContextMenuListener(this)
    }

    override fun onCreateContextMenu(
        menu: ContextMenu?,
        v: View?,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        val pos = bindingAdapterPosition
        if (pos != RecyclerView.NO_POSITION) {
            onLongClickListener?.invoke(pos)
        }
        menu?.setHeaderTitle(fruta.nombre)
        val activity = v?.context as? AppCompatActivity
        activity?.menuInflater?.inflate(R.menu.menu_contextual, menu)
    }
}
