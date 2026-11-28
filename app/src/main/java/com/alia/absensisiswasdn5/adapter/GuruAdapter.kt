package com.alia.absensisiswasdn5.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alia.absensisiswasdn5.databinding.ItemGuruBinding
import com.alia.absensisiswasdn5.model.Guru

class GuruAdapter(
    private val listGuru: List<Guru>,
    private val onItemClick: (Guru) -> Unit,
    private val onItemLongClick: (Guru) -> Unit,
    private val onEditClick: (Guru) -> Unit
) : RecyclerView.Adapter<GuruAdapter.GuruViewHolder>() {

    inner class GuruViewHolder(
        val binding: ItemGuruBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GuruViewHolder {

        val binding = ItemGuruBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return GuruViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: GuruViewHolder,
        position: Int
    ) {

        val guru = listGuru[position]

        holder.binding.tvNama.text = guru.nama
        holder.binding.tvNip.text = "NIP: ${guru.nip}"
        holder.binding.tvEmail.text = guru.email

        holder.binding.root.setOnClickListener {
            onItemClick(guru)
        }

        holder.binding.root.setOnLongClickListener {
            onItemLongClick(guru)
            true
        }

        holder.binding.btnEdit.setOnClickListener {
            onEditClick(guru)
        }
    }

    override fun getItemCount(): Int {
        return listGuru.size
    }
}