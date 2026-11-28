package com.alia.absensisiswasdn5.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alia.absensisiswasdn5.adapter.SiswaAdapter
import com.alia.absensisiswasdn5.databinding.ActivityDataSiswaGuruBinding
import com.alia.absensisiswasdn5.model.ListSiswaItem
import com.alia.absensisiswasdn5.model.Siswa
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.alia.absensisiswasdn5.utils.PdfDataHelper

class DataSiswaGuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDataSiswaGuruBinding
    private val db = FirebaseFirestore.getInstance()

    private val listSiswaMentah = mutableListOf<Siswa>()
    private val listItem = mutableListOf<ListSiswaItem>()
    private lateinit var adapter: SiswaAdapter

    private var kataKunciPencarian: String = ""

    private var kelasId = ""
    private var namaKelas = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDataSiswaGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvSiswa.layoutManager = LinearLayoutManager(this)

        adapter = SiswaAdapter(
            listItem = listItem,
            onItemClick = { /* sengaja dikosongkan */ },
            onItemLongClick = { /* sengaja dikosongkan, guru tidak bisa hapus siswa */ },
            tampilkanTombolEdit = false
        )
        binding.rvSiswa.adapter = adapter

        setupSearch()

        binding.btnEksporPdfSiswa.setOnClickListener {
            eksporPdf()
        }

        cariKelasGuru()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataKunciPencarian = s?.toString()?.trim() ?: ""
                susunListSiswa()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun eksporPdf() {

        if (listSiswaMentah.isEmpty()) {
            Toast.makeText(this, "Belum ada data siswa untuk diekspor", Toast.LENGTH_SHORT).show()
            return
        }

        val headerKolom = listOf("No", "NIS", "Nama", "JK")
        val lebarKolom = listOf(1f, 2f, 4f, 1.5f)

        val baris = mutableListOf<List<String>>()
        val siswaTerurut = listSiswaMentah.sortedBy { it.nama }

        siswaTerurut.forEachIndexed { index, siswa ->
            baris.add(
                listOf(
                    (index + 1).toString(),
                    siswa.nis,
                    siswa.nama,
                    siswa.jenisKelamin
                )
            )
        }

        PdfDataHelper.buatTabelSederhana(
            context = this,
            judulDokumen = "Data Siswa $namaKelas",
            subjudul = "Daftar Siswa",
            namaFile = "Data_Siswa_${namaKelas}",
            headerKolom = headerKolom,
            lebarKolom = lebarKolom,
            baris = baris
        )
    }

    private fun cariKelasGuru() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("kelas")
            .whereEqualTo("waliKelasId", uid)
            .get()
            .addOnSuccessListener { docs ->

                if (docs.isEmpty) {
                    Toast.makeText(this, "Belum menjadi wali kelas", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                val kelas = docs.documents[0]
                kelasId = kelas.id
                namaKelas = kelas.getString("namaKelas") ?: ""
                binding.tvKelas.text = namaKelas

                loadSiswa()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data kelas: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun loadSiswa() {

        db.collection("siswa")
            .whereEqualTo("kelasId", kelasId)
            .get()
            .addOnSuccessListener { docs ->

                listSiswaMentah.clear()
                for (doc in docs) {
                    val siswa = doc.toObject(Siswa::class.java)
                    siswa.id = doc.id
                    listSiswaMentah.add(siswa)
                }

                susunListSiswa()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data siswa: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun susunListSiswa() {
        listItem.clear()

        var hasilFilter = listSiswaMentah.sortedBy { it.nama }

        if (kataKunciPencarian.isNotEmpty()) {
            hasilFilter = hasilFilter.filter {
                it.nama.contains(kataKunciPencarian, ignoreCase = true)
            }
        }

        for (siswa in hasilFilter) {
            listItem.add(ListSiswaItem.DataSiswa(siswa))
        }

        adapter.notifyDataSetChanged()
    }
}