package com.alia.absensisiswasdn5.model

data class KelasGroup(
    val kelasId: String,
    val namaKelas: String,
    val listSiswa: List<Siswa>
)