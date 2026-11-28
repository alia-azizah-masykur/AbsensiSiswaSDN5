package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemKelasGroupBinding
import com.alia.absensisiswasdn5.databinding.ItemSiswaBinding
import com.alia.absensisiswasdn5.model.KelasGroup
import com.alia.absensisiswasdn5.model.Siswa

class KelasGroupAdapter(
    private val listKelasGroup: List<KelasGroup>,
    private val kelasDiperluas: Set<String>,
    private val batasTampilAwal: Int,
    private val sedangMencari: () -> Boolean = { false },
    private val onItemClick: (Siswa) -> Unit,
    private val onItemLongClick: (Siswa) -> Unit,
    private val onEditClick: (Siswa) -> Unit = {},
    private val onShowMoreClick: (kelasId: String) -> Unit,
    private val tampilkanTombolEdit: Boolean = true
) : RecyclerView.Adapter<KelasGroupAdapter.KelasGroupViewHolder>() {

    inner class KelasGroupViewHolder(val binding: ItemKelasGroupBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KelasGroupViewHolder {
        val binding = ItemKelasGroupBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KelasGroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KelasGroupViewHolder, position: Int) {
        val kelasGroup = listKelasGroup[position]

        holder.binding.tvNamaKelas.text = kelasGroup.namaKelas

        holder.binding.containerSiswa.removeAllViews()

        val sudahDiperluas = kelasDiperluas.contains(kelasGroup.kelasId) || sedangMencari()
        val siswaDitampilkan = if (sudahDiperluas) {
            kelasGroup.listSiswa
        } else {
            kelasGroup.listSiswa.take(batasTampilAwal)
        }

        for (siswa in siswaDitampilkan) {
            val bindingSiswa = ItemSiswaBinding.inflate(
                LayoutInflater.from(holder.itemView.context),
                holder.binding.containerSiswa,
                false
            )

            bindingSiswa.tvNama.text = siswa.nama
            bindingSiswa.tvNis.text = "NIS: ${siswa.nis}"
            bindingSiswa.tvKelas.text = ""

            bindingSiswa.root.setOnClickListener { onItemClick(siswa) }
            bindingSiswa.root.setOnLongClickListener {
                onItemLongClick(siswa)
                true
            }

            if (tampilkanTombolEdit) {
                bindingSiswa.btnEdit.visibility = View.VISIBLE
                bindingSiswa.btnEdit.setOnClickListener { onEditClick(siswa) }
            } else {
                bindingSiswa.btnEdit.visibility = View.GONE
            }

            holder.binding.containerSiswa.addView(bindingSiswa.root)
        }

        val adaSisaSiswa = kelasGroup.listSiswa.size > batasTampilAwal && !sedangMencari()
        if (adaSisaSiswa) {
            holder.binding.tvShowMore.visibility = View.VISIBLE
            holder.binding.tvShowMore.text = if (sudahDiperluas) {
                "Tampilkan lebih sedikit ▲"
            } else {
                "Tampilkan lebih banyak ▼"
            }
            holder.binding.tvShowMore.setOnClickListener {
                onShowMoreClick(kelasGroup.kelasId)
            }
        } else {
            holder.binding.tvShowMore.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = listKelasGroup.size
}