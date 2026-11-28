package com.alia.absensisiswasdn5.model

data class Siswa(
    var id: String = "",
    val nis: String = "",
    val nama: String = "",
    val jenisKelamin: String = "",
    val ttl: String = "",
    val kelasId: String = "",
    val status: Boolean = true
)