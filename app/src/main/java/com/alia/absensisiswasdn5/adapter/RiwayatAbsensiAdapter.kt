package com.alia.absensisiswasdn5.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemRiwayatAbsensiBinding
import com.alia.absensisiswasdn5.model.RiwayatAbsensi

class RiwayatAbsensiAdapter(
    private val listRiwayat: List<RiwayatAbsensi>
) : RecyclerView.Adapter<RiwayatAbsensiAdapter.ViewHolder>() {

    inner class ViewHolder(
        val binding: ItemRiwayatAbsensiBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding = ItemRiwayatAbsensiBinding.inflate(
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

        val riwayat = listRiwayat[position]
        val binding = holder.binding

        binding.tvNama.text = riwayat.namaSiswa
        binding.tvNis.text = "NIS: ${riwayat.nis}"

        val hurufStatus = when (riwayat.status) {
            "Hadir" -> "H"
            "Izin" -> "I"
            "Sakit" -> "S"
            "Alpha" -> "A"
            else -> "-"
        }
        binding.tvStatus.text = hurufStatus

        val warnaStatus = when (riwayat.status) {
            "Hadir" -> Color.parseColor("#2E7D32")
            "Izin" -> Color.parseColor("#F9A825")
            "Sakit" -> Color.parseColor("#1565C0")
            "Alpha" -> Color.parseColor("#C62828")
            else -> Color.parseColor("#9E9E9E")
        }
        binding.tvStatus.backgroundTintList = ColorStateList.valueOf(warnaStatus)
    }

    override fun getItemCount(): Int {
        return listRiwayat.size
    }
}