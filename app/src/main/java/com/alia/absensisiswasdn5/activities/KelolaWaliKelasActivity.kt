package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.WaliKelasAdapter
import com.alia.absensisiswasdn5.databinding.ActivityKelolaWaliKelasBinding
import com.alia.absensisiswasdn5.model.Guru
import com.alia.absensisiswasdn5.model.Kelas
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

class KelolaWaliKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaWaliKelasBinding

    private val db = FirebaseFirestore.getInstance()

    private val listKelas = mutableListOf<Kelas>()
    private val listGuru = mutableListOf<Guru>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityKelolaWaliKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvWaliKelas.layoutManager = LinearLayoutManager(this)

        binding.btnBack.setOnClickListener {
            finish()
        }

        ambilDataGuruDanKelas()
    }

    private fun ambilDataGuruDanKelas() {

        db.collection("users")
            .whereEqualTo("role", "guru")
            .get(Source.SERVER)
            .addOnSuccessListener { guruDocuments ->

                listGuru.clear()

                for (doc in guruDocuments) {

                    val guru = doc.toObject(Guru::class.java)

                    // ID dokumen Firestore
                    guru.id = doc.id

                    listGuru.add(guru)
                }

                ambilDataKelas()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal mengambil data guru: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun ambilDataKelas() {

        db.collection("kelas")
            .orderBy("tingkat")
            .get(Source.SERVER)
            .addOnSuccessListener { kelasDocuments ->

                listKelas.clear()

                for (doc in kelasDocuments) {

                    val kelas = doc.toObject(Kelas::class.java)

                    kelas.id = doc.id

                    listKelas.add(kelas)
                }

                tampilkanRecyclerView()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal mengambil data kelas: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun tampilkanRecyclerView() {

        val adapter = WaliKelasAdapter(
            listKelas,
            listGuru
        ) { kelas, guru ->

            simpanWaliKelas(kelas, guru)
        }

        binding.rvWaliKelas.adapter = adapter
    }

    private fun simpanWaliKelas(kelas: Kelas, guru: Guru) {

        val guruUid = guru.uid

        if (guruUid.isEmpty()) {
            Toast.makeText(
                this,
                "UID guru tidak ditemukan — pastikan akun guru ini sudah didaftarkan di Firebase Authentication dan field uid sudah diisi",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        db.collection("kelas")
            .document(kelas.id)
            .update("waliKelasId", guruUid)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "${kelas.namaKelas} sekarang diampu ${guru.nama}",
                    Toast.LENGTH_SHORT
                ).show()

                ambilDataGuruDanKelas()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal menyimpan: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun onResume() {

        super.onResume()

        if (::binding.isInitialized) {
            ambilDataGuruDanKelas()
        }
    }
}