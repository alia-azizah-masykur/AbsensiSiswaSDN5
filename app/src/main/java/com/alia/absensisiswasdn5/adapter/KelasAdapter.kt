package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemKelasBinding
import com.alia.absensisiswasdn5.model.Kelas

class KelasAdapter(
    private val listKelas: List<Kelas>,
    private val mapGuru: Map<String, String>
) : RecyclerView.Adapter<KelasAdapter.KelasViewHolder>() {

    inner class KelasViewHolder(
        val binding: ItemKelasBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): KelasViewHolder {
        val binding = ItemKelasBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return KelasViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: KelasViewHolder,
        position: Int
    ) {
        val kelas = listKelas[position]

        holder.binding.tvNamaKelas.text = kelas.namaKelas

        val namaGuru = mapGuru[kelas.waliKelasId]

        holder.binding.tvWaliKelas.text =
            if (!namaGuru.isNullOrEmpty()) {
                "Wali Kelas: $namaGuru"
            } else {
                "Wali Kelas: Belum ditentukan"
            }

        holder.binding.tvTahunAjaran.text =
            "Tahun Ajaran: ${kelas.tahunAjaran}"
    }

    override fun getItemCount(): Int {
        return listKelas.size
    }
}