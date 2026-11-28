package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemRekapAbsensiBinding
import com.alia.absensisiswasdn5.model.RekapAbsensi

class RekapAbsensiAdapter(
    private val list: List<RekapAbsensi>
) : RecyclerView.Adapter<RekapAbsensiAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemRekapAbsensiBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemRekapAbsensiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.binding.tvNama.text = item.nama
        holder.binding.tvNis.text = "NIS : ${item.nis}"
        holder.binding.tvHadir.text = "Hadir : ${item.hadir}"
        holder.binding.tvIzin.text = "Izin : ${item.izin}"
        holder.binding.tvSakit.text = "Sakit : ${item.sakit}"
        holder.binding.tvAlpa.text = "Alpa : ${item.alpa}"

    }

    override fun getItemCount() = list.size
}