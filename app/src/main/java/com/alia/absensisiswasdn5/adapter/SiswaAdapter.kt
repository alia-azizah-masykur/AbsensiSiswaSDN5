package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.R
import com.alia.absensisiswasdn5.databinding.ItemSiswaBinding
import com.alia.absensisiswasdn5.model.ListSiswaItem
import com.alia.absensisiswasdn5.model.Siswa

class SiswaAdapter(
    private val listItem: List<ListSiswaItem>,
    private val onItemClick: (Siswa) -> Unit,
    private val onItemLongClick: (Siswa) -> Unit,
    private val onEditClick: (Siswa) -> Unit = {},
    private val onShowMoreClick: (kelasId: String) -> Unit = {},
    private val tampilkanTombolEdit: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TIPE_HEADER = 0
        private const val TIPE_SISWA = 1
        private const val TIPE_SHOW_MORE = 2
    }

    inner class HeaderViewHolder(view: TextView) : RecyclerView.ViewHolder(view) {
        val tvHeader: TextView = view
    }

    inner class SiswaViewHolder(val binding: ItemSiswaBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ShowMoreViewHolder(view: TextView) : RecyclerView.ViewHolder(view) {
        val tvShowMore: TextView = view
    }

    override fun getItemViewType(position: Int): Int {
        return when (listItem[position]) {
            is ListSiswaItem.Header -> TIPE_HEADER
            is ListSiswaItem.DataSiswa -> TIPE_SISWA
            is ListSiswaItem.ShowMore -> TIPE_SHOW_MORE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TIPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_header_kelas, parent, false) as TextView
                HeaderViewHolder(view)
            }
            TIPE_SHOW_MORE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_show_more, parent, false) as TextView
                ShowMoreViewHolder(view)
            }
            else -> {
                val binding = ItemSiswaBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                SiswaViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = listItem[position]) {

            is ListSiswaItem.Header -> {
                (holder as HeaderViewHolder).tvHeader.text = item.namaKelas
            }

            is ListSiswaItem.DataSiswa -> {
                val siswaHolder = holder as SiswaViewHolder
                val siswa = item.siswa

                siswaHolder.binding.tvNama.text = siswa.nama
                siswaHolder.binding.tvNis.text = "NIS: ${siswa.nis}"
                siswaHolder.binding.tvKelas.text = ""

                siswaHolder.binding.root.setOnClickListener {
                    onItemClick(siswa)
                }
                siswaHolder.binding.root.setOnLongClickListener {
                    onItemLongClick(siswa)
                    true
                }

                if (tampilkanTombolEdit) {
                    siswaHolder.binding.btnEdit.visibility = View.VISIBLE
                    siswaHolder.binding.btnEdit.setOnClickListener {
                        onEditClick(siswa)
                    }
                } else {
                    siswaHolder.binding.btnEdit.visibility = View.GONE
                }
            }

            is ListSiswaItem.ShowMore -> {
                val showMoreHolder = holder as ShowMoreViewHolder
                showMoreHolder.tvShowMore.text = "Tampilkan lebih banyak"
                showMoreHolder.tvShowMore.setOnClickListener {
                    onShowMoreClick(item.kelasId)
                }
            }
        }
    }

    override fun getItemCount(): Int = listItem.size
}