package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityFormGuruBinding
import com.google.firebase.firestore.FirebaseFirestore

class FormGuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormGuruBinding
    private val db = FirebaseFirestore.getInstance()

    private var guruId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFormGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil ID guru dari halaman Kelola Guru
        guruId = intent.getStringExtra("guruId")

        if (guruId != null) {

            // MODE EDIT
            binding.tvTitle.text = "Edit Data Guru"
            binding.btnSimpan.text = "Update"

            ambilDataGuru()

        } else {

            // MODE TAMBAH
            binding.tvTitle.text = "Tambah Data Guru"
            binding.btnSimpan.text = "Simpan"
        }

        binding.btnSimpan.setOnClickListener {
            simpanGuru()
        }
    }

    // =========================================================
    // AMBIL DATA GURU UNTUK EDIT
    // =========================================================

    private fun ambilDataGuru() {

        val id = guruId ?: return

        db.collection("users")
            .document(id)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    val nama = document.getString("nama") ?: ""
                    val nip = document.getString("nip") ?: ""
                    val email = document.getString("email") ?: ""

                    // Masukkan data Firestore ke EditText
                    binding.etNama.setText(nama)
                    binding.etNip.setText(nip)
                    binding.etEmail.setText(email)

                } else {

                    Toast.makeText(
                        this,
                        "Data guru tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal mengambil data guru: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // =========================================================
    // SIMPAN / UPDATE
    // =========================================================

    private fun simpanGuru() {

        val nama = binding.etNama.text.toString().trim()
        val nip = binding.etNip.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        if (nama.isEmpty() || nip.isEmpty() || email.isEmpty()) {

            Toast.makeText(
                this,
                "Semua field wajib diisi",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val dataGuru = hashMapOf(
            "nama" to nama,
            "nip" to nip,
            "email" to email,
            "role" to "guru"
        )

        if (guruId != null) {

            // MODE EDIT
            updateGuru(dataGuru)

        } else {

            // MODE TAMBAH
            tambahGuru(dataGuru)
        }
    }

    // =========================================================
    // TAMBAH GURU
    // =========================================================

    private fun tambahGuru(
        dataGuru: HashMap<String, String>
    ) {

        val dataLengkap = dataGuru.toMutableMap()

        dataLengkap["uid"] = ""

        db.collection("users")
            .add(dataLengkap)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Data guru berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal menyimpan: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // =========================================================
    // UPDATE GURU
    // =========================================================

    private fun updateGuru(
        dataGuru: HashMap<String, String>
    ) {

        val id = guruId ?: return

        db.collection("users")
            .document(id)
            .update(dataGuru as Map<String, Any>)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Data guru berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal update: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}