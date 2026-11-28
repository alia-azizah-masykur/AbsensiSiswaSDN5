package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityFormTahunAjaranBinding
import com.google.firebase.firestore.FirebaseFirestore

class FormTahunAjaranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormTahunAjaranBinding
    private val db = FirebaseFirestore.getInstance()
    private var tahunAjaranId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormTahunAjaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tahunAjaranId = intent.getStringExtra("tahunAjaranId")

        if (tahunAjaranId != null) {
            binding.tvTitle.text = "Edit Tahun Ajaran"
            binding.etNama.setText(intent.getStringExtra("nama"))
            binding.switchAktif.isChecked = intent.getBooleanExtra("aktif", false)
        }

        binding.btnSimpan.setOnClickListener {
            simpanTahunAjaran()
        }
    }

    private fun simpanTahunAjaran() {
        val nama = binding.etNama.text.toString().trim()
        val aktif = binding.switchAktif.isChecked

        if (nama.isEmpty()) {
            Toast.makeText(this, "Tahun ajaran wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (aktif) {
            nonaktifkanSemuaLalu {
                simpanKeFirestore(nama, aktif)
            }
        } else {
            simpanKeFirestore(nama, aktif)
        }
    }

    private fun nonaktifkanSemuaLalu(setelahSelesai: () -> Unit) {
        db.collection("tahun_ajaran")
            .get()
            .addOnSuccessListener { documents ->
                val batch = db.batch()
                for (doc in documents) {
                    if (doc.id != tahunAjaranId) {
                        batch.update(doc.reference, "aktif", false)
                    }
                }
                batch.commit()
                    .addOnSuccessListener {
                        setelahSelesai()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal mengubah status lain: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
    }

    private fun simpanKeFirestore(nama: String, aktif: Boolean) {
        val dataTahunAjaran = hashMapOf(
            "nama" to nama,
            "aktif" to aktif
        )

        if (tahunAjaranId != null) {
            db.collection("tahun_ajaran")
                .document(tahunAjaranId!!)
                .update(dataTahunAjaran as Map<String, Any>)
                .addOnSuccessListener {
                    Toast.makeText(this, "Berhasil diupdate", Toast.LENGTH_SHORT).show()
                    if (aktif) {
                        updateTahunAjaranSemuaKelas(nama)
                    } else {
                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal update: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            db.collection("tahun_ajaran")
                .add(dataTahunAjaran)
                .addOnSuccessListener {
                    Toast.makeText(this, "Berhasil disimpan", Toast.LENGTH_SHORT).show()
                    if (aktif) {
                        updateTahunAjaranSemuaKelas(nama)
                    } else {
                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal menyimpan: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateTahunAjaranSemuaKelas(namaTahunAjaran: String) {
        db.collection("kelas")
            .get()
            .addOnSuccessListener { documents ->
                val batch = db.batch()
                for (doc in documents) {
                    batch.update(doc.reference, "tahunAjaran", namaTahunAjaran)
                }
                batch.commit()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tahun ajaran semua kelas ikut diperbarui", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal update tahun ajaran di kelas: ${it.message}", Toast.LENGTH_SHORT).show()
                        finish()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}