package com.alia.absensisiswasdn5.activities

import com.alia.absensisiswasdn5.R
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.RekapAbsensiAdapter
import com.alia.absensisiswasdn5.databinding.ActivityRekapAbsensiBinding
import com.alia.absensisiswasdn5.model.Absensi
import com.alia.absensisiswasdn5.model.Kelas
import com.alia.absensisiswasdn5.model.RekapAbsensi
import com.alia.absensisiswasdn5.model.Siswa
import com.alia.absensisiswasdn5.utils.PdfAbsensiHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class RekapAbsensiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRekapAbsensiBinding
    private val db = FirebaseFirestore.getInstance()

    private val listRekap = mutableListOf<RekapAbsensi>()
    private lateinit var adapter: RekapAbsensiAdapter

    private val listKelas = mutableListOf<Kelas>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRekapAbsensiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RekapAbsensiAdapter(listRekap)
        binding.rvRekap.layoutManager = LinearLayoutManager(this)
        binding.rvRekap.adapter = adapter

        ambilDaftarKelasUntukSpinner()

        binding.btnEksporPdfRekap.setOnClickListener {
            eksporPdfRekap()
        }
    }

    private fun ambilDaftarKelasUntukSpinner() {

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

                val namaKelasList = listKelas.map { it.namaKelas }
                val adapterSpinner = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    namaKelasList
                )
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerKelasRekap.adapter = adapterSpinner

                binding.spinnerKelasRekap.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, posisi: Int, id: Long) {
                        if (posisi >= 0 && posisi < listKelas.size) {
                            tampilkanRekapKelas(listKelas[posisi])
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun tampilkanRekapKelas(kelas: Kelas) {

        db.collection("siswa")
            .whereEqualTo("kelasId", kelas.id)
            .get()
            .addOnSuccessListener { documents ->

                listRekap.clear()
                adapter.notifyDataSetChanged()

                if (documents.isEmpty) {
                    Toast.makeText(this, "Belum ada siswa di kelas ini", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                for (doc in documents) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    hitungAbsensi(siswa)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data siswa: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun hitungAbsensi(siswa: Siswa) {

        db.collection("absensi")
            .whereEqualTo("siswaId", siswa.id)
            .get()
            .addOnSuccessListener { documents ->

                var hadir = 0
                var izin = 0
                var sakit = 0
                var alpa = 0

                for (doc in documents) {
                    when (doc.getString("status")) {
                        "Hadir" -> hadir++
                        "Izin" -> izin++
                        "Sakit" -> sakit++
                        "Alpha" -> alpa++
                    }
                }

                listRekap.add(
                    RekapAbsensi(
                        nama = siswa.nama,
                        nis = siswa.nis,
                        hadir = hadir,
                        izin = izin,
                        sakit = sakit,
                        alpa = alpa
                    )
                )

                adapter.notifyDataSetChanged()
            }
    }

    private fun eksporPdfRekap() {

        val posisiKelas = binding.spinnerKelasRekap.selectedItemPosition

        if (posisiKelas < 0 || listKelas.isEmpty()) {
            Toast.makeText(this, "Pilih kelas terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val kelasTerpilih = listKelas[posisiKelas]

        tampilkanDialogPilihBulan(kelasTerpilih)
    }

    private fun tampilkanDialogPilihBulan(kelas: Kelas) {

        val namaBulan = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )

        val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
        val daftarTahun = (tahunSekarang - 2..tahunSekarang).map { it.toString() }

        val dialogView = layoutInflater.inflate(R.layout.dialog_pilih_bulan, null)

        val spinnerBulan = dialogView.findViewById<android.widget.Spinner>(R.id.spinnerBulanDialog)
        val spinnerTahun = dialogView.findViewById<android.widget.Spinner>(R.id.spinnerTahunDialog)

        spinnerBulan.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, namaBulan
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerTahun.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, daftarTahun
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerBulan.setSelection(Calendar.getInstance().get(Calendar.MONTH))
        spinnerTahun.setSelection(daftarTahun.size - 1)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Pilih Bulan Rekap")
            .setView(dialogView)
            .setPositiveButton("Ekspor") { _, _ ->
                val bulanTerpilih = spinnerBulan.selectedItemPosition
                val tahunTerpilih = daftarTahun[spinnerTahun.selectedItemPosition].toInt()
                prosesEksporPdf(kelas.id, kelas.namaKelas, bulanTerpilih, tahunTerpilih)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun prosesEksporPdf(kelasId: String, namaKelas: String, bulan: Int, tahun: Int) {

        db.collection("siswa")
            .whereEqualTo("kelasId", kelasId)
            .get()
            .addOnSuccessListener { siswaDocuments ->

                val listSiswaKelas = mutableListOf<Siswa>()
                for (doc in siswaDocuments) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    listSiswaKelas.add(siswa)
                }

                if (listSiswaKelas.isEmpty()) {
                    Toast.makeText(this, "Belum ada data siswa di kelas ini", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val awalBulan = Calendar.getInstance().apply {
                    set(tahun, bulan, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val akhirBulan = Calendar.getInstance().apply {
                    time = awalBulan.time
                    add(Calendar.MONTH, 1)
                }

                db.collection("absensi")
                    .whereEqualTo("kelasId", kelasId)
                    .whereGreaterThanOrEqualTo("tanggal", com.google.firebase.Timestamp(awalBulan.time))
                    .whereLessThan("tanggal", com.google.firebase.Timestamp(akhirBulan.time))
                    .get()
                    .addOnSuccessListener { absensiDocuments ->

                        val listAbsensiKelas = mutableListOf<Absensi>()
                        for (doc in absensiDocuments) {
                            val absensi = doc.toObject(Absensi::class.java)
                            absensi.id = doc.id
                            listAbsensiKelas.add(absensi)
                        }

                        PdfAbsensiHelper.buatDanBukaPdf(
                            context = this,
                            namaKelas = namaKelas,
                            bulan = bulan,
                            tahun = tahun,
                            listSiswa = listSiswaKelas,
                            listAbsensi = listAbsensiKelas
                        )
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal mengambil data absensi: ${it.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data siswa: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}