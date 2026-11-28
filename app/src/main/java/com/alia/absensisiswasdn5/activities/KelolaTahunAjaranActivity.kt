package com.alia.absensisiswasdn5.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.TahunAjaranAdapter
import com.alia.absensisiswasdn5.databinding.ActivityKelolaTahunAjaranBinding
import com.alia.absensisiswasdn5.model.TahunAjaran
import com.google.firebase.firestore.FirebaseFirestore

class KelolaTahunAjaranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaTahunAjaranBinding
    private val db = FirebaseFirestore.getInstance()
    private val listTahunAjaran = mutableListOf<TahunAjaran>()
    private lateinit var adapter: TahunAjaranAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaTahunAjaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        ambilDataTahunAjaran()

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, FormTahunAjaranActivity::class.java))
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = TahunAjaranAdapter(
            listTahunAjaran,
            onItemClick = { tahunAjaran ->
                val intent = Intent(this, FormTahunAjaranActivity::class.java)
                intent.putExtra("tahunAjaranId", tahunAjaran.id)
                intent.putExtra("nama", tahunAjaran.nama)
                intent.putExtra("aktif", tahunAjaran.aktif)
                startActivity(intent)
            },
            onItemLongClick = { tahunAjaran ->
                tampilkanDialogHapus(tahunAjaran)
            }
        )
        binding.rvTahunAjaran.layoutManager = LinearLayoutManager(this)
        binding.rvTahunAjaran.adapter = adapter
    }

    private fun tampilkanDialogHapus(tahunAjaran: TahunAjaran) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Tahun Ajaran")
            .setMessage("Yakin ingin menghapus ${tahunAjaran.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                db.collection("tahun_ajaran")
                    .document(tahunAjaran.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                        ambilDataTahunAjaran()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal menghapus: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun ambilDataTahunAjaran() {
        db.collection("tahun_ajaran")
            .get()
            .addOnSuccessListener { documents ->
                listTahunAjaran.clear()
                for (doc in documents) {
                    val tahunAjaran = doc.toObject(TahunAjaran::class.java)
                    tahunAjaran.id = doc.id
                    listTahunAjaran.add(tahunAjaran)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        ambilDataTahunAjaran()
    }
}