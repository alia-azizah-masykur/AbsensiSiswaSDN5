package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityFormKelasBinding
import com.google.firebase.firestore.FirebaseFirestore

class FormKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormKelasBinding
    private val db = FirebaseFirestore.getInstance()
    private var kelasId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        kelasId = intent.getStringExtra("kelasId") ?: ""
        binding.etNamaKelas.setText(intent.getStringExtra("namaKelas"))
        binding.etTahunAjaran.setText(intent.getStringExtra("tahunAjaran"))

        binding.btnSimpan.setOnClickListener {
            updateKelas()
        }
    }

    private fun updateKelas() {
        val namaKelas = binding.etNamaKelas.text.toString().trim()
        val tahunAjaran = binding.etTahunAjaran.text.toString().trim()

        if (namaKelas.isEmpty() || tahunAjaran.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val dataKelas = hashMapOf<String, Any>(
            "namaKelas" to namaKelas,
            "tahunAjaran" to tahunAjaran
        )

        db.collection("kelas")
            .document(kelasId)
            .update(dataKelas)
            .addOnSuccessListener {
                Toast.makeText(this, "Data kelas berhasil diupdate", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal update: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}