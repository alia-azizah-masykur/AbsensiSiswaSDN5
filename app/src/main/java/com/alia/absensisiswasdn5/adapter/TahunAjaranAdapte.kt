package com.alia.absensisiswasdn5.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemTahunAjaranBinding
import com.alia.absensisiswasdn5.model.TahunAjaran

class TahunAjaranAdapter(
    private val listTahunAjaran: List<TahunAjaran>,
    private val onItemClick: (TahunAjaran) -> Unit,
    private val onItemLongClick: (TahunAjaran) -> Unit
) : RecyclerView.Adapter<TahunAjaranAdapter.TahunAjaranViewHolder>() {

    inner class TahunAjaranViewHolder(val binding: ItemTahunAjaranBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TahunAjaranViewHolder {
        val binding = ItemTahunAjaranBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TahunAjaranViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TahunAjaranViewHolder, position: Int) {
        val tahunAjaran = listTahunAjaran[position]
        holder.binding.tvNama.text = tahunAjaran.nama

        if (tahunAjaran.aktif) {
            holder.binding.tvStatus.text = "AKTIF"
            holder.binding.cardStatus.setCardBackgroundColor(Color.parseColor("#2E7D32"))
        } else {
            holder.binding.tvStatus.text = "NONAKTIF"
            holder.binding.cardStatus.setCardBackgroundColor(Color.parseColor("#9E9E9E"))
        }

        holder.binding.root.setOnClickListener {
            onItemClick(tahunAjaran)
        }
        holder.binding.root.setOnLongClickListener {
            onItemLongClick(tahunAjaran)
            true
        }
    }

    override fun getItemCount(): Int = listTahunAjaran.size
}