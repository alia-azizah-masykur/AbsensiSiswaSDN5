package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityInputAbsensiBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.SiswaAdapter
import com.alia.absensisiswasdn5.model.Siswa
import com.alia.absensisiswasdn5.adapter.AbsensiInputAdapter
import java.text.SimpleDateFormat
import java.util.Locale

class InputAbsensiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputAbsensiBinding
    private val db = FirebaseFirestore.getInstance()
    private var kelasId: String = ""
    private var namaKelas: String = ""
    private val listSiswa = mutableListOf<Siswa>()
    private lateinit var siswaAdapter: SiswaAdapter
    private lateinit var absensiInputAdapter: AbsensiInputAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInputAbsensiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val formatTanggal = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        binding.tvTanggal.text =
            "Tanggal: ${formatTanggal.format(java.util.Date())}"

        binding.btnSimpanAbsensi.setOnClickListener {
            simpanAbsensi()
        }

        cariKelasGuruIni()
    }

    private fun cariKelasGuruIni() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Sesi login bermasalah, silakan login ulang", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("kelas")
            .whereEqualTo("waliKelasId", uid)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Toast.makeText(this, "Anda belum ditugaskan sebagai wali kelas manapun", Toast.LENGTH_LONG).show()
                    finish()
                    return@addOnSuccessListener
                }

                val kelasDoc = documents.documents[0]
                kelasId = kelasDoc.id
                namaKelas = kelasDoc.getString("namaKelas") ?: ""

                cekAbsensiHariIni()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun getAwalDanAkhirHariIni(): Pair<Timestamp, Timestamp> {
        val kalenderAwal = Calendar.getInstance()
        kalenderAwal.set(Calendar.HOUR_OF_DAY, 0)
        kalenderAwal.set(Calendar.MINUTE, 0)
        kalenderAwal.set(Calendar.SECOND, 0)
        kalenderAwal.set(Calendar.MILLISECOND, 0)
        val awalHariIni = Timestamp(kalenderAwal.time)

        val kalenderAkhir = kalenderAwal.clone() as Calendar
        kalenderAkhir.add(Calendar.DAY_OF_MONTH, 1)
        val akhirHariIni = Timestamp(kalenderAkhir.time)

        return Pair(awalHariIni, akhirHariIni)
    }

    private var modeEdit = false
    private val mapAbsensiLama = mutableMapOf<String, com.alia.absensisiswasdn5.model.Absensi>()

    private fun cekAbsensiHariIni() {
        val (awalHariIni, akhirHariIni) = getAwalDanAkhirHariIni()

        db.collection("absensi")
            .whereEqualTo("kelasId", kelasId)
            .whereGreaterThanOrEqualTo("tanggal", awalHariIni)
            .whereLessThan("tanggal", akhirHariIni)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    modeEdit = true
                    mapAbsensiLama.clear()
                    for (doc in documents) {
                        val absensi = doc.toObject(com.alia.absensisiswasdn5.model.Absensi::class.java)
                        absensi.id = doc.id
                        mapAbsensiLama[absensi.siswaId] = absensi
                    }
                    Toast.makeText(this, "Absensi $namaKelas hari ini sudah ada, menampilkan mode edit", Toast.LENGTH_LONG).show()
                } else {
                    modeEdit = false
                    Toast.makeText(this, "Kelas: $namaKelas, siap input absensi baru", Toast.LENGTH_SHORT).show()
                }
                ambilDaftarSiswa()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal cek absensi: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
    private fun ambilDaftarSiswa() {

        db.collection("siswa")
            .whereEqualTo("kelasId", kelasId)
            .get()
            .addOnSuccessListener { documents ->

                listSiswa.clear()

                for (doc in documents) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    listSiswa.add(siswa)
                }

                val statusAwal = mutableMapOf<String, String>()
                if (modeEdit) {
                    for ((siswaId, absensiLama) in mapAbsensiLama) {
                        statusAwal[siswaId] = absensiLama.status
                    }
                }

                absensiInputAdapter = AbsensiInputAdapter(listSiswa, statusAwal)

                binding.rvSiswaAbsensi.layoutManager =
                    LinearLayoutManager(this)

                binding.rvSiswaAbsensi.adapter =
                    absensiInputAdapter

                binding.tvKelas.text = namaKelas

                if (listSiswa.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Belum ada siswa di $namaKelas",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Gagal mengambil data siswa: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
    private fun simpanAbsensi() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(
                this,
                "Sesi login bermasalah, silakan login ulang",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (listSiswa.isEmpty()) {
            Toast.makeText(
                this,
                "Belum ada siswa untuk diabsen",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val jumlahBelumDipilih = absensiInputAdapter.getJumlahBelumDipilih()
        if (jumlahBelumDipilih > 0) {
            Toast.makeText(
                this,
                "Masih ada $jumlahBelumDipilih siswa yang belum diisi statusnya",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val statusSiswa = absensiInputAdapter.getStatusSiswa()
        val tanggalSekarang = Timestamp.now()

        // Kalau belum ada absensi hari ini → CREATE
        if (!modeEdit) {

            val batch = db.batch()

            for (siswa in listSiswa) {

                val status = statusSiswa[siswa.id] ?: "Hadir"

                val dataAbsensi = hashMapOf(
                    "tanggal" to tanggalSekarang,
                    "siswaId" to siswa.id,
                    "guruId" to uid,
                    "kelasId" to kelasId,
                    "status" to status,
                    "keterangan" to "-"
                )

                val docRef = db.collection("absensi").document()

                batch.set(docRef, dataAbsensi)
            }

            batch.commit()
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Absensi berhasil disimpan",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Gagal menyimpan absensi: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } else {

            // Absensi hari ini sudah ada.
            // Siswa lama di-update, siswa yang belum punya absensi dibuat baru.
            val batch = db.batch()

            for (siswa in listSiswa) {

                val statusBaru =
                    statusSiswa[siswa.id] ?: "Hadir"

                val absensiLama =
                    mapAbsensiLama[siswa.id]

                if (absensiLama != null) {

                    // ==============================
                    // SISWA SUDAH PUNYA ABSENSI
                    // → UPDATE
                    // ==============================

                    val docRef =
                        db.collection("absensi")
                            .document(absensiLama.id)

                    batch.update(
                        docRef,
                        "status",
                        statusBaru
                    )

                } else {

                    // ==============================
                    // SISWA BELUM PUNYA ABSENSI
                    // → CREATE
                    // ==============================

                    val dataAbsensi = hashMapOf(
                        "tanggal" to tanggalSekarang,
                        "siswaId" to siswa.id,
                        "guruId" to uid,
                        "kelasId" to kelasId,
                        "status" to statusBaru,
                        "keterangan" to "-"
                    )

                    val docRef =
                        db.collection("absensi")
                            .document()

                    batch.set(
                        docRef,
                        dataAbsensi
                    )
                }
            }

            batch.commit()
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Absensi berhasil diperbarui",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Gagal memperbarui absensi: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}