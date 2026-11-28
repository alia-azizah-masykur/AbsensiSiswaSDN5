package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.GuruAdapter
import com.alia.absensisiswasdn5.databinding.ActivityKelolaGuruBinding
import com.alia.absensisiswasdn5.model.Guru
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent

class KelolaGuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaGuruBinding
    private val db = FirebaseFirestore.getInstance()
    private val listGuru = mutableListOf<Guru>()
    private lateinit var adapter: GuruAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        ambilDataGuru()

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, FormGuruActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = GuruAdapter(
            listGuru = listGuru,

            // Klik kartu guru
            onItemClick = { guru ->
                // Kalau belum ada aksi saat kartu diklik,
                // boleh dikosongkan
            },

            // Long click untuk hapus
            onItemLongClick = { guru ->
                tampilkanDialogHapus(guru)
            },

            // Tombol Edit
            onEditClick = { guru ->
                val intent = Intent(
                    this,
                    FormGuruActivity::class.java
                )

                intent.putExtra("guruId", guru.id)

                startActivity(intent)
            }
        )

        binding.rvGuru.layoutManager =
            LinearLayoutManager(this)

        binding.rvGuru.adapter = adapter
    }
    private fun tampilkanDialogHapus(guru: com.alia.absensisiswasdn5.model.Guru) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Data Guru")
            .setMessage("Yakin ingin menghapus data ${guru.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusGuru(guru.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusGuru(guruId: String) {
        db.collection("users")
            .document(guruId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Data guru berhasil dihapus", Toast.LENGTH_SHORT).show()
                ambilDataGuru()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menghapus: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun ambilDataGuru() {
        db.collection("users")
            .whereEqualTo("role", "guru")
            .get()
            .addOnSuccessListener { documents ->
                listGuru.clear()
                for (doc in documents) {
                    val guru = doc.toObject(Guru::class.java)
                    guru.id = doc.id
                    listGuru.add(guru)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        ambilDataGuru()
    }
}