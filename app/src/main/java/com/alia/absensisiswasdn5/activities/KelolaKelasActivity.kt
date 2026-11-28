package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.KelasAdapter
import com.alia.absensisiswasdn5.databinding.ActivityKelolaKelasBinding
import com.alia.absensisiswasdn5.model.Kelas
import com.google.firebase.firestore.FirebaseFirestore

class KelolaKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaKelasBinding
    private val db = FirebaseFirestore.getInstance()
    private val listKelas = mutableListOf<Kelas>()
    private val mapGuru = mutableMapOf<String, String>()
    private lateinit var adapter: KelasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.btnBack.setOnClickListener {
            finish()
        }

        ambilDataGuru()
    }

    private fun setupRecyclerView() {
        adapter = KelasAdapter(listKelas, mapGuru)

        binding.rvKelas.layoutManager = LinearLayoutManager(this)
        binding.rvKelas.adapter = adapter
    }

    private fun ambilDataGuru() {
        db.collection("users")
            .whereEqualTo("role", "guru")
            .get()
            .addOnSuccessListener { documents ->
                mapGuru.clear()
                for (doc in documents) {
                    val uid = doc.getString("uid") ?: ""
                    val nama = doc.getString("nama") ?: ""
                    if (uid.isNotEmpty()) {
                        mapGuru[uid] = nama
                    }
                }
                ambilDataKelas()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data guru: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun ambilDataKelas() {
        db.collection("kelas")
            .orderBy("tingkat")
            .get()
            .addOnSuccessListener { documents ->
                listKelas.clear()
                for (doc in documents) {
                    val kelas = doc.toObject(Kelas::class.java)
                    kelas.id = doc.id
                    listKelas.add(kelas)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            ambilDataGuru()
        }
    }
}