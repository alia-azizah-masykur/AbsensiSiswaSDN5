package com.alia.absensisiswasdn5.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemAbsensiInputBinding
import com.alia.absensisiswasdn5.model.Siswa

class AbsensiInputAdapter(
    private val listSiswa: List<Siswa>,
    private val statusAwal: Map<String, String> = emptyMap()
) : RecyclerView.Adapter<AbsensiInputAdapter.ViewHolder>() {

    private val statusSiswa = mutableMapOf<String, String>()

    init {
        listSiswa.forEach { siswa ->
            statusSiswa[siswa.id] = statusAwal[siswa.id] ?: ""
        }
    }

    inner class ViewHolder(
        val binding: ItemAbsensiInputBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemAbsensiInputBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val siswa = listSiswa[position]
        val binding = holder.binding

        binding.tvNama.text = siswa.nama
        binding.tvNis.text = "NIS: ${siswa.nis}"

        updateTampilanStatus(binding, statusSiswa[siswa.id] ?: "")

        binding.btnHadir.setOnClickListener {
            statusSiswa[siswa.id] = "Hadir"
            updateTampilanStatus(binding, "Hadir")
        }

        binding.btnIzin.setOnClickListener {
            statusSiswa[siswa.id] = "Izin"
            updateTampilanStatus(binding, "Izin")
        }

        binding.btnSakit.setOnClickListener {
            statusSiswa[siswa.id] = "Sakit"
            updateTampilanStatus(binding, "Sakit")
        }

        binding.btnAlpa.setOnClickListener {
            statusSiswa[siswa.id] = "Alpha"
            updateTampilanStatus(binding, "Alpha")
        }
    }

    private fun updateTampilanStatus(
        binding: ItemAbsensiInputBinding,
        status: String
    ) {
        val warnaNonaktif = Color.parseColor("#E8ECF1")
        val warnaTeksNonaktif = Color.parseColor("#68758A")

        binding.btnHadir.backgroundTintList = ColorStateList.valueOf(warnaNonaktif)
        binding.btnIzin.backgroundTintList = ColorStateList.valueOf(warnaNonaktif)
        binding.btnSakit.backgroundTintList = ColorStateList.valueOf(warnaNonaktif)
        binding.btnAlpa.backgroundTintList = ColorStateList.valueOf(warnaNonaktif)

        binding.btnHadir.setTextColor(warnaTeksNonaktif)
        binding.btnIzin.setTextColor(warnaTeksNonaktif)
        binding.btnSakit.setTextColor(warnaTeksNonaktif)
        binding.btnAlpa.setTextColor(warnaTeksNonaktif)

        when (status) {
            "Hadir" -> {
                binding.btnHadir.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2E7D32"))
                binding.btnHadir.setTextColor(Color.WHITE)
            }
            "Izin" -> {
                binding.btnIzin.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F9A825"))
                binding.btnIzin.setTextColor(Color.WHITE)
            }
            "Sakit" -> {
                binding.btnSakit.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#1565C0"))
                binding.btnSakit.setTextColor(Color.WHITE)
            }
            "Alpha" -> {
                binding.btnAlpa.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#C62828"))
                binding.btnAlpa.setTextColor(Color.WHITE)
            }
        }
    }

    override fun getItemCount(): Int = listSiswa.size

    fun getStatusSiswa(): Map<String, String> = statusSiswa.toMap()

    fun getJumlahBelumDipilih(): Int {
        return statusSiswa.values.count { it.isEmpty() }
    }
}