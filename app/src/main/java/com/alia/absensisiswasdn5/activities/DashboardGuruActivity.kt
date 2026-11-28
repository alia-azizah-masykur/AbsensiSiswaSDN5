package com.alia.absensisiswasdn5.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alia.absensisiswasdn5.databinding.ActivityDashboardGuruBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DashboardGuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardGuruBinding

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Listener realtime
    private var siswaListener: ListenerRegistration? = null
    private var absensiListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tampilkan tanggal hari ini
        tampilkanTanggalHariIni()

        // Tombol menu
        setupButton()

        // Load semua data dashboard
        loadDataDashboard()
    }

    // =========================================================
    // TANGGAL HARI INI
    // =========================================================

    private fun tampilkanTanggalHariIni() {

        val formatTanggal = SimpleDateFormat(
            "EEEE, d MMMM yyyy",
            Locale("id", "ID")
        )

        binding.tvTanggal.text = formatTanggal.format(Date())
    }


    // =========================================================
    // TOMBOL DASHBOARD
    // =========================================================

    private fun setupButton() {

        binding.btnDataSiswa.setOnClickListener {
            startActivity(
                Intent(this, DataSiswaGuruActivity::class.java)
            )
        }

        binding.btnInputAbsensi.setOnClickListener {
            startActivity(
                Intent(this, InputAbsensiActivity::class.java)
            )
        }

        binding.btnRiwayatAbsensi.setOnClickListener {
            startActivity(
                Intent(this, RiwayatAbsensiActivity::class.java)
            )
        }

        binding.btnUbahAbsensi.setOnClickListener {
            startActivity(
                Intent(this, InputAbsensiActivity::class.java)
            )
        }

        binding.btnLogout.setOnClickListener {

            auth.signOut()

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            finish()
        }

        binding.btnInputSekarang.setOnClickListener {
            startActivity(Intent(this, InputAbsensiActivity::class.java))
        }

        // Tombol Input Sekarang pada card informasi
        binding.btnInputSekarang.setOnClickListener {
            startActivity(
                Intent(this, InputAbsensiActivity::class.java)
            )
        }
    }


    // =========================================================
    // LOAD DATA DASHBOARD
    // =========================================================

    private fun loadDataDashboard() {

        val uid = auth.currentUser?.uid

        if (uid == null) {
            return
        }

        // -----------------------------------------------------
        // 1. Ambil data guru berdasarkan UID login
        // -----------------------------------------------------

        db.collection("users")
            .whereEqualTo("uid", uid)
            .whereEqualTo("role", "guru")
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->

                if (documents.isEmpty) {
                    binding.tvNamaGuru.text = "-"
                    binding.tvKelas.text = "-"
                    return@addOnSuccessListener
                }

                val guruDocument = documents.documents[0]

                val namaGuru =
                    guruDocument.getString("nama") ?: "-"

                // Tampilkan nama guru
                binding.tvNamaGuru.text = namaGuru

                // Setelah guru ditemukan,
                // cari kelas yang menjadi tanggung jawabnya
                loadDataKelas(uid)
            }
    }


    // =========================================================
    // LOAD DATA KELAS
    // =========================================================

    private fun loadDataKelas(uid: String) {

        db.collection("kelas")
            .whereEqualTo("waliKelasId", uid)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->

                if (documents.isEmpty) {

                    binding.tvKelas.text = "-"
                    binding.tvJumlahSiswa.text = "0"
                    binding.tvSudahAbsen.text = "0"

                    return@addOnSuccessListener
                }

                val kelasDocument = documents.documents[0]

                val kelasId = kelasDocument.id

                val namaKelas =
                    kelasDocument.getString("namaKelas") ?: "-"

                // -------------------------------------------------
                // Tampilkan kelas
                // -------------------------------------------------

                binding.tvKelas.text =
                    "Guru $namaKelas"


                // -------------------------------------------------
                // Load jumlah siswa realtime
                // -------------------------------------------------

                loadJumlahSiswaRealtime(kelasId)


                // -------------------------------------------------
                // Load jumlah siswa yang sudah absen realtime
                // -------------------------------------------------

                loadJumlahSudahAbsenRealtime(kelasId)
            }
    }


    // =========================================================
    // JUMLAH SISWA REALTIME
    // =========================================================

    private fun loadJumlahSiswaRealtime(kelasId: String) {

        // Hapus listener sebelumnya
        siswaListener?.remove()

        siswaListener = db.collection("siswa")
            .whereEqualTo("kelasId", kelasId)
            .whereEqualTo("status", true)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    binding.tvJumlahSiswa.text = "0"
                    return@addSnapshotListener
                }

                val jumlahSiswa =
                    snapshot?.size() ?: 0

                binding.tvJumlahSiswa.text =
                    jumlahSiswa.toString()

                updateInfoAbsensi()
            }
    }


    // =========================================================
    // JUMLAH SUDAH ABSEN REALTIME
    // =========================================================

    private fun loadJumlahSudahAbsenRealtime(kelasId: String) {

        // Hapus listener sebelumnya
        absensiListener?.remove()


        // -----------------------------------------------------
        // Awal hari ini
        // -----------------------------------------------------

        val calendarAwal = Calendar.getInstance()

        calendarAwal.set(
            Calendar.HOUR_OF_DAY,
            0
        )

        calendarAwal.set(
            Calendar.MINUTE,
            0
        )

        calendarAwal.set(
            Calendar.SECOND,
            0
        )

        calendarAwal.set(
            Calendar.MILLISECOND,
            0
        )


        // -----------------------------------------------------
        // Awal hari berikutnya
        // -----------------------------------------------------

        val calendarBesok =
            calendarAwal.clone() as Calendar

        calendarBesok.add(
            Calendar.DAY_OF_MONTH,
            1
        )


        val awalHari = Timestamp(
            calendarAwal.time
        )

        val awalBesok = Timestamp(
            calendarBesok.time
        )


        // -----------------------------------------------------
        // Ambil absensi kelas hari ini secara realtime
        // -----------------------------------------------------

        absensiListener = db.collection("absensi")
            .whereEqualTo("kelasId", kelasId)
            .whereGreaterThanOrEqualTo(
                "tanggal",
                awalHari
            )
            .whereLessThan(
                "tanggal",
                awalBesok
            )
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    binding.tvSudahAbsen.text = "0"

                    return@addSnapshotListener
                }


                // -------------------------------------------------
                // Hitung siswa yang unik
                // -------------------------------------------------

                val siswaSudahAbsen = mutableSetOf<String>()

                snapshot?.documents?.forEach { document ->

                    val siswaId =
                        document.getString("siswaId")

                    if (!siswaId.isNullOrEmpty()) {
                        siswaSudahAbsen.add(siswaId)
                    }
                }


                val jumlahSudahAbsen =
                    siswaSudahAbsen.size


                binding.tvSudahAbsen.text =
                    jumlahSudahAbsen.toString()

                updateInfoAbsensi()
            }
    }

    private fun updateInfoAbsensi() {

        val jumlahSiswa =
            binding.tvJumlahSiswa.text.toString().toIntOrNull() ?: 0

        val sudahAbsen =
            binding.tvSudahAbsen.text.toString().toIntOrNull() ?: 0

        if (jumlahSiswa == 0) {
            binding.tvInfo.text = "Belum ada data siswa."
            binding.btnInputSekarang.text = "Input Sekarang"
            return
        }

        if (sudahAbsen >= jumlahSiswa) {

            binding.tvInfo.text =
                "Sudah melakukan input absensi hari ini."

            binding.btnInputSekarang.text =
                "Ubah Absensi"

        } else {

            binding.tvInfo.text =
                "Belum melakukan input absensi hari ini."

            binding.btnInputSekarang.text =
                "Input Sekarang"
        }
    }


    // =========================================================
    // UPDATE TANGGAL SAAT KEMBALI KE DASHBOARD
    // =========================================================

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized) {
            tampilkanTanggalHariIni()
        }
    }


    // =========================================================
    // HAPUS LISTENER SAAT ACTIVITY DITUTUP
    // =========================================================

    override fun onDestroy() {

        siswaListener?.remove()
        absensiListener?.remove()

        super.onDestroy()
    }
}