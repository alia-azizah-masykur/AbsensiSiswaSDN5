package com.alia.absensisiswasdn5.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.RiwayatAbsensiAdapter
import com.alia.absensisiswasdn5.databinding.ActivityRiwayatAbsensiBinding
import com.alia.absensisiswasdn5.model.RiwayatAbsensi
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.alia.absensisiswasdn5.model.Absensi
import com.alia.absensisiswasdn5.model.Siswa
import com.alia.absensisiswasdn5.utils.PdfAbsensiHelper

class RiwayatAbsensiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatAbsensiBinding

    private val db = FirebaseFirestore.getInstance()

    private var kelasId = ""
    private var namaKelas = ""

    private val listRiwayat = mutableListOf<RiwayatAbsensi>()
    private lateinit var adapter: RiwayatAbsensiAdapter

    private val kalender = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRiwayatAbsensiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        tampilkanTanggal()

        binding.btnPilihTanggal.setOnClickListener {
            pilihTanggal()
        }

        binding.btnEksporPdf.setOnClickListener {
            pilihBulanUntukPdf()
        }

        cariKelasGuru()
    }

    private fun setupRecyclerView() {

        adapter = RiwayatAbsensiAdapter(listRiwayat)

        binding.rvRiwayatAbsensi.layoutManager =
            LinearLayoutManager(this)

        binding.rvRiwayatAbsensi.adapter = adapter
    }

    private fun tampilkanTanggal() {

        val formatTanggal = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        binding.tvTanggalDipilih.text =
            "Tanggal: ${formatTanggal.format(kalender.time)}"
    }

    private fun pilihTanggal() {

        DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->

                kalender.set(
                    tahun,
                    bulan,
                    hari,
                    0,
                    0,
                    0
                )

                kalender.set(
                    Calendar.MILLISECOND,
                    0
                )

                tampilkanTanggal()

                ambilRiwayatAbsensi()

            },
            kalender.get(Calendar.YEAR),
            kalender.get(Calendar.MONTH),
            kalender.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pilihBulanUntukPdf() {

        val kalenderSekarang = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, tahunPilih, bulanPilih, _ ->
                eksporPdf(bulanPilih, tahunPilih)
            },
            kalenderSekarang.get(Calendar.YEAR),
            kalenderSekarang.get(Calendar.MONTH),
            1
        ).show()
    }

    private fun eksporPdf(bulan: Int, tahun: Int) {

        if (kelasId.isEmpty()) {
            Toast.makeText(this, "Data kelas belum siap", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("siswa")
            .whereEqualTo("kelasId", kelasId)
            .get()
            .addOnSuccessListener { siswaDocuments ->

                val listSiswa = mutableListOf<Siswa>()
                for (doc in siswaDocuments) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    listSiswa.add(siswa)
                }

                if (listSiswa.isEmpty()) {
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

                        val listAbsensi = mutableListOf<Absensi>()
                        for (doc in absensiDocuments) {
                            val absensi = doc.toObject(Absensi::class.java)
                            absensi.id = doc.id
                            listAbsensi.add(absensi)
                        }

                        PdfAbsensiHelper.buatDanBukaPdf(
                            context = this,
                            namaKelas = namaKelas,
                            bulan = bulan,
                            tahun = tahun,
                            listSiswa = listSiswa,
                            listAbsensi = listAbsensi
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

    private fun cariKelasGuru() {

        val uid = FirebaseAuth
            .getInstance()
            .currentUser
            ?.uid

        if (uid == null) {

            Toast.makeText(
                this,
                "Sesi login bermasalah, silakan login ulang",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        db.collection("kelas")
            .whereEqualTo("waliKelasId", uid)
            .get()
            .addOnSuccessListener { documents ->

                if (documents.isEmpty) {

                    Toast.makeText(
                        this,
                        "Anda belum ditugaskan sebagai wali kelas",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                    return@addOnSuccessListener
                }

                val kelasDoc = documents.documents[0]

                kelasId = kelasDoc.id

                namaKelas =
                    kelasDoc.getString("namaKelas") ?: ""

                ambilRiwayatAbsensi()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal mengambil data kelas: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }
    }

    private fun ambilRiwayatAbsensi() {

        if (kelasId.isEmpty()) {
            return
        }

        val awalHari = Calendar.getInstance().apply {
            time = kalender.time

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val akhirHari = Calendar.getInstance().apply {
            time = awalHari.time

            add(Calendar.DAY_OF_MONTH, 1)
        }

        val timestampAwal =
            Timestamp(awalHari.time)

        val timestampAkhir =
            Timestamp(akhirHari.time)

        db.collection("absensi")
            .whereEqualTo("kelasId", kelasId)
            .whereGreaterThanOrEqualTo(
                "tanggal",
                timestampAwal
            )
            .whereLessThan(
                "tanggal",
                timestampAkhir
            )
            .get()
            .addOnSuccessListener { documents ->

                listRiwayat.clear()

                if (documents.isEmpty) {

                    adapter.notifyDataSetChanged()

                    Toast.makeText(
                        this,
                        "Tidak ada absensi pada tanggal ini",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                var jumlahDataSelesai = 0

                for (doc in documents) {

                    val siswaId =
                        doc.getString("siswaId") ?: ""

                    val status =
                        doc.getString("status") ?: ""

                    val keterangan =
                        doc.getString("keterangan") ?: "-"

                    db.collection("siswa")
                        .document(siswaId)
                        .get()
                        .addOnSuccessListener { siswaDoc ->

                            if (siswaDoc.exists()) {

                                val nama =
                                    siswaDoc.getString("nama")
                                        ?: ""

                                val nis =
                                    siswaDoc.getString("nis")
                                        ?: ""

                                listRiwayat.add(
                                    RiwayatAbsensi(
                                        siswaId = siswaId,
                                        namaSiswa = nama,
                                        nis = nis,
                                        status = status,
                                        keterangan = keterangan
                                    )
                                )
                            }

                            jumlahDataSelesai++

                            if (jumlahDataSelesai == documents.size()) {

                                adapter.notifyDataSetChanged()
                            }
                        }
                        .addOnFailureListener {

                            jumlahDataSelesai++

                            if (jumlahDataSelesai == documents.size()) {

                                adapter.notifyDataSetChanged()
                            }
                        }
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Gagal mengambil riwayat: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}