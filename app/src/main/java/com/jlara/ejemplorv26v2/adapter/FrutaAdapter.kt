package com.jlara.ejemplorv26v2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.jlara.ejemplorv26v2.Fruta
import com.jlara.ejemplorv26v2.databinding.ItemFrutaBinding

class FrutaAdapter(
    private val onClickListener: (Fruta) -> Unit,
    private val onLongClickListener: (Int) -> Unit
) : ListAdapter<Fruta, FrutaViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FrutaViewHolder {
        val binding = ItemFrutaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FrutaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FrutaViewHolder, position: Int) {
        holder.render(getItem(position), onClickListener, onLongClickListener)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Fruta>() {
            override fun areItemsTheSame(oldItem: Fruta, newItem: Fruta): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Fruta, newItem: Fruta): Boolean =
                oldItem == newItem
        }
    }
}
