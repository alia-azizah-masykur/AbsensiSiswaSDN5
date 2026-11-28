package com.alia.absensisiswasdn5.model

data class RekapAbsensi(
    val nama: String = "",
    val nis: String = "",
    val hadir: Int = 0,
    val izin: Int = 0,
    val sakit: Int = 0,
    val alpa: Int = 0
)