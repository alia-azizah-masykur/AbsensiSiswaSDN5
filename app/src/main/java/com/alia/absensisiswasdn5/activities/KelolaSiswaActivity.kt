package com.alia.absensisiswasdn5.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.KelasGroupAdapter
import com.alia.absensisiswasdn5.databinding.ActivityKelolaSiswaBinding
import com.alia.absensisiswasdn5.model.Kelas
import com.alia.absensisiswasdn5.model.KelasGroup
import com.alia.absensisiswasdn5.model.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.Query
import com.alia.absensisiswasdn5.utils.PdfDataHelper

class KelolaSiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaSiswaBinding
    private val db = FirebaseFirestore.getInstance()

    private var kataKunciPencarian: String = ""

    private val listKelas = mutableListOf<Kelas>()
    private val listSiswaMentah = mutableListOf<Siswa>()
    private val listKelasGroup = mutableListOf<KelasGroup>()

    private lateinit var adapter: KelasGroupAdapter

    private val kelasDiperluas = mutableSetOf<String>()

    companion object {
        private const val BATAS_TAMPIL_AWAL = 3
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaSiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        ambilDataKelasDanSiswa()
        setupSearch()

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, FormSiswaActivity::class.java))
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnEksporPdfSiswa.setOnClickListener {
            tampilkanPilihanEkspor()
        }
    }

    private fun setupRecyclerView() {
        adapter = KelasGroupAdapter(
            listKelasGroup = listKelasGroup,
            kelasDiperluas = kelasDiperluas,
            batasTampilAwal = BATAS_TAMPIL_AWAL,

            sedangMencari = { kataKunciPencarian.isNotEmpty() },

            onItemClick = { siswa ->
                // sengaja dikosongkan
            },

            onItemLongClick = { siswa ->
                tampilkanDialogHapus(siswa)
            },

            onEditClick = { siswa ->
                val intent = Intent(this, FormSiswaActivity::class.java)
                intent.putExtra("siswaId", siswa.id)
                intent.putExtra("nama", siswa.nama)
                intent.putExtra("nis", siswa.nis)
                intent.putExtra("kelasId", siswa.kelasId)
                intent.putExtra("jenisKelamin", siswa.jenisKelamin)
                intent.putExtra("ttl", siswa.ttl)
                startActivity(intent)
            },

            onShowMoreClick = { kelasId ->
                if (kelasDiperluas.contains(kelasId)) {
                    kelasDiperluas.remove(kelasId)
                } else {
                    kelasDiperluas.add(kelasId)
                }
                adapter.notifyDataSetChanged()
            }
        )
        binding.rvSiswa.layoutManager = LinearLayoutManager(this)
        binding.rvSiswa.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataKunciPencarian = s?.toString()?.trim() ?: ""
                susunListPerKelas()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun ambilDataKelasDanSiswa() {
        db.collection("kelas")
            .orderBy("tingkat")
            .get()
            .addOnSuccessListener { kelasDocuments ->
                listKelas.clear()
                for (doc in kelasDocuments) {
                    val kelas = doc.toObject(Kelas::class.java)
                    kelas.id = doc.id
                    listKelas.add(kelas)
                }
                ambilDataSiswa()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun ambilDataSiswa() {
        db.collection("siswa")
            .get()
            .addOnSuccessListener { documents ->
                listSiswaMentah.clear()
                for (doc in documents) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    listSiswaMentah.add(siswa)
                }
                susunListPerKelas()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data siswa: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun susunListPerKelas() {
        listKelasGroup.clear()

        val sedangMencari = kataKunciPencarian.isNotEmpty()

        for (kelas in listKelas) {
            var siswaDiKelasIni = listSiswaMentah
                .filter { it.kelasId == kelas.id }
                .sortedBy { it.nama }

            if (sedangMencari) {
                siswaDiKelasIni = siswaDiKelasIni.filter {
                    it.nama.contains(kataKunciPencarian, ignoreCase = true)
                }
            }

            if (siswaDiKelasIni.isNotEmpty()) {
                listKelasGroup.add(
                    KelasGroup(
                        kelasId = kelas.id,
                        namaKelas = kelas.namaKelas,
                        listSiswa = siswaDiKelasIni
                    )
                )
            }
        }

        adapter.notifyDataSetChanged()
    }

    private fun tampilkanDialogHapus(siswa: Siswa) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Data Siswa")
            .setMessage("Yakin ingin menghapus data ${siswa.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusSiswa(siswa.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusSiswa(siswaId: String) {
        db.collection("siswa")
            .document(siswaId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Data siswa berhasil dihapus", Toast.LENGTH_SHORT).show()
                ambilDataKelasDanSiswa()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menghapus: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun tampilkanPilihanEkspor() {
        val pilihan = arrayOf(
            "Kelas 1", "Kelas 2", "Kelas 3",
            "Kelas 4", "Kelas 5", "Kelas 6",
            "Semua Kelas"
        )

        AlertDialog.Builder(this)
            .setTitle("Ekspor PDF Data Siswa")
            .setItems(pilihan) { _, which ->
                if (which == 6) {
                    eksporPdfSiswa(null)
                } else {
                    eksporPdfSiswa("kelas${which + 1}")
                }
            }
            .show()
    }

    private fun namaDariId(kelasId: String): String {
        return kelasId.replace("kelas", "Kelas ")
    }

    private fun eksporPdfSiswa(kelasId: String?) {

        val query: Query = if (kelasId == null) {
            db.collection("siswa")
        } else {
            db.collection("siswa").whereEqualTo("kelasId", kelasId)
        }

        query.get()
            .addOnSuccessListener { docs ->

                if (docs.isEmpty) {
                    Toast.makeText(this, "Belum ada data siswa untuk diekspor", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val daftar = docs.map { it.toObject(Siswa::class.java) }
                    .sortedWith(compareBy({ it.kelasId }, { it.nama }))

                val semuaKelas = kelasId == null
                val namaKelas = if (kelasId == null) "Semua Kelas" else namaDariId(kelasId)

                val headerKolom = if (semuaKelas) {
                    listOf("No", "NIS", "Nama", "JK", "Kelas")
                } else {
                    listOf("No", "NIS", "Nama", "JK")
                }

                val lebarKolom = if (semuaKelas) {
                    listOf(1f, 2f, 4f, 1.5f, 2f)
                } else {
                    listOf(1f, 2f, 4f, 1.5f)
                }

                val baris = daftar.mapIndexed { index, siswa ->
                    val dasar = listOf(
                        (index + 1).toString(),
                        siswa.nis,
                        siswa.nama,
                        siswa.jenisKelamin
                    )
                    if (semuaKelas) dasar + namaDariId(siswa.kelasId) else dasar
                }

                PdfDataHelper.buatTabelSederhana(
                    context = this,
                    judulDokumen = "Data Siswa $namaKelas",
                    subjudul = "Daftar Siswa",
                    namaFile = "Data_Siswa_${namaKelas.replace(" ", "_")}",
                    headerKolom = headerKolom,
                    lebarKolom = lebarKolom,
                    baris = baris
                )
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data siswa: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        ambilDataKelasDanSiswa()
    }
}