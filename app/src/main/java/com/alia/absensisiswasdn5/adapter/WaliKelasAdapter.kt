package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemWaliKelasBinding
import com.alia.absensisiswasdn5.model.Guru
import com.alia.absensisiswasdn5.model.Kelas

class WaliKelasAdapter(
    private val listKelas: List<Kelas>,
    private val listGuru: List<Guru>,
    private val onGuruDipilih: (kelas: Kelas, guru: Guru) -> Unit
) : RecyclerView.Adapter<WaliKelasAdapter.WaliKelasViewHolder>() {

    inner class WaliKelasViewHolder(
        val binding: ItemWaliKelasBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WaliKelasViewHolder {

        val binding = ItemWaliKelasBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return WaliKelasViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: WaliKelasViewHolder,
        position: Int
    ) {

        val kelas = listKelas[position]

        holder.binding.tvNamaKelas.text = kelas.namaKelas

        // ==========================================
        // DAFTAR GURU
        // ==========================================

        val namaGuruList = mutableListOf("-- Pilih Guru --")

        namaGuruList.addAll(
            listGuru.map { it.nama }
        )

        val spinnerAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_item,
            namaGuruList
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        holder.binding.spinnerGuru.adapter = spinnerAdapter


        // ==========================================
        // CARI GURU YANG SUDAH MENJADI WALI KELAS
        // ==========================================

        val posisiTerpilih = listGuru.indexOfFirst {

            it.uid == kelas.waliKelasId

        }


        // ==========================================
        // TAMPILKAN GURU YANG SUDAH DIPILIH
        // ==========================================

        holder.binding.spinnerGuru.setSelection(

            if (posisiTerpilih >= 0) {
                posisiTerpilih + 1
            } else {
                0
            },

            false
        )


        // ==========================================
        // CEGAH AUTO TRIGGER SAAT SPINNER DIBUAT
        // ==========================================

        holder.binding.spinnerGuru.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    posisi: Int,
                    id: Long
                ) {
                    if (posisi > 0) {
                        val guruTerpilih = listGuru[posisi - 1]

                        if (guruTerpilih.uid != kelas.waliKelasId) {
                            onGuruDipilih(kelas, guruTerpilih)
                        }
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    override fun getItemCount(): Int {
        return listKelas.size
    }
}