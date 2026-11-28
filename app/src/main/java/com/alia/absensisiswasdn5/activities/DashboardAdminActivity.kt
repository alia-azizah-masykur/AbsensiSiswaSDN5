package com.alia.absensisiswasdn5.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityDashboardAdminBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DashboardAdminActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var binding: ActivityDashboardAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadTotalData()

        binding.btnKelolaGuru.setOnClickListener {
            startActivity(Intent(this, KelolaGuruActivity::class.java))
        }

        binding.btnKelolaSiswa.setOnClickListener {
            startActivity(Intent(this, KelolaSiswaActivity::class.java))
        }

        binding.btnKelolaKelas.setOnClickListener {
            startActivity(Intent(this, KelolaKelasActivity::class.java))
        }

        binding.btnTahunAjaran.setOnClickListener {
            startActivity(Intent(this, KelolaTahunAjaranActivity::class.java))
        }

        binding.btnWaliKelas.setOnClickListener {
            startActivity(Intent(this, KelolaWaliKelasActivity::class.java))
        }

        binding.btnRekapAbsensi.setOnClickListener {
            startActivity(Intent(this, RekapAbsensiActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    private fun loadTotalData() {

        // TOTAL GURU
        db.collection("users")
            .whereEqualTo("role", "guru")
            .get()
            .addOnSuccessListener { documents ->

                binding.tvTotalGuru.text =
                    documents.size().toString()

            }
            .addOnFailureListener {

                binding.tvTotalGuru.text = "0"
            }

        // TOTAL SISWA
        db.collection("siswa")
            .get()
            .addOnSuccessListener { documents ->
                binding.tvTotalSiswa.text = documents.size().toString()
            }
            .addOnFailureListener {
                binding.tvTotalSiswa.text = "0"
            }
    }
    override fun onResume() {
        super.onResume()
        loadTotalData()
    }
}