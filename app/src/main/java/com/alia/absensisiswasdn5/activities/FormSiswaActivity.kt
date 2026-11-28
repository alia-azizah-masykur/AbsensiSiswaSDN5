package com.alia.absensisiswasdn5.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityFormSiswaBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class FormSiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormSiswaBinding
    private val db = FirebaseFirestore.getInstance()
    private var siswaId: String? = null

    private val daftarKelasId = listOf("kelas1", "kelas2", "kelas3", "kelas4", "kelas5", "kelas6")
    private val daftarNamaKelas = listOf("Kelas 1", "Kelas 2", "Kelas 3", "Kelas 4", "Kelas 5", "Kelas 6")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormSiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinnerKelas()
        setupDatePicker()
        isiDataJikaEdit()

        binding.btnSimpan.setOnClickListener {
            simpanSiswa()
        }
    }

    private fun setupSpinnerKelas() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, daftarNamaKelas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKelas.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.etTanggalLahir.setOnClickListener {
            val kalender = Calendar.getInstance()
            val tahun = kalender.get(Calendar.YEAR)
            val bulan = kalender.get(Calendar.MONTH)
            val hari = kalender.get(Calendar.DAY_OF_MONTH)

            val namaBulan = arrayOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )

            DatePickerDialog(this, { _, tahunPilih, bulanPilih, hariPilih ->
                val tanggalFormat = "$hariPilih ${namaBulan[bulanPilih]} $tahunPilih"
                binding.etTanggalLahir.setText(tanggalFormat)
            }, tahun, bulan, hari).show()
        }
    }

    private fun isiDataJikaEdit() {
        siswaId = intent.getStringExtra("siswaId")

        if (siswaId != null) {
            binding.tvTitle.text = "Edit Data Siswa"
            binding.btnSimpan.text = "Update"

            binding.etNis.setText(intent.getStringExtra("nis"))
            binding.etNama.setText(intent.getStringExtra("nama"))

            val jenisKelamin = intent.getStringExtra("jenisKelamin")
            if (jenisKelamin == "L") {
                binding.rbLaki.isChecked = true
            } else if (jenisKelamin == "P") {
                binding.rbPerempuan.isChecked = true
            }

            val ttlLama = intent.getStringExtra("ttl") ?: ""
            val bagianTtl = ttlLama.split(", ")
            if (bagianTtl.size == 2) {
                binding.etTempatLahir.setText(bagianTtl[0])
                binding.etTanggalLahir.setText(bagianTtl[1])
            }

            val kelasIdLama = intent.getStringExtra("kelasId")
            val posisiKelas = daftarKelasId.indexOf(kelasIdLama)
            if (posisiKelas != -1) {
                binding.spinnerKelas.setSelection(posisiKelas)
            }
        }
    }

    private fun simpanSiswa() {
        val nis = binding.etNis.text.toString().trim()
        val nama = binding.etNama.text.toString().trim()
        val tempatLahir = binding.etTempatLahir.text.toString().trim()
        val tanggalLahir = binding.etTanggalLahir.text.toString().trim()
        val kelasIdTerpilih = daftarKelasId[binding.spinnerKelas.selectedItemPosition]

        val jenisKelamin = when (binding.rgJenisKelamin.checkedRadioButtonId) {
            binding.rbLaki.id -> "L"
            binding.rbPerempuan.id -> "P"
            else -> ""
        }

        if (nis.isEmpty() || nama.isEmpty() || tempatLahir.isEmpty() || tanggalLahir.isEmpty() || jenisKelamin.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val ttl = "$tempatLahir, $tanggalLahir"

        val dataSiswa = hashMapOf<String, Any>(
            "nis" to nis,
            "nama" to nama,
            "jenisKelamin" to jenisKelamin,
            "ttl" to ttl,
            "kelasId" to kelasIdTerpilih
        )

        if (siswaId != null) {
            updateSiswa(dataSiswa)
        } else {
            tambahSiswa(dataSiswa)
        }
    }

    private fun tambahSiswa(dataSiswa: HashMap<String, Any>) {
        val dataLengkap = dataSiswa.toMutableMap()
        dataLengkap["status"] = true

        db.collection("siswa")
            .add(dataLengkap)
            .addOnSuccessListener {
                Toast.makeText(this, "Data siswa berhasil disimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menyimpan: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateSiswa(dataSiswa: HashMap<String, Any>) {
        db.collection("siswa")
            .document(siswaId!!)
            .update(dataSiswa)
            .addOnSuccessListener {
                Toast.makeText(this, "Data siswa berhasil diupdate", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal update: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}